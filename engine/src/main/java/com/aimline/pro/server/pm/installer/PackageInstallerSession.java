package com.aimline.pro.server.pm.installer;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.IntentSender;
import android.content.pm.DataLoaderParamsParcel;
import android.content.pm.IPackageInstallObserver2;
import android.content.pm.IPackageInstallerSession;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.text.TextUtils;
import android.util.SparseIntArray;

import com.aimline.pro.helper.utils.FileUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstallResult;
import android.content.pm.DataLoaderParams;
import com.aimline.pro.server.pm.VAppManagerService;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import mirror.android.content.pm.PackageParserMarshmallow;

import static android.system.OsConstants.O_CREAT;
import static android.system.OsConstants.O_RDONLY;
import static android.system.OsConstants.O_WRONLY;

/**
 *
 */
@TargetApi(Build.VERSION_CODES.LOLLIPOP)
public class PackageInstallerSession extends IPackageInstallerSession.Stub {

    public static final int INSTALL_FAILED_INTERNAL_ERROR = -110;
    public static final int INSTALL_FAILED_ABORTED = -115;
    public static final int INSTALL_SUCCEEDED = 1;
    public static final int INSTALL_FAILED_INVALID_APK = -2;

    private static final String TAG = "PackageInstaller";
    private static final String REMOVE_SPLIT_MARKER_EXTENSION = ".removed";

    private static final int MSG_COMMIT = 0;


    private final VPackageInstallerService.InternalCallback mCallback;
    private final Context mContext;
    private final Handler mHandler;

    final int sessionId;
    final int userId;
    final int installerUid;

    final SessionParams params;
    final String installerPackageName;
    private boolean mPermissionsAccepted;

    /**
     * Staging location where client data is written.
     */
    final File stageDir;

    private final AtomicInteger mActiveCount = new AtomicInteger();

    private final Object mLock = new Object();

    private float mClientProgress = 0;
    private float mInternalProgress = 0;
    private float mProgress = 0;
    private float mReportedProgress = -1;
    private boolean mPrepared = false;
    private boolean mSealed = false;
    private boolean mDestroyed = false;
    private int mFinalStatus;
    private String mFinalMessage;

    private IPackageInstallObserver2 mRemoteObserver;

    private ArrayList<FileBridge> mBridges = new ArrayList<>();

    private File mResolvedStageDir;

    /**
     * Fields derived from commit parsing
     */
    private String mPackageName;

    private File mResolvedBaseFile;
    private final List<File> mResolvedStagedFiles = new ArrayList<>();

    private PackageSessionProvider mProvider; // 4.0.2
    private SparseIntArray childSessionArray = new SparseIntArray();


    private final Handler.Callback mHandlerCallback = new Handler.Callback() {
        @Override
        public boolean handleMessage(Message msg) {
            synchronized (mLock) {
                if (msg.obj != null) {
                    mRemoteObserver = (IPackageInstallObserver2) msg.obj;
                }
                try {
                    commitLocked();
                } catch (PackageManagerException e) {
                    final String completeMsg = getCompleteMessage(e);
                    VLog.e(TAG, "Commit of session " + sessionId + " failed: " + completeMsg);
                    destroyInternal();
                    dispatchSessionFinished(e.error, completeMsg, null);
                }

                return true;
            }
        }
    };

    private static FileFilter mFileFilter = new FileFilter() { // 4.0.2
        @Override
        public boolean accept(File pathname) {
            if (pathname.isDirectory() || pathname.getName().endsWith(REMOVE_SPLIT_MARKER_EXTENSION)) {
                return false;
            }
            if (Build.VERSION.SDK_INT < 28 || !isDexMetadataFile(pathname)) {
                return true;
            }
            return false;
        }
    };
    private boolean mIsEnable = false; // 4.0.2
    private int mVersion; // 4.0.2
    private int parentSeesionId = -1; // 4.0.2

    public PackageInstallerSession(Parcel in, VPackageInstallerService.InternalCallback callback, Context context,
                                   Looper looper, PackageSessionProvider provider, int flags) { // 4.0.2
        this.installerPackageName = in.readString();
        this.sessionId = in.readInt();
        this.userId = in.readInt();
        this.installerUid = in.readInt();
        this.mPackageName = in.readString();
        this.params = new SessionParams(in, flags);
        this.stageDir = new File(in.readString());
        this.mCallback = callback;
        this.mContext = context;
        this.mHandler = new Handler(looper, this.mHandlerCallback);
        this.mProvider = provider;
    }

    public PackageInstallerSession(VPackageInstallerService.InternalCallback callback, Context context, Looper looper, String installerPackageName,
                                   int sessionId, int userId, int installerUid, SessionParams params, File stageDir, PackageSessionProvider provider) {
        this.mCallback = callback;
        this.mContext = context;
        this.mHandler = new Handler(looper, mHandlerCallback);
        this.installerPackageName = installerPackageName;
        this.sessionId = sessionId;
        this.userId = userId;
        this.installerUid = installerUid;
        this.mPackageName = params.appPackageName;
        this.params = params;
        this.stageDir = stageDir;
        this.mProvider = provider;
    }

    public SessionInfo generateInfo() {
        final SessionInfo info = new SessionInfo();
        synchronized (mLock) {
            info.sessionId = sessionId;
            info.installerPackageName = installerPackageName;
            info.resolvedBaseCodePath = (mResolvedBaseFile != null) ?
                    mResolvedBaseFile.getAbsolutePath() : null;
            info.progress = mProgress;
            info.sealed = mSealed;
            info.active = mActiveCount.get() > 0;

            info.mode = params.mode;
            info.sizeBytes = params.sizeBytes;
            info.appPackageName = params.appPackageName;
            info.appIcon = params.appIcon;
            info.appLabel = params.appLabel;
            info.parentSessionId = this.parentSeesionId; // 4.1.2
        }
        return info;
    }

    private void commitLocked() throws PackageManagerException { // 4.0.2
        List<PackageInstallerSession> sessionList = getSessionList();
        synchronized(mLock) {
            if (this.isMultiPackage()) {
                for (PackageInstallerSession obj : sessionList) {
                    obj.commitLockedInner();
                }
            } else {
                commitLockedInner();
            }
        }
    }

    private void commitLockedInner() throws PackageManagerException { // 4.0.2
        if (mDestroyed) {
            throw new PackageManagerException(INSTALL_FAILED_INTERNAL_ERROR, "Session destroyed");
        }
        if (!mSealed) {
            throw new PackageManagerException(INSTALL_FAILED_INTERNAL_ERROR, "Session not sealed");
        }
        try {
            resolveStageDir();
        } catch (IOException e) {
            e.printStackTrace();
        }
        validateInstallLocked();
        mInternalProgress = 0.5f;
        int returnCode = 1;
        computeProgressLocked(true);
        File apkPath = this.mResolvedStagedFiles.size() <= 1 ? new File(this.mResolvedBaseFile.getAbsolutePath()) : this.stageDir.getAbsoluteFile();
        InstallResult res = VAppManagerService.get().installPackage(this.userId, apkPath.getPath(), InstallOptions.COMPARE_VERSION|InstallOptions.FORCE_UPDATE, true);
        boolean success = res.isSuccess;
        this.destroyInternal();
        if (!success) {
            returnCode = INSTALL_FAILED_ABORTED;
        }
        this.dispatchSessionFinished(returnCode, res.error, null);
    }

    private List<PackageInstallerSession> getSessionList() { // 4.0.2
        if (!isMultiPackage()) {
            return null;
        }
        int[] childSessionIds = getChildSessionIds();
        ArrayList arrayList = new ArrayList(childSessionIds.length);
        for (int id : childSessionIds) {
            arrayList.add(this.mProvider.getSession(id));
        }
        return arrayList;
    }

    private void validateInstallLocked() throws PackageManagerException { // 4.0.2
        mResolvedBaseFile = null;
        mResolvedStagedFiles.clear();
        File[] addedFiles = this.mResolvedStageDir.listFiles(mFileFilter);
        if (addedFiles == null || addedFiles.length == 0) {
            throw new PackageManagerException(INSTALL_FAILED_INVALID_APK, "No packages staged");
        }
        if (addedFiles.length == 1) {
            File file = addedFiles[0];
            File targetFile = new File(this.mResolvedStageDir, "base.apk");
            if (!file.equals(targetFile)) {
                file.renameTo(targetFile);
            }
            this.mResolvedBaseFile = targetFile;
            this.mResolvedStagedFiles.add(targetFile);
        } else {
            HashSet hashSet = new HashSet();
            String strApkName;
            for (File addedFile : addedFiles) {
                try {
                    Object parseApkLite = PackageParserMarshmallow.parseApkLite(addedFile, 256);
                    String splitName = PackageParserMarshmallow.ApkLite.splitName(parseApkLite);
                    String packageName = PackageParserMarshmallow.ApkLite.packageName(parseApkLite);
                    int versionCode = PackageParserMarshmallow.ApkLite.versionCode(parseApkLite);
                    if (hashSet.add(splitName)) {
                        if (this.mPackageName == null) {
                            this.mPackageName = packageName;
                            this.mVersion = versionCode;
                        }
                        if (splitName == null) {
                            strApkName = "base.apk";
                        } else {
                            strApkName = "split_" + splitName + ".apk";
                        }
                        if (isValid(strApkName)) {
                            File targetFile = new File(this.mResolvedStageDir, strApkName);
                            if (!addedFile.equals(targetFile)) {
                                addedFile.renameTo(targetFile);
                            }
                            if (splitName == null) {
                                this.mResolvedBaseFile = targetFile;
                            }
                            this.mResolvedStagedFiles.add(targetFile);
                        }
                    }
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        }

        if (mResolvedBaseFile == null) {
            throw new PackageManagerException(INSTALL_FAILED_INVALID_APK,
                    "Full install must include a base package");
        }
    }

    @Override
    public void setClientProgress(float progress) throws RemoteException {
        synchronized (mLock) {
            // Always publish first staging movement
            final boolean forcePublish = (mClientProgress == 0);
            mClientProgress = progress;
            computeProgressLocked(forcePublish);
        }
    }

    private static float constrain(float amount, float low, float high) {
        return amount < low ? low : (amount > high ? high : amount);
    }

    private void computeProgressLocked(boolean forcePublish) {
        mProgress = constrain(mClientProgress * 0.8f, 0f, 0.8f)
                + constrain(mInternalProgress * 0.2f, 0f, 0.2f);

        // Only publish when meaningful change
        if (forcePublish || Math.abs(mProgress - mReportedProgress) >= 0.01) {
            mReportedProgress = mProgress;
            mCallback.onSessionProgressChanged(this, mProgress);
        }
    }

    @Override
    public void addClientProgress(float progress) throws RemoteException {
        synchronized (mLock) {
            setClientProgress(mClientProgress + progress);
        }
    }

    @Override
    public String[] getNames() throws RemoteException {
        assertPreparedAndNotSealed("getNames");
        try {
            return resolveStageDir().list();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Resolve the actual location where staged data should be written. This
     * might point at an ASEC mount point, which is why we delay path resolution
     * until someone actively works with the session.
     */
    private File resolveStageDir() throws IOException {
        synchronized (mLock) {
            if (mResolvedStageDir == null && stageDir != null) {
                mResolvedStageDir = stageDir;
                if (!stageDir.exists()) {
                    stageDir.mkdirs();
                }
            }
            return mResolvedStageDir;
        }
    }

    @Override
    public ParcelFileDescriptor openWrite(String name, long offsetBytes, long lengthBytes) throws RemoteException {
        try {
            return openWriteInternal(name, offsetBytes, lengthBytes);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private void assertPreparedAndNotSealed(String cookie) {
        synchronized (mLock) {
            if (!mPrepared) {
                throw new IllegalStateException(cookie + " before prepared");
            }
            if (mSealed) {
                throw new SecurityException(cookie + " not allowed after commit");
            }
        }
    }


    private ParcelFileDescriptor openWriteInternal(String name, long offsetBytes, long lengthBytes)
            throws IOException {
        // Quick sanity check of state, and allocate a pipe for ourselves. We
        // then do heavy disk allocation outside the lock, but this open pipe
        // will block any attempted install transitions.
        final FileBridge bridge;
        synchronized (mLock) {
            assertPreparedAndNotSealed("openWrite");
            bridge = new FileBridge();
            mBridges.add(bridge);
        }
        try {
            final File target = new File(resolveStageDir(), name);
            // TODO: this should delegate to DCS so the system process avoids
            // holding open FDs into containers.
            final FileDescriptor targetFd = Os.open(target.getAbsolutePath(),
                    O_CREAT | O_WRONLY, 0644);
            // If caller specified a total length, allocate it for them. Free up
            // cache space to grow, if needed.
            if (lengthBytes > 0) {
                Os.posix_fallocate(targetFd, 0, lengthBytes);
            }
            if (offsetBytes > 0) {
                Os.lseek(targetFd, offsetBytes, OsConstants.SEEK_SET);
            }
            bridge.setTargetFile(targetFd);
            bridge.start();
            return ParcelFileDescriptor.dup(bridge.getClientSocket());

        } catch (ErrnoException e) {
            throw new IOException(e);
        }
    }

    @Override
    public ParcelFileDescriptor openRead(String name) throws RemoteException {
        try {
            return openReadInternal(name);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private ParcelFileDescriptor openReadInternal(String name) throws IOException {
        assertPreparedAndNotSealed("openRead");

        try {
            if (!FileUtils.isValidExtFilename(name)) {
                throw new IllegalArgumentException("Invalid name: " + name);
            }
            final File target = new File(resolveStageDir(), name);

            final FileDescriptor targetFd = Os.open(target.getAbsolutePath(), O_RDONLY, 0);
            return ParcelFileDescriptor.dup(targetFd);

        } catch (ErrnoException e) {
            throw new IOException(e);
        }
    }

    @Override
    public void removeSplit(String splitName) throws RemoteException {
        if (TextUtils.isEmpty(params.appPackageName)) {
            throw new IllegalStateException("Must specify package name to remove a split");
        }
        try {
            createRemoveSplitMarker(splitName);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private void createRemoveSplitMarker(String splitName) throws IOException {
        try {
            final String markerName = splitName + REMOVE_SPLIT_MARKER_EXTENSION;
            if (!FileUtils.isValidExtFilename(markerName)) {
                throw new IllegalArgumentException("Invalid marker: " + markerName);
            }
            final File target = new File(resolveStageDir(), markerName);
            target.createNewFile();
            Os.chmod(target.getAbsolutePath(), 0 /*mode*/);
        } catch (ErrnoException e) {
            throw new IOException(e);
        }
    }

    @Override
    public void close() throws RemoteException {
        if (mActiveCount.decrementAndGet() == 0) {
            mCallback.onSessionActiveChanged(this, false);
        }
    }

    public boolean markAsCommitted(IntentSender statusReceiver, boolean forTransfer) throws RemoteException { // 4.1.2
        final boolean wasSealed;
        synchronized (mLock) {
            tryThrowAfterDestruction("commit");
            mRemoteObserver = new VPackageInstallerService.PackageInstallObserverAdapter(mContext, statusReceiver, sessionId, userId).getBinder();
            wasSealed = mSealed;
            if (!mSealed) {
                // Verify that all writers are hands-off
                for (FileBridge bridge : mBridges) {
                    if (!bridge.isClosed()) {
                        throw new SecurityException("Files still open");
                    }
                }
                mSealed = true;
            }

            // Client staging is fully done at this point
            mClientProgress = 1f;
            computeProgressLocked(true);
            mActiveCount.incrementAndGet();
            mIsEnable = true;
        }

        if (!wasSealed) {
            // Persist the fact that we've sealed ourselves to prevent
            // mutations of any hard links we create. We do this without holding
            // the session lock, since otherwise it's a lock inversion.
            mCallback.onSessionSealedBlocking(this);
        }
        return true;
    }

    @Override
    public void commit(IntentSender statusReceiver) throws RemoteException { // 4.1.2
        if (statusReceiver != null) {
            if (!isParentSeesionIdValid()) {
                if (!markAsCommitted(statusReceiver, false)) {
                    return;
                }
                if (isMultiPackage()) {
                    childSessionArray.clone();
                    int N = childSessionArray.size() - 1;
                    int v4 = 0;
                    while (N >= 0) {
                        int key = childSessionArray.keyAt(N);
                        try {
                            boolean isMark = this.mProvider.getSession(key).markAsCommitted(statusReceiver, false);
                            if (!isMark) {
                                v4 = 1;
                            }
                            --N;
                        } catch (RemoteException e) {
                            --N;
                            continue;
                        }
                    }
                    if (v4 == 0) {
                        mHandler.obtainMessage(MSG_COMMIT).sendToTarget();
                        return;
                    }
                } else {
                    mHandler.obtainMessage(MSG_COMMIT).sendToTarget();
                }
            }
        }
    }

    @Override
    public void abandon() throws RemoteException {
        destroyInternal();
        dispatchSessionFinished(INSTALL_FAILED_ABORTED, "Session was abandoned", null);
    }

    @Override
    public boolean isMultiPackage() { // 4.0.2
        return this.params.isMultiPackage;
    }

    @Override
    public int[] getChildSessionIds() { // 4.0.2
        int[] copy;
        synchronized (this.mLock) {
            copy = new int[this.childSessionArray.size()];
            for (int i = 0; i < this.childSessionArray.size(); i++) {
                copy[i] = this.childSessionArray.keyAt(i);
            }
        }
        return copy;
    }

    @Override
    public void removeChildSessionId(int id) { // 4.0.2
        PackageInstallerSession session = this.mProvider.getSession(id);
        synchronized (this.mLock) {
            int indexOfKey = this.childSessionArray.indexOfKey(id);
            if (session != null) {
                session.setParentSeesionId(-1);
            }
            if (indexOfKey >= 0) {
                this.childSessionArray.removeAt(indexOfKey);
            }
        }
    }

    @Override
    public void addChildSessionId(int id) { // 4.0.2
        PackageInstallerSession session = this.mProvider.getSession(id);
        if (session != null && (!session.isParentSeesionIdValid() || session.parentSeesionId == this.sessionId)
                && !session.mIsEnable && !session.mDestroyed) {
            synchronized (mLock) {
                this.notAllowAfterSealing("addChildSessionId");
                if (this.childSessionArray.indexOfKey(id) >= 0) {
                    return;
                }

                session.setParentSeesionId(this.sessionId);
                this.childSessionArray.put(id, 0);
                return;
            }

        }
        throw new IllegalStateException("Unable to add child session " + id + " as it does not exist or is in an invalid state.");
    }

    @Override
    public DataLoaderParamsParcel getDataLoaderParams() { // 4.0.2
        DataLoaderParams dataLoaderParams = this.params.dataLoaderParams;
        DataLoaderParamsParcel data = dataLoaderParams != null ? dataLoaderParams.getData() : null;
        return data;
    }

    @Override
    public int getParentSessionId() { // 4.0.2
        return this.parentSeesionId;
    }

    @Override
    public boolean isStaged() { // 4.0.2
        return false;
    }

    private void destroyInternal() {
        synchronized (mLock) {
            mSealed = true;
            mDestroyed = true;

            // Force shut down all bridges
            for (FileBridge bridge : mBridges) {
                bridge.forceClose();
            }
        }
        if (stageDir != null) {
            FileUtils.deleteDir(stageDir.getAbsolutePath());
        }
    }

    private void dispatchSessionFinished(int returnCode, String msg, Bundle extras) {
        mFinalStatus = returnCode;
        mFinalMessage = msg;

        if (mRemoteObserver != null) {
            try {
                mRemoteObserver.onPackageInstalled(mPackageName, returnCode, msg, extras);
            } catch (RemoteException ignored) {
            }
        }

        final boolean success = (returnCode == INSTALL_SUCCEEDED);
        mCallback.onSessionFinished(this, success);
    }

    void setPermissionsResult(boolean accepted) {
        if (!mSealed) {
            throw new SecurityException("Must be sealed to accept permissions");
        }

        if (accepted) {
            // Mark and kick off another install pass
            synchronized (mLock) {
                mPermissionsAccepted = true;
            }
            mHandler.obtainMessage(MSG_COMMIT).sendToTarget();
        } else {
            destroyInternal();
            dispatchSessionFinished(INSTALL_FAILED_ABORTED, "User rejected permissions", null);
        }
    }

    public void open() throws IOException {
        if (mActiveCount.getAndIncrement() == 0) {
            mCallback.onSessionActiveChanged(this, true);
        }

        synchronized (mLock) {
            if (!mPrepared) {
                if (stageDir == null) {
                    throw new IllegalArgumentException(
                            "Exactly one of stageDir or stageCid stage must be set");
                }
                mPrepared = true;
                mCallback.onSessionPrepared(this);
            }
        }
    }


    public static String getCompleteMessage(Throwable t) {
        final StringBuilder builder = new StringBuilder();
        builder.append(t.getMessage());
        while ((t = t.getCause()) != null) {
            builder.append(": ").append(t.getMessage());
        }
        return builder.toString();
    }

    private class PackageManagerException extends Exception {
        public final int error;

        PackageManagerException(int error, String detailMessage) {
            super(detailMessage);
            this.error = error;
        }
    }

    public static boolean isDexMetadataFile(File file) { // 4.0.2
        return isDexMetadataFile(file.getName());
    }

    private static boolean isDexMetadataFile(String fileName) { // 4.0.2
        return fileName.endsWith(".dm");
    }

    private static boolean isVowel(char ch) { // 4.0.2
        return (ch == 0 || ch == '/') ? false : true;
    }

    private static void addThreeDot(StringBuilder sb, int position) { // 4.0.2
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > position) {
            int pos = position - 3;
            while (bytes.length > pos) {
                sb.deleteCharAt(sb.length() / 2);
                bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
            }
            sb.insert(sb.length() / 2, "...");
        }
    }

    private static String convertRelativePath(String strApkName) { // 4.0.2
        if (TextUtils.isEmpty(strApkName) || ".".equals(strApkName) || "..".equals(strApkName)) {
            return "(invalid)";
        }
        StringBuilder sb = new StringBuilder(strApkName.length());
        for (int i = 0; i < strApkName.length(); i++) {
            char charAt = strApkName.charAt(i);
            if (isVowel(charAt)) {
                sb.append(charAt);
            } else {
                sb.append('_');
            }
        }
        addThreeDot(sb, 255);
        return sb.toString();
    }

    private static boolean isValid(String strApkName) { // 4.0.2
        return strApkName != null && strApkName.equals(convertRelativePath(strApkName));
    }

    public void setParentSeesionId(int id) { // 4.0.2
        synchronized (this.mLock) {
            if (id != -1) {
                if (this.parentSeesionId != -1) {
                    throw new IllegalStateException("The parent of " + " is alreadyset to " + this.parentSeesionId);
                }
            }
            this.parentSeesionId = id;
        }
    }

    public void writeToParcel(Parcel in, int id) { // 4.0.2
        in.writeString(this.installerPackageName);
        in.writeInt(this.sessionId);
        in.writeInt(this.userId);
        in.writeInt(this.installerUid);
        in.writeString(this.mPackageName);
        this.params.writeToParcel(in, id);
        in.writeString(this.stageDir.getAbsolutePath());
    }

    boolean isParentSeesionIdValid() { // 4.0.2
        return this.parentSeesionId != -1;
    }

    private void tryThrowAfterDestruction(String strInfo) { // 4.0.2
        if (this.mPrepared) {
            if (!this.mDestroyed) {
                return;
            }

            throw new SecurityException(strInfo + " not allowed after destruction");
        }

        throw new IllegalStateException(strInfo + " before prepared");
    }

    private void notAllowAfterCommit(String strInfo) { // 4.0.2
        this.tryThrowAfterDestruction(strInfo);
        if (!this.mIsEnable) {
            return;
        }

        throw new SecurityException(strInfo + " not allowed after commit");
    }

    private void notAllowAfterSealing(String strInfo) { // 4.0.2
        this.notAllowAfterCommit(strInfo);
        if (!this.mSealed) {
            return;
        }

        throw new SecurityException(strInfo + " not allowed after sealing");
    }
}
