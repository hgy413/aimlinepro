package com.aimline.pro.client.hook.proxies.am;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.app.IServiceConnection;
import android.app.Notification;
import android.content.ComponentName;
import android.content.Context;
import android.content.IIntentReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.ConditionVariable;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcelable;
import android.os.RemoteException;
import android.provider.Settings;
import android.text.TextUtils;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.ProNEngine;
import com.aimline.pro.client.RuntimeEnv;
import com.aimline.pro.client.RuntimeEnv.RecordItem;
import com.aimline.pro.client.PClient;
import com.aimline.pro.client.ad.AdProxyManager;
import com.aimline.pro.client.badger.BadgerManager;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.Constants;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.client.hook.delegate.TaskDescriptionDelegate;
import com.aimline.pro.client.hook.providers.ProviderHook;
import com.aimline.pro.client.hook.secondary.ServiceConnectionDelegate;
import com.aimline.pro.client.hook.utils.MethodParameterUtils;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.client.ipc.VNotificationManager;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.client.stub.ChooserActivity;
import com.aimline.pro.client.stub.GoogleLoginAccountActivity;
import com.aimline.pro.client.stub.ProxyContentProvider;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.helper.compat.ActivityManagerCompat;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.BundleCompat;
import com.aimline.pro.helper.compat.ParceledListSliceCompat;
import com.aimline.pro.helper.compat.ProxyFCPUriCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.BitmapUtils;
import com.aimline.pro.helper.utils.ComponentUtils;
import com.aimline.pro.helper.utils.DrawableUtils;
import com.aimline.pro.helper.utils.FileUtils;
import com.aimline.pro.helper.utils.Reflect;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.os.VUserInfo;
import com.aimline.pro.os.VUserManager;
import com.aimline.pro.remote.AppTaskInfo;
import com.aimline.pro.remote.BroadcastIntentData;
import com.aimline.pro.remote.ClientConfig;
import com.aimline.pro.remote.IntentSenderData;
import com.aimline.pro.remote.IntentSenderExtData;
import com.aimline.pro.server.interfaces.IAppRequestListener;
import com.aimline.pro.server.pm.PackageSetting;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.LinkedBlockingQueue;

import mirror.android.app.ActivityManagerNew.PendingIntentInfo;
import mirror.android.app.IActivityManager;
import mirror.android.app.LoadedApk;
import mirror.android.content.ContentProviderHolderOreo;
import mirror.android.content.IIntentReceiverJB_Safely;
import mirror.android.content.IntentSender;
import mirror.android.content.pm.ParceledListSlice;
import mirror.android.content.pm.ServiceInfo_m;
import mirror.android.content.pm.UserInfo;
import mirror.android.os.UserHandle;

/**
 *
 */
@SuppressWarnings("unused")
public class MethodProxies {
    private static final String TAG = "VAM";

    static class FinishReceiver extends MethodProxy {
        @Override
        public String getMethodName() {
            return "finishReceiver";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable { // lds
            return !(args[0] instanceof IBinder) || !VActivityManager.get().broadcastFinish(((IBinder) args[0])) ? super.call(who, method, args) : ((int) 0);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GetRecentTasks extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getRecentTasks";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            Object _infos = method.invoke(who, args);
            //noinspection unchecked
            List<ActivityManager.RecentTaskInfo> infos =
                    ParceledListSliceCompat.isReturnParceledListSlice(method)
                            ? ParceledListSlice.getList.call(_infos)
                            : (List) _infos;
            for (ActivityManager.RecentTaskInfo info : infos) {
                AppTaskInfo taskInfo = VActivityManager.get().getTaskInfo(info.id);
                if (taskInfo == null) {
                    continue;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    try {
                        info.topActivity = taskInfo.topActivity;
                        info.baseActivity = taskInfo.baseActivity;
                    } catch (Throwable e) {
                        // ignore
                    }
                }
                try {
                    info.origActivity = taskInfo.baseActivity;
                    info.baseIntent = taskInfo.baseIntent;
                } catch (Throwable e) {
                    // ignore
                }
            }
            return _infos;
        }
    }

    static class ForceStopPackage extends MethodProxy {

        @Override
        public String getMethodName() {
            return "forceStopPackage";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];
            int userId = VUserHandle.myUserId();
            VActivityManager.get().killAppByPkg(pkg, userId);
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class CrashApplication extends MethodProxy {

        @Override
        public String getMethodName() {
            return "crashApplication";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class AddPackageDependency extends MethodProxy {

        @Override
        public String getMethodName() {
            return "addPackageDependency";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GetPackageForToken extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPackageForToken";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            String pkg = VActivityManager.get().getPackageForToken(token);
            if (pkg != null) {
                return pkg;
            }
            return super.call(who, method, args);
        }
    }

    static class UnbindService extends MethodProxy {

        @Override
        public String getMethodName() {
            return "unbindService";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IServiceConnection conn = (IServiceConnection) args[0];
            ServiceConnectionDelegate delegate = ServiceConnectionDelegate.removeDelegate(conn);
            if (delegate == null) {
                return method.invoke(who, args);
            }
            return VActivityManager.get().unbindService(delegate);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess() || isServerProcess();
        }
    }

    static class GetContentProviderExternal extends GetContentProvider {

        @Override
        public String getMethodName() {
            return "getContentProviderExternal";
        }

        @Override
        public int getProviderNameIndex() {
            if (BuildCompat.isQ()) {
                return 1;
            }
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class StartVoiceActivity extends StartActivity {
        @Override
        public String getMethodName() {
            return "startVoiceActivity";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return super.call(who, method, args);
        }
    }


    static class UnstableProviderDied extends MethodProxy {

        @Override
        public String getMethodName() {
            return "unstableProviderDied";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (args[0] == null) {
                return 0;
            }
            return method.invoke(who, args);
        }
    }


    static class PeekService extends MethodProxy {

        @Override
        public String getMethodName() {
            return "peekService";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            Intent service = (Intent) args[0];
            String resolvedType = (String) args[1];
            return VActivityManager.get().peekService(service, resolvedType);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetPackageAskScreenCompat extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPackageAskScreenCompat";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1) {
                if (args.length > 0 && args[0] instanceof String) {
                    args[0] = getHostPkg();
                }
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    // lds
    static class GetIntentSenderWithFeature extends GetIntentSender {
        public GetIntentSenderWithFeature() {
            iAdd = 1;
        }

        @Override
        public String getMethodName() {
            return "getIntentSenderWithFeature";
        }
    }

    /*
        IIntentSender getIntentSender(int type, in String packageName, in IBinder token,
            in String resultWho, int requestCode, in Intent[] intents, in String[] resolvedTypes,
            int flags, in Bundle options, int userId);
    * */
    static class GetIntentSender extends MethodProxy {
        protected int iAdd = 0;       // lds

        @Override
        public String getMethodName() {
            return "getIntentSender";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String creator = (String) args[1];
            args[1] = getHostPkg();
            // force userId to 0
            if (args[args.length - 1] instanceof Integer) {
                args[args.length - 1] = 0;
            }
            String[] resolvedTypes = (String[]) args[iAdd + 6]; // lds
            int indexOfFirst = ArrayUtils.indexOfFirst(args, IBinder.class);
            int type = (int) args[0];
            int flags = (int) args[iAdd + 7];
            Intent[] intents = (Intent[]) args[iAdd + 5];

            try { // 4.0.2
                int requestCode = iAdd + 4;
                args[requestCode] = ((Integer) args[requestCode]) + PClient.get().getVUid();
            } catch (Throwable e) {
                //
            }

            int fillInFlags = Intent.FILL_IN_ACTION
                    | Intent.FILL_IN_DATA
                    | Intent.FILL_IN_CATEGORIES
                    | Intent.FILL_IN_COMPONENT
                    | Intent.FILL_IN_PACKAGE
                    | Intent.FILL_IN_SOURCE_BOUNDS
                    | Intent.FILL_IN_SELECTOR
                    | Intent.FILL_IN_CLIP_DATA;

            if (intents.length > 0) {
                Intent intent = intents[intents.length - 1];
                /*
                 * Fix:
                 * android.os.BadParcelableException: ClassNotFoundException when unmarshalling: meri.pluginsdk.PluginIntent
                 */
                intent = new Intent(intent);
                if (resolvedTypes != null && resolvedTypes.length >= intents.length) {
                    intent.setDataAndType(intent.getData(), resolvedTypes[intents.length - 1]);
                }
                Intent targetIntent = ComponentUtils.redirectIntentSender(type, creator, intent);
                if (targetIntent == null) {
                    return null;
                }
                args[iAdd + 5] = new Intent[]{targetIntent};
                args[iAdd + 6] = new String[]{null};
                args[iAdd + 7] = flags & ~fillInFlags;
                IInterface sender = (IInterface) method.invoke(who, args);
                if (sender != null) {
                    IBinder token = sender.asBinder();
                    IntentSenderData data = new IntentSenderData(creator, token, intent, flags, type, VUserHandle.myUserId(), PClient.get().getVUid());
                    VActivityManager.get().addOrUpdateIntentSender(data);
                }
                return sender;
            }
            return method.invoke(who, args);

        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

    }


    public static class StartActivity extends MethodProxy {

        private static final String GP_URL_PREFIX = "play.google.com/store/apps/details?id=";
        private static final String SCHEME_FILE = "file";
        private static final String SCHEME_PACKAGE = "package";
        private static final String SCHEME_CONTENT = "content";
        public static Set<String> mSet = new HashSet<>(); // lds

        static {
            mSet.add("android.media.action.IMAGE_CAPTURE");
            mSet.add("android.media.action.VIDEO_CAPTURE");
            mSet.add("android.intent.action.PICK");
        }

        @Override
        public String getMethodName() {
            return "startActivity";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int intentIndex = ArrayUtils.indexOfObject(args, Intent.class, 1);
            if (intentIndex < 0) {
                return ActivityManagerCompat.START_INTENT_NOT_RESOLVED;
            }
            int resultToIndex = ArrayUtils.indexOfObject(args, IBinder.class, 2);
            String resolvedType = (String) args[intentIndex + 1];
            Intent intent = (Intent) args[intentIndex];
            intent.setDataAndType(intent.getData(), resolvedType);
            IBinder resultTo = resultToIndex >= 0 ? (IBinder) args[resultToIndex] : null;
            String resultWho = null;
            int requestCode = 0;
            Bundle options = ArrayUtils.getFirst(args, Bundle.class);
            if (resultTo != null) {
                resultWho = (String) args[resultToIndex + 1];
                requestCode = (int) args[resultToIndex + 2];
            }
            int userId = VUserHandle.myUserId();
            if (Settings.ACTION_APP_NOTIFICATION_SETTINGS.equals(intent.getAction())) {  // 4.0.2
                if (PClient.get().getCurrentPackage().equals(intent.getStringExtra("android.provider.extra.APP_PACKAGE"))) {
                    intent.putExtra("android.provider.extra.APP_PACKAGE", PCore.get().getHostPkg());
                } else if (PClient.get().getCurrentPackage().equals(intent.getStringExtra("app_package"))) {
                    intent.putExtra("app_package", PCore.get().getHostPkg());
                    intent.putExtra("app_uid", PCore.get().myUid());
                }
            }

            // lds
            ComponentName componentName = intent.getComponent();
            if (componentName != null && ("com.facebook.orca".equals(componentName.getPackageName()))) {
                if (("com.facebook.messaging.neue.nux.NeueNuxActivity".equals(componentName.getClassName()))
                        && intent != null
                        && ("full_nux_flow".equals(intent.getStringExtra("flow_param")))) {
                    return (int) 0;
                }

                if ("com.facebook.messaging.neue.nux.SmsTakeoverInterstitialNuxActivity".equals(componentName.getClassName())) {
                    return (int) 0;
                }
            }

            if (intent.getComponent() != null && ("com.snapchat.android".equals(intent.getComponent().getPackageName()))
                    && ("com.jakewharton.processphoenix.ProcessPhoenix".equals(intent.getComponent().getClassName()))) {
                return (int) ActivityManagerCompat.START_INTENT_NOT_RESOLVED;
            }
            if (BuildCompat.isS()) { // 4.1.2
                int v5_1 = intentIndex - 2;
                if (!(args[v5_1] instanceof String)) {
                    if (Build.VERSION.SDK_INT >= 18) {
                        args[intentIndex - 1] = MethodProxy.getHostPkg();
                    }
                } else {
                    args[v5_1] = MethodProxy.getHostPkg();
                }
            } else {
                if (Build.VERSION.SDK_INT >= 18) {
                    args[intentIndex - 1] = MethodProxy.getHostPkg();
                }
            }

            if ("android.intent.action.MAIN".equals(intent.getAction())
                    && intent.hasCategory("android.intent.category.HOME")) {
                Intent homeIntent = getConfig().onHandleLauncherIntent(intent);
                if (homeIntent != null) {
                    args[intentIndex] = homeIntent;
                }
                return method.invoke(who, args);
            }

            // 4.1.2
            if (intent.getPackage() == null && intent.getComponent() == null && (TextUtils.equals(Settings.ACTION_ADD_ACCOUNT, intent.getAction()))) {
                intent = new Intent(MethodProxy.getHostContext(), GoogleLoginAccountActivity.class);
                ComponentName cpName = new ComponentName(MethodProxy.getHostContext(), GoogleLoginAccountActivity.class);
                if (PCore.get().is32BitEngine()) {
                    cpName = new ComponentName(StubManifest.PACKAGE_NAME, GoogleLoginAccountActivity.class.getName());
                }

                intent.setComponent(cpName);
                intent.putExtra("user.id", userId);
                args[intentIndex] = intent;
            }

            Uri uri = intent.getData();
            if (uri != null && uri.toString().contains(GP_URL_PREFIX)) {
                return method.invoke(who, args);
            }

            if (isHostIntent(intent)) {
                return method.invoke(who, args);
            }

            if (Intent.ACTION_INSTALL_PACKAGE.equals(intent.getAction())
                    || (Intent.ACTION_VIEW.equals(intent.getAction())
                    && "application/vnd.android.package-archive".equals(intent.getType()))) {
                if (handleInstallRequest(intent)) {
                    if (resultTo != null && requestCode > 0) {
                        VActivityManager.get().sendCancelActivityResult(resultTo, resultWho, requestCode);
                    }
                    return 0;
                }
            } else if ((Intent.ACTION_UNINSTALL_PACKAGE.equals(intent.getAction())
                    || Intent.ACTION_DELETE.equals(intent.getAction()))
                    && "package".equals(intent.getScheme())) {

                if (handleUninstallRequest(intent)) {
                    return 0;
                }
            }
            String pkg = intent.getPackage();
            if (pkg != null && !isAppPkg(pkg)) {
                ProxyFCPUriCompat.get().fakeFileUri(intent); // 4.0.2
                return method.invoke(who, args);
            }

            // lds
            if ("android.provider.Telephony.ACTION_CHANGE_DEFAULT".equals(intent.getAction())) {
                VActivityManager.get().sendCancelActivityResult(resultTo, resultWho, requestCode);
                return 0;
            }

            if (intent.getComponent() != null) { // my
                String className = intent.getComponent().getClassName();
                if ("com.google.android.location.network.ConfirmAlertActivity".equals(className)) {
                    return 0;
                }
            }

            // chooser
            if (ChooserActivity.check(intent)) {
                args[intentIndex] = intent;
                Bundle extras = new Bundle();
                extras.putInt(Constants.EXTRA_USER_HANDLE, userId);
                extras.putBundle(ChooserActivity.EXTRA_DATA, options);
                extras.putString(ChooserActivity.EXTRA_WHO, resultWho);
                extras.putInt(ChooserActivity.EXTRA_REQUEST_CODE, requestCode);
                BundleCompat.putBinder(extras, ChooserActivity.EXTRA_RESULTTO, resultTo);
                intent.setComponent(new ComponentName(StubManifest.PACKAGE_NAME, ChooserActivity.class.getName()));
                intent.setAction(null);
                intent.putExtras(extras);
                ProxyFCPUriCompat.get().fakeFileUri(intent);
                return method.invoke(who, args);
            }

//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) { // 4.1.2写在前面了
//                args[intentIndex - 1] = getHostPkg();
//            }
            if (intent.getScheme() != null && intent.getScheme().equals(SCHEME_PACKAGE) && intent.getData() != null) {
                if (intent.getAction() != null && intent.getAction().startsWith("android.settings.")) {
                    intent.setData(Uri.parse("package:" + getHostPkg()));
                }
            }

            ActivityInfo activityInfo = PCore.get().resolveActivityInfo(intent, userId);
            if (activityInfo == null
                    || !isFaceBookFilter(activityInfo.packageName)// lds
                    || (activityInfo.packageName.equals(GmsSupport.VENDING_PKG) && activityInfo.name.contains("LaunchUrlHandlerActivity"))) {
                VLog.e("VActivityManager", "Unable to resolve activityInfo : %s", intent);
                if (intent.getPackage() != null && isAppPkg(intent.getPackage())) {
                    return ActivityManagerCompat.START_INTENT_NOT_RESOLVED;
                }
                args[intentIndex] = ProxyFCPUriCompat.get().fakeFileUri(intent);
                ResolveInfo resolveInfo = PCore.get().getUnHookPackageManager().resolveActivity(intent, 0);
                if (resolveInfo == null || resolveInfo.activityInfo == null) {
                    return ActivityManagerCompat.START_INTENT_NOT_RESOLVED;
                }
                if (!intent.getAction().startsWith("android.intent.action.")
                        && !mSet.contains(intent.getAction()) // lds
                        && !isVisiblePackage(resolveInfo.activityInfo.applicationInfo)) {
                    return ActivityManagerCompat.START_INTENT_NOT_RESOLVED;
                }
                try { // lds
                    return method.invoke(who, args);
                } catch (Exception e) {
                    return 0;
                }
            }
            // 4.0.2
            Bundle bundle;
            boolean isReplaceExtrasForMeizu = replaceExtrasForMeizu(intent);
            if (isReplaceExtrasForMeizu) {
                bundle = intent.getExtras();
                intent.replaceExtras(new Bundle());
            } else {
                bundle = null;
            }
            VLog.e(TAG, "startActivity intent " + intent + ", activityInfo " + activityInfo + ", options " + options + ", resultWho " + resultWho + ", requestCode " + requestCode + ", resultTo " + resultTo);
            Intent newIntent = new Intent();
            int res = VActivityManager.get().startActivity(intent, activityInfo, resultTo, options, resultWho, requestCode, VUserHandle.myUserId(), newIntent);
            VLog.e(TAG, "startActivity intent " + intent + ", res " + res + ", newIntent " + newIntent);
            if (res != 0 && resultTo != null && requestCode > 0) {
                VActivityManager.get().sendCancelActivityResult(resultTo, resultWho, requestCode);
            }

            // 4.0.2
            if (newIntent.getComponent() != null) {
                Intent extra = newIntent.getParcelableExtra("_VA_|_intent_");
                if (isReplaceExtrasForMeizu && extra != null && extra.getExtras() != null) {
                    extra.replaceExtras(bundle);
                }

                args[intentIndex] = newIntent;
                return method.invoke(who, args);
            }
            PackageSetting ps = PCore.get().getPkgSetting(activityInfo.packageName); // lds
            return ps == null || !ps.is32Bit || (PCore.get().is32BitEngineInstalled()) ? ((int) 0) : ((int) 0);
        }

        private boolean replaceExtrasForMeizu(Intent intent) { // 4.0.2
            if (!Build.BRAND.equalsIgnoreCase("Meizu")) {
                return false;
            }

            if (!BuildCompat.isFlyme8()) {
                return false;
            }

            if (intent == null) {
                return false;
            }

            ComponentName componentName = intent.getComponent();
            if (componentName == null) {
                return false;
            }

            return componentName.getClassName().contains("com.tencent.mm.plugin.appbrand.ui.AppBrandUI") ? true : false;
        }

        private boolean handleInstallRequest(Intent intent) {
            IAppRequestListener listener = PCore.get().getAppRequestListener();
            if (listener != null) {
                Uri packageUri = intent.getData();
                if (SCHEME_FILE.equals(packageUri.getScheme())) {
                    File sourceFile = new File(packageUri.getPath());
                    String path = ProNEngine.getRedirectedPath(sourceFile.getAbsolutePath()); // lds
                    try {
                        listener.onRequestInstall(path);
                        return true;
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        return false;
                    }
                } else if (SCHEME_CONTENT.equals(packageUri.getScheme())) {
                    InputStream inputStream = null;
                    OutputStream outputStream = null;
                    File sharedFileCopy = new File(getHostContext().getCacheDir(), packageUri.getLastPathSegment());
                    try {
                        inputStream = getHostContext().getContentResolver().openInputStream(packageUri);
                        outputStream = new FileOutputStream(sharedFileCopy);
                        byte[] buffer = new byte[1024];
                        int count;
                        while ((count = inputStream.read(buffer)) > 0) {
                            outputStream.write(buffer, 0, count);
                        }
                        outputStream.flush();
                    } catch (IOException e) {
                        e.printStackTrace();
                    } finally {
                        FileUtils.closeQuietly(inputStream);
                        FileUtils.closeQuietly(outputStream);
                    }
                    try {
                        listener.onRequestInstall(sharedFileCopy.getPath());
                        sharedFileCopy.delete();
                        return true;
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        return false;
                    }
                }
            }
            return false;
        }

        private boolean handleUninstallRequest(Intent intent) {
            IAppRequestListener listener = PCore.get().getAppRequestListener();
            if (listener != null) {
                Uri packageUri = intent.getData();
                if (SCHEME_PACKAGE.equals(packageUri.getScheme())) {
                    String pkg = packageUri.getSchemeSpecificPart();
                    try {
                        listener.onRequestUninstall(pkg);
                        return true;
                    } catch (RemoteException e) {
                        return false;
                    }
                }

            }
            return false;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    public static class StartActivities extends MethodProxy {

        @Override
        public String getMethodName() {
            return "startActivities";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            new Exception().printStackTrace();
            Intent[] intents = ArrayUtils.getFirst(args, Intent[].class);
            String[] resolvedTypes = ArrayUtils.getFirst(args, String[].class);
            IBinder token = null;
            int tokenIndex = ArrayUtils.indexOfObject(args, IBinder.class, 2);
            if (tokenIndex != -1) {
                token = (IBinder) args[tokenIndex];
            }
            Bundle options = ArrayUtils.getFirst(args, Bundle.class);
            return VActivityManager.get().startActivities(intents, resolvedTypes, token, options, VUserHandle.myUserId());
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    public static class ShouldUpRecreateTask extends MethodProxy {

        @Override
        public String getMethodName() {
            return "shouldUpRecreateTask";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return false;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    public static class GetCallingPackage extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getCallingPackage";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            return VActivityManager.get().getCallingPackage(token);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetPackageForIntentSender extends MethodProxy {
        @Override
        public String getMethodName() {
            return "getPackageForIntentSender";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IInterface sender = (IInterface) args[0];
            if (sender != null) {
                IntentSenderData data = VActivityManager.get().getIntentSender(sender.asBinder());
                if (data != null) {
                    return data.creator;
                }
            }
            return super.call(who, method, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    @SuppressWarnings("unchecked")
    static class PublishContentProviders extends MethodProxy {

        @Override
        public String getMethodName() {
            return "publishContentProviders";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetServices extends MethodProxy {
        @Override
        public String getMethodName() {
            return "getServices";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int maxNum = (int) args[0];
            int flags = (int) args[1];
            return VActivityManager.get().getServices(maxNum, flags).getList();
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GrantUriPermissionFromOwner extends MethodProxy {

        @Override
        public String getMethodName() {
            return "grantUriPermissionFromOwner";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class SetServiceForeground extends MethodProxy {

        @Override
        public String getMethodName() {
            return "setServiceForeground";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String appName = PClient.get().getCurrentPackage();
            if (!getConfig().isAllowServiceStartForeground() && !SpecialComponentList.isAtGMailList(appName)) { // 4.1.2
                return 0;
            }
            ComponentName component = (ComponentName) args[0];
            IBinder token = (IBinder) args[1];
            int id = (int) args[2];
            Notification notification = (Notification) args[3];
            boolean removeNotification = false;
            if ((args[4] instanceof Boolean)) {
                removeNotification = (boolean) args[4];
            } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N || !(args[4] instanceof Integer)) {
                removeNotification = false;
            } else if ((((int) args[4]) & 1) == 0) { // lds
                removeNotification = false;
            } else {
                removeNotification = true;
            }
            if (!VNotificationManager.get().dealNotification(id, notification, getAppPkg())) {
                return (int) 0;  // lds
            }
            /**
             * `BaseStatusBar#updateNotification` aosp will use use
             * `new StatusBarIcon(...notification.getSmallIcon()...)`
             *  while in samsung SystemUI.apk ,the corresponding code comes as
             * `new StatusBarIcon(...pkgName,notification.icon...)`
             * the icon comes from `getSmallIcon.getResource`
             * which will throw an exception on :x process thus crash the application
             */
            if (notification != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                    (Build.BRAND.equalsIgnoreCase("samsung") || Build.MANUFACTURER.equalsIgnoreCase("samsung"))) {
                notification.icon = getHostContext().getApplicationInfo().icon;
                Icon icon = Icon.createWithResource(getHostPkg(), notification.icon);
                Reflect.on(notification).call("setSmallIcon", icon);
            }

            VActivityManager.get().setServiceForeground(component, token, id, notification, removeNotification);  // lds
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class UpdateDeviceOwner extends MethodProxy {

        @Override
        public String getMethodName() {
            return "updateDeviceOwner";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

    }


    static class GetIntentForIntentSender extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getIntentForIntentSender";
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) {
            Intent intent = (Intent) result;
            if (intent != null) {
                Intent selector = intent.getSelector();
                if (selector != null) {
                    Intent targetIntent = selector.getParcelableExtra("_VA_|_intent_");
                    if (targetIntent != null) {
                        return targetIntent;
                    }
                }
            }
            return intent;
        }
    }


    static class UnbindFinished extends MethodProxy {

        @Override
        public String getMethodName() {
            return "unbindFinished";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            Intent service = (Intent) args[1];
            boolean doRebind = (boolean) args[2];
            VActivityManager.get().unbindFinished(token, service, doRebind);
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess() || isServerProcess();
        }
    }

    public static class StartActivityIntentSender extends MethodProxy {
        @Override
        public String getMethodName() {
            return "startActivityIntentSender";
        }

        /*
        public int startActivityIntentSender(IApplicationThread caller, IntentSender intent,
                    Intent fillInIntent, String resolvedType, IBinder resultTo, String resultWho,
                    int requestCode, int flagsMask, int flagsValues, Bundle options)

        public int startActivityIntentSender(IApplicationThread caller, IIntentSender target,
                    IBinder whitelistToken, Intent fillInIntent, String resolvedType, IBinder resultTo,
                    String resultWho, int requestCode, int flagsMask, int flagsValues, Bundle bOptions)
         */
        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int intentIndex;
            int resultToIndex;
            int resultWhoIndex;
            int optionsIndex;
            int requestCodeIndex;
            int flagsMaskIndex;
            int flagsValuesIndex;
            if (BuildCompat.isOreo()) {
                intentIndex = 3;
                resultToIndex = 5;
                resultWhoIndex = 6;
                requestCodeIndex = 7;
                flagsMaskIndex = 8;
                flagsValuesIndex = 9;
                optionsIndex = 10;
            } else {
                intentIndex = 2;
                resultToIndex = 4;
                resultWhoIndex = 5;
                requestCodeIndex = 6;
                flagsMaskIndex = 7;
                flagsValuesIndex = 8;
                optionsIndex = 9;
            }
            Intent originFillIn = (Intent) args[intentIndex];
            IBinder resultTo = (IBinder) args[resultToIndex];
            String resultWho = (String) args[resultWhoIndex];
            int requestCode = (int) args[requestCodeIndex];
            Bundle options = (Bundle) args[optionsIndex];
            int flagsMask = (int) args[flagsMaskIndex];
            int flagsValues = (int) args[flagsValuesIndex];
            Intent fillIn = new Intent();
            IInterface sender;

            // 4.0.2
            Object targetTemp = args[1];
            IInterface target = (targetTemp instanceof IInterface) ? ((IInterface) targetTemp) : IntentSender.mTarget.get(targetTemp);
            fillIn.putExtra("_VA_|_ext_", new IntentSenderExtData(target.asBinder(), originFillIn, resultTo, resultWho, requestCode, options, flagsMask, flagsValues));
            VLog.e(TAG, "startActivityIntentSender target " + targetTemp + ", originFillIn " + originFillIn + ", resultTo " + resultTo + ", resultWho " + resultWho + ", options " + options + ", flagsMask " + flagsMask + ", flagsValues " + flagsValues + ", token " + target.asBinder() + ", fillIn " + fillIn);
            if (MethodProxies.handleSendIntentSender(PCore.get().getContext(), target, originFillIn, resultTo,
                    resultWho, requestCode, flagsMask, flagsValues, options, null, false, -1)) { // 4.1.2
                return (int) 0;
            }
            args[intentIndex] = fillIn;
            return super.call(who, method, args);
        }
    }

    static class SendIntentSender extends MethodProxy {

        @Override
        public String getMethodName() {
            return "sendIntentSender";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IInterface sender = (IInterface) args[0];
            // after [parameter] code
            int intentIndex = ArrayUtils.indexOfObject(args, Integer.class, 1) + 1;
            Intent fillIn = (Intent) args[intentIndex];
            Bundle options = (Bundle) args[args.length - 1];
            int permissionIndex = args.length - 2;
            if (args[permissionIndex] instanceof String) {
                args[permissionIndex] = null;
            }
            IntentSenderExtData ext = new IntentSenderExtData(sender.asBinder(), fillIn, null, null, 0, options, 0, 0);
            Intent newFillIn = new Intent();
            newFillIn.putExtra("_VA_|_ext_", ext);

            // 4.1.2
            int v3 = ArrayUtils.indexOfObject(args, IInterface.class, 1);
            IInterface intentReceiver = v3 >= 0 ? ((IInterface) args[v3]) : null;
            if (handleSendIntentSender(PCore.get().getContext(), sender, fillIn, null, null, -1, 0, 0, options, intentReceiver, false, -1)) {
                return (int) 0;
            }

            args[intentIndex] = newFillIn;
            return super.call(who, method, args);
        }
    }

    public static class GetAppTasks extends MethodProxy {
        private String mPkgName;

        @Override
        public String getMethodName() {
            return "getAppTasks";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args); // lds
            return super.call(who, method, args);
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable { // 4.1.2
            ActivityManager.RecentTaskInfo recentTaskInfo = null;
            if (result != null && ((result instanceof List))) {
                List appTasks = (List) result;
                Iterator it = appTasks.iterator();
                while (it.hasNext()) {
                    Object next = it.next();
                    if (Build.VERSION.SDK_INT >= 26) {
                        if (!(next instanceof IBinder)) {
                            VLog.e("VAM", "getAppTasks appTask null or not IBinder");
                            continue;
                        }
                        Object iBinder = mirror.android.app.IAppTask.Stub.asInterface(((IBinder) next));
                        if (iBinder == null) {
                            VLog.e("VAM", "getAppTasks iBinder null");
                        }
                    } else {
                        recentTaskInfo = ((next == null) ? null : mirror.android.app.IAppTask.getTaskInfo(next));
                    }
                    if (recentTaskInfo == null) {
                        VLog.e("VAM", "getAppTasks getTaskInfo null");
                        continue;
                    }
                    VLog.v("VAM", "getAppTasks taskInfo " + recentTaskInfo);
                    String packageName = TextUtils.isEmpty(this.mPkgName) ? PClient.get().getCurrentPackage() : mPkgName;

                    if (VActivityManager.get().isAppTask(MethodProxy.getAppUserId(), recentTaskInfo.id, packageName)) {
                        continue;
                    }

                    it.remove();
                    VLog.d("VAM", "getAppTasks " + recentTaskInfo + " isAppTask false, , appTasks size " + appTasks.size(), new Object[0]);
                }
            }

            mPkgName = null;
            return super.afterCall(who, method, args, result);
        }
    }

    /*
    *     int bindIsolatedService(in IApplicationThread caller, in IBinder token, in Intent service,
            in String resolvedType, in IServiceConnection connection, int flags,
            in String instanceName, in String callingPackage, int userId);
    * */
    static class BindServiceQ extends BindService {

        @Override
        public String getMethodName() {
            return "bindIsolatedService";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            args[7] = PCore.get().getHostPkg();
            // 4.0.2
            instanceName.set(null);
            if (Build.VERSION.SDK_INT > 28 && args != null && args.length > 6 && ((args[6] instanceof String))) {
                instanceName.set((String) args[6]);
                args[6] = null;
                VLog.e(TAG, "bindIsolatedService instanceName " + ((String) instanceName.get()));
            }
            return super.call(who, method, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess() || isServerProcess();
        }
    }

    static class BindService extends MethodProxy {
        ThreadLocal<String> instanceName; // 4.0.2

        public static final HashSet<String> mBlockAction = new HashSet<>();
        public static final HashSet<String> mBlockClsName = new HashSet<>();

        static {
            mBlockAction.add("com.android.vending.contentfilters.IContentFiltersService.BIND");
            mBlockAction.add("com.google.android.apps.gcs.NETWORK_STATUS_RECEIVER");
            mBlockAction.add("com.google.android.gms.carsetup.DRIVING_MODE");
            mBlockAction.add("com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START");
            mBlockClsName.add("com.google.android.finsky.contentfilter.impl.ContentFiltersService");
            mBlockClsName.add("com.google.android.gms.phenotype.service.sync.PackageUpdateTaskService");
        }

        BindService() {
            this.instanceName = new ThreadLocal();
        }

        @Override
        public String getMethodName() {
            return "bindService";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IInterface caller = (IInterface) args[0];
            IBinder token = (IBinder) args[1];
            Intent service = (Intent) args[2];
            String resolvedType = (String) args[3];
            IServiceConnection conn = (IServiceConnection) args[4];
            int flags = (int) args[5];
            int userId = VUserHandle.myUserId();
            if (isServerProcess()) {
                userId = service.getIntExtra("_VA_|_user_id_", VUserHandle.USER_NULL);
            }
            if (service != null && mBlockAction.contains(service.getAction())) {
                return 0;
            }
            if (userId == VUserHandle.USER_NULL) {
                return method.invoke(who, args);
            }
            ServiceInfo serviceInfo = PCore.get().resolveServiceInfo(service, userId);
            VLog.e(TAG, method.getName() + " token " + token + ", caller " + caller + ", resolvedType " + resolvedType + ", flags " + flags + ", service " + service + ", serviceInfo " + serviceInfo + ", callingPid " + Binder.getCallingPid() + ", callingUid " + Binder.getCallingUid());
            if (service != null && service.getAction() != null) {
                VLog.e(TAG, method.getName() + " service " + service + ", action " + service.getAction());
            }
            if (serviceInfo != null && isFaceBookFilter(serviceInfo.packageName)) { // lds
                if (MethodProxy.isAppProcess()
                        && GmsSupport.isGmsApp(serviceInfo.packageName) // 4.0.2
                        && !SpecialComponentList.isGmsAppOrSupportGmsAppListContains(PClient.get().getCurrentPackage())
                        && PCore.get().getGoogleToolsState() != GmsSupport.GmsState.ENABLE_GMS_ALLUSER) { // 4.0.2
                    return 0;
                }
                if (mBlockClsName.contains(serviceInfo.name)) {
                    return 0;
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    service.setComponent(new ComponentName(serviceInfo.packageName, serviceInfo.name));
                }
                fixGmsAnr(conn);
                ServiceConnectionDelegate connDelegate = ServiceConnectionDelegate.getDelegate(conn); // lds
                return VActivityManager.get().bindService(caller.asBinder(), token, service, resolvedType,
                        connDelegate, flags, userId, instanceName.get(), PClient.get().getCurrentPackage());
            }

            if (instanceName.get() != null && args != null && args.length > 6 && args[6] == null) { // 4.0.2
                args[6] = instanceName.get();
            }
            ResolveInfo resolveInfo = PCore.get().getUnHookPackageManager().resolveService(service, 0);
            if (resolveInfo == null) {
                return (int) 0;
            }

            if ((MethodProxy.isAppProcess()) && (AdProxyManager.get().isInited())) { // lds
                method.invoke(who, args); // todo ludashi 有点诡异的代码，这里不是return?  难道要调两次?
            }
            if (!isVisiblePackage(resolveInfo.serviceInfo.applicationInfo)) {
                return 0;
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess() || isServerProcess();
        }
    }

    private static void fixGmsAnr(IServiceConnection conn) { // my
        try {
            WeakReference<Object> weakDispatcher =
                    Reflect.on(conn).field("mDispatcher").get();
            if (weakDispatcher != null) {
                Object dispatcher = weakDispatcher.get();
                if (dispatcher != null) {
                    Object connection = Reflect.on(dispatcher).field("mConnection").get();
                    if (connection != null && connection.getClass().getCanonicalName()
                            .contains("GooglePlayServicesConnection")) {
                        Field fieldQueue = connection.getClass().getDeclaredField("queue");
                        fieldQueue.setAccessible(true);
                        fieldQueue.set(connection, new LinkedBlockingQueue<IBinder>(50));
                    }
                }
            }
        } catch (Throwable e) {
            //
        }
    }

    static class StartService extends MethodProxy {
        public static final HashSet<String> mBlockAction = new HashSet<>();
        public static final HashSet<String> mBlockClsName = new HashSet<>();

        static {
            mBlockAction.add("com.google.android.gms.chimera.container.LOG_LOAD_ATTEMPT");
            mBlockAction.add("com.android.vending.contentfilters.IContentFiltersService.BIND");
            mBlockAction.add("com.google.android.chimera.FileApkManager.DELETE_UNUSED_FILEAPKS");
            mBlockAction.add("com.google.android.gms.update.INSTALL_UPDATE");
            mBlockAction.add("com.google.android.gms.common.operation.LOG_CORE_ANALYTICS");
            mBlockAction.add("com.google.android.gms.chimera.debug.WRITE_JOURNAL_UPDATE_ACTION");
            mBlockClsName.add("com.google.android.finsky.contentfilter.impl.ContentFiltersService");
            mBlockClsName.add("com.google.android.gsf.update.SystemUpdateService");
            mBlockClsName.add("com.google.android.gms.update.SystemUpdateService");
            mBlockClsName.add("com.google.android.gms.usagereporting.service.UsageReportingService");
            mBlockClsName.add("com.google.android.gms.clearcut.uploader.QosUploaderChimeraService");
            mBlockClsName.add("com.google.android.gms.phenotype.service.sync.PackageUpdateTaskService");
            mBlockClsName.add("com.google.android.gms.telephonyspam.sync.SpamListSyncTaskService");
            mBlockClsName.add("com.google.android.gms.chimera.container.FileApkIntentOperation$ExternalFileApkService");
        }

        @Override
        public String getMethodName() {
            return "startService";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            Intent service = (Intent) args[1];
            String resolvedType = (String) args[2];
            if (service == null) {
                return null;
            }
            if (service.getComponent() != null
                    && getHostPkg().equals(service.getComponent().getPackageName())) {
                return method.invoke(who, args);
            }
            if (service.getComponent() != null) { // my
                String v6 = service.getComponent().getClassName();
                if (mBlockClsName.contains(v6)) {
                    return null;
                }
            }

            if (mBlockAction.contains(service.getAction())) { // my
                return null;
            }

            int userId = VUserHandle.myUserId();
            if (isServerProcess()) {
                userId = service.getIntExtra("_VA_|_user_id_", VUserHandle.USER_NULL);
            }
            service.setDataAndType(service.getData(), resolvedType);
            ServiceInfo serviceInfo = PCore.get().resolveServiceInfo(service, VUserHandle.myUserId());
            int foregroundServiceType = serviceInfo == null || Build.VERSION.SDK_INT < 29 || PCore.get().getTargetSdkVersion() < 29 ? 0 : ServiceInfo_m.mForegroundServiceType(serviceInfo);
            VLog.i("VAM", method.getName() + " userId " + userId + ", resolvedType " + resolvedType + ", service " + service + ", serviceInfo " + serviceInfo + ", mForegroundServiceType " + foregroundServiceType + ", callingPid " + Binder.getCallingPid() + ", callingUid " + Binder.getCallingUid());
            if (serviceInfo != null && (MethodProxy.isFaceBookFilter(serviceInfo.packageName))) { // lds
                return VActivityManager.get().startService(service, resolvedType, userId, foregroundServiceType);// 4.1.2
            }
            ResolveInfo resolveInfo = PCore.get().getUnHookPackageManager().resolveService(service, 0);
            if (resolveInfo == null || !isVisiblePackage(resolveInfo.serviceInfo.applicationInfo)) {
                return null;
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess() || isServerProcess();
        }
    }

    public static class StartActivityAndWait extends StartActivity {
        @Override
        public String getMethodName() {
            return "startActivityAndWait";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return super.call(who, method, args);
        }
    }

    static class PublishService extends MethodProxy {

        @Override
        public String getMethodName() {
            return "publishService";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            if (!VActivityManager.get().isVAServiceToken(token)) {
                return method.invoke(who, args);
            }
            Intent intent = (Intent) args[1];
            IBinder service = (IBinder) args[2];
            VActivityManager.get().publishService(token, intent, service);
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    @SuppressWarnings("unchecked")
    static class GetRunningAppProcesses extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getRunningAppProcesses";
        }

        @Override
        public synchronized Object call(Object who, Method method, Object... args) throws Throwable {
            List<ActivityManager.RunningAppProcessInfo> _infoList = (List<ActivityManager.RunningAppProcessInfo>) method
                    .invoke(who, args);
            if (_infoList == null) {
                return null;
            }
            List<ActivityManager.RunningAppProcessInfo> infoList = new ArrayList<>(_infoList);
            Iterator<ActivityManager.RunningAppProcessInfo> it = infoList.iterator();
            while (it.hasNext()) {
                ActivityManager.RunningAppProcessInfo info = it.next();
                if (info.uid == getRealUid()) {
                    if (VActivityManager.get().isAppPid(info.pid)) {
                        int vuid = VActivityManager.get().getUidByPid(info.pid);
                        int userId = VUserHandle.getUserId(vuid);
                        if (userId != getAppUserId()) {
                            it.remove();
                            continue;
                        }
                        List<String> pkgList = VActivityManager.get().getProcessPkgList(info.pid);
                        String processName = VActivityManager.get().getAppProcessName(info.pid);
                        if (processName != null) {
                            info.importanceReasonCode = 0;
                            info.importanceReasonPid = 0;
                            info.importanceReasonComponent = null;
                            info.processName = processName;
                        }
                        info.pkgList = pkgList.toArray(new String[0]);
                        info.uid = vuid;
                    } else {
                        if (info.processName.startsWith(getConfig().getHostPackageName())
                                || info.processName.startsWith(getConfig().get32bitEnginePackageName())) {
                            it.remove();
                        }
                    }
                }
            }
            return infoList;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class SetPackageAskScreenCompat extends MethodProxy {

        @Override
        public String getMethodName() {
            return "setPackageAskScreenCompat";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1) {
                if (args.length > 0 && args[0] instanceof String) {
                    args[0] = getHostPkg();
                }
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    public static class GetCallingActivity extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getCallingActivity";
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if (result != null) { // 4.0.2
                ComponentName componentName = VActivityManager.get().getCallingActivity(((IBinder) args[0]));
                return componentName == null ? super.afterCall(who, method, args, result) : componentName;
            }

            return super.afterCall(who, method, args, result);
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            // 4.0.2
            ComponentName componentName = VActivityManager.get().getCallingActivity(token);
            VLog.e(TAG, "getCallingActivity " + componentName);
            return componentName == null ? super.call(who, method, args) : componentName;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetCurrentUser extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getCurrentUser";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            try {
                return UserInfo.ctor.newInstance(0, "user", VUserInfo.FLAG_PRIMARY);
            } catch (Throwable e) {
                e.printStackTrace();
            }
            return null;
        }
    }


    static class KillApplicationProcess extends MethodProxy {

        @Override
        public String getMethodName() {
            return "killApplicationProcess";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (args.length > 1 && args[0] instanceof String && args[1] instanceof Integer) {
                String processName = (String) args[0];
                int uid = (int) args[1];
                VActivityManager.get().killApplicationProcess(processName, uid);
                return 0;
            }
            return 0;//method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class KillBackgroundProcesses extends MethodProxy {
        @Override
        public String getMethodName() {
            return "killBackgroundProcesses";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (args[0] instanceof String) {
                String pkg = (String) args[0];
                VActivityManager.get().killAppByPkg(pkg, getAppUserId());
                return 0;
            }
            return super.call(who, method, args);
        }
    }

    public static class StartActivityAsUser extends StartActivity {

        @Override
        public String getMethodName() {
            return "startActivityAsUser";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return super.call(who, method, args);
        }
    }


    static class CheckPermission extends MethodProxy {

        @Override
        public String getMethodName() {
            return "checkPermission";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String permission = (String) args[0];
            if ("android.permission.ACCOUNT_MANAGER".equals(permission) || !permission.startsWith("android.permission")) {
                return PackageManager.PERMISSION_GRANTED;
            }
            int pid = (int) args[1];
            int uid = (int) args[2];
            String appPkgName = PClient.get().getCurrentPackage();
            return VActivityManager.get().checkPermission(permission, pid, uid, appPkgName);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

    }

    static class CheckPermissionWithToken extends MethodProxy {

        @Override
        public String getMethodName() {
            return "checkPermissionWithToken";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String permission = (String) args[0];
            int pid = (int) args[1];
            int uid = (int) args[2];
            String appPkgName = PClient.get().getCurrentPackage();
            return VActivityManager.get().checkPermission(permission, pid, uid, appPkgName); // 4.0.2
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

    }


    static class StartActivityAsCaller extends StartActivity {

        @Override
        public String getMethodName() {
            return "startActivityAsCaller";
        }
    }


    static class HandleIncomingUser extends MethodProxy {

        @Override
        public String getMethodName() {
            return "handleIncomingUser";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int lastIndex = args.length - 1;
            if (args[lastIndex] instanceof String) {
                args[lastIndex] = getHostPkg();
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

    }


    @SuppressWarnings("unchecked")
    public static class GetTasks extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getTasks";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            List<ActivityManager.RunningTaskInfo> runningTaskInfos = (List<ActivityManager.RunningTaskInfo>) method
                    .invoke(who, args);
            for (ActivityManager.RunningTaskInfo info : runningTaskInfos) {
                AppTaskInfo taskInfo = VActivityManager.get().getTaskInfo(info.id);
                if (taskInfo != null) {
                    info.topActivity = taskInfo.topActivity;
                    info.baseActivity = taskInfo.baseActivity;
                }
            }
            return runningTaskInfos;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetPersistedUriPermissions extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPersistedUriPermissions";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    // lds
    static class RegisterReceiverWithFeature extends RegisterReceiver {
        public RegisterReceiverWithFeature() {
            ((RegisterReceiver) this).isFeature = true;
        }

        @Override
        public String getMethodName() {
            return "registerReceiverWithFeature";
        }
    }

    static class RegisterReceiver extends MethodProxy {
        protected boolean isFeature = false;  // lds
        private static int IDX_IIntentReceiver = 2;
        private static int IDX_RequiredPermission = 4;
        private static int IDX_IntentFilter = 3;

        private WeakHashMap<IBinder, IIntentReceiver> mProxyIIntentReceivers = new WeakHashMap<>();

        @Override
        public String getMethodName() {
            return "registerReceiver";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            if (isFeature) { //  4.1.2 , 修正后，就可以运行android12了
                int v0 = ArrayUtils.indexOfObject(args, IInterface.class, 1);
                int v4 = 4;
                if (v0 >= 1) {
                    RegisterReceiver.IDX_IIntentReceiver = v0;
                } else {
                    RegisterReceiver.IDX_IIntentReceiver = BuildCompat.isS() ? 4 : 3;
                }

                int v5 = ArrayUtils.indexOfObject(args, IntentFilter.class, 0);
                int indexRequiredPermission = 5;
                if (v5 >= 1) {
                    RegisterReceiver.IDX_IntentFilter = v5;
                } else {
                    if (BuildCompat.isS()) {
                        v4 = 5;
                    }

                    RegisterReceiver.IDX_IntentFilter = v4;
                }

                int v3 = ArrayUtils.indexOfObject(args, String.class, v5);
                if (v3 > v5) {
                    RegisterReceiver.IDX_RequiredPermission = v3;
                } else if (BuildCompat.isR()) {
                    if (BuildCompat.isS()) {
                        indexRequiredPermission = 6;
                    }

                    RegisterReceiver.IDX_RequiredPermission = indexRequiredPermission;
                }

                VLog.e(TAG, this.getMethodName() + " hasFeatureId " + this.isFeature + ", indexRequiredPermission " + indexRequiredPermission + ", indexIntentFilter " + v5 + ", indexIIntentReceiver " + v0);
            }

            args[IDX_RequiredPermission] = null;
            IntentFilter filter = (IntentFilter) args[IDX_IntentFilter];
            if (filter == null) {
                return method.invoke(who, args);
            }
            filter = new IntentFilter(filter);
            if (filter.hasCategory("__VA__|_static_receiver_")) { // 4.0.2
                mirror.android.content.IntentFilter.mCategories.get(filter).remove("__VA__|_static_receiver_");
                return method.invoke(who, args);
            }

            SpecialComponentList.protectIntentFilter(filter);
            args[IDX_IntentFilter] = filter;
            if (args.length > IDX_IIntentReceiver && args[IDX_IIntentReceiver] instanceof IIntentReceiver) {
                final IInterface old = (IInterface) args[IDX_IIntentReceiver];
                if (!(old instanceof IIntentReceiverProxy)) {
                    final IBinder token = old.asBinder();
                    if (token != null) {
                        token.linkToDeath(new IBinder.DeathRecipient() {
                            @Override
                            public void binderDied() {
                                token.unlinkToDeath(this, 0);
                                mProxyIIntentReceivers.remove(token);
                            }
                        }, 0);
                        IIntentReceiver proxyIIntentReceiver = mProxyIIntentReceivers.get(token);
                        if (proxyIIntentReceiver == null) {
                            proxyIIntentReceiver = new IIntentReceiverProxy(old, filter);
                            mProxyIIntentReceivers.put(token, proxyIIntentReceiver);
                        }
                        WeakReference mDispatcher = LoadedApk.ReceiverDispatcher.InnerReceiver.mDispatcher.get(old);
                        if (mDispatcher != null) {
                            LoadedApk.ReceiverDispatcher.mIIntentReceiver.set(mDispatcher.get(), proxyIIntentReceiver);
                            args[IDX_IIntentReceiver] = proxyIIntentReceiver;
                        }
                    }
                }
            }
            return method.invoke(who, args);
        }


        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

        private static class IIntentReceiverProxy extends IIntentReceiver.Stub {

            IInterface mOld;
            IntentFilter mFilter;

            IIntentReceiverProxy(IInterface old, IntentFilter filter) {
                this.mOld = old;
                this.mFilter = filter;
            }

            public void performReceive(Intent intent, int resultCode, String data, Bundle extras, boolean ordered,
                                       boolean sticky, int sendingUser) {
                Intent intentTmp; // 4.1.2
                Bundle extraData = intent.getExtras();
                BroadcastIntentData intentData = null;
                int flags = intent.getFlags();
                if (extraData != null) {
                    extraData.setClassLoader(BroadcastIntentData.class.getClassLoader());
                    intentData = extraData.getParcelable("_MS_|_data_");
                }
                if (intentData != null) {
                    if (intentData.userId != VUserHandle.myUserId()) {
                        return;
                    }
                    intentTmp = intentData.intent;
                } else {
                    SpecialComponentList.unprotectIntent(intent);
                    intentTmp = intent;
                }
                intentTmp.setFlags(flags);
                if (intent.getAction() != null) { // my
                    if (BroadcastIntent.getBlockAction().contains(intent.getAction())) {
                        return;
                    }

                    if ("com.google.android.chimera.MODULE_CONFIGURATION_CHANGED".equals(intent.getAction())) {
                        if (PClient.get().getCurrentPackage() != null && (PClient.get().getCurrentPackage().equals("jp.naver.line.android"))) {
                            return;
                        }
                    }
                }

                IIntentReceiverJB_Safely.performReceive(mOld, intentTmp, resultCode, data, extras, ordered, sticky, sendingUser);
            }

            @SuppressWarnings("unused")
            public void performReceive(Intent intent, int resultCode, String data, Bundle extras, boolean ordered,
                                       boolean sticky) {
                this.performReceive(intent, resultCode, data, extras, ordered, sticky, 0);
            }

        }
    }


    static class StopService extends MethodProxy {

        @Override
        public String getMethodName() {
            return "stopService";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IInterface caller = (IInterface) args[0];
            Intent intent = (Intent) args[1];
            String resolvedType = (String) args[2];
            intent.setDataAndType(intent.getData(), resolvedType);
            ComponentName componentName = intent.getComponent();
            PackageManager pm = PCore.getPM();
            if (componentName == null) {
                ResolveInfo resolveInfo = pm.resolveService(intent, 0);
                if (resolveInfo != null && resolveInfo.serviceInfo != null) {
                    componentName = new ComponentName(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
                }
            }
            if (componentName != null && !getHostPkg().equals(componentName.getPackageName())) {
                return VActivityManager.get().stopService(caller, intent, resolvedType);
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess() || isServerProcess();
        }
    }


    static class GetContentProvider extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getContentProvider";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String uri = null;
            int nameIdx = getProviderNameIndex();
            String name = (String) args[nameIdx];
            int myUserId = VUserHandle.myUserId();

            try { // 4.0.2
                if (name.contains("_va_start_uid_")) {
                    uri = ProxyContentProvider.splitUri(name);
                    myUserId = ProxyContentProvider.getMyUserId(name);
                    args[nameIdx] = uri;
                    name = uri;
                }
            } catch (Exception e) {
                //
            }

            if ((name.startsWith(StubManifest.STUB_CP_AUTHORITY)
                    || name.startsWith(StubManifest.STUB_CP_AUTHORITY_32BIT)
                    || name.equals(getConfig().get32bitHelperAuthority()))
                    || name.equals(getConfig().getBinderProviderAuthority())
                    || name.equals(ProxyFCPUriCompat.get().getAuthority())) {
                return method.invoke(who, args);
            }
            if (BuildCompat.isQ()) {
                int pkgIdx = nameIdx - 1;
                if (args[pkgIdx] instanceof String) {
                    args[pkgIdx] = getHostPkg();
                }
            }

            if (ProxyFCPUriCompat.get().isOutSide(name)) {
                args[nameIdx] = ProxyFCPUriCompat.get().unWrapperOutSide(name);
                return method.invoke(who, args);
            }

            int userId = VUserHandle.myUserId();
            ProviderInfo info;
            if ("com.google.android.gsf.gservices".equals(name)) {
                info = null;
            } else {
                info = VPackageManager.get().resolveContentProvider(name, 0, userId);
            }
            if (info != null && info.enabled && isAppPkg(info.packageName) && isFaceBookFilter(info.packageName)) { // lds
                ClientConfig config = VActivityManager.get().initProcess(info.packageName, info.processName, userId);
                if (config == null) {
                    return null;
                }
                args[nameIdx] = StubManifest.getStubAuthority(config.vpid, config.isExt);
                Object holder = method.invoke(who, args);
                if (holder == null) {
                    return null;
                }
                if (BuildCompat.isS()) { // 4.1.2
                    IInterface in = (IInterface) ContentProviderHolderOreo.provider.get(holder);
                    if (in != null) {
                        in = VActivityManager.get().acquireProviderClient(myUserId, info);
                    }

                    if (in == null) {
                        VLog.e("VAM", "acquireProviderClient fail: " + info.authority);
                        return null;
                    }

                    IInterface v13 = ProviderHook.createProxy(false, info.authority, in);
                    if (v13 != null) {
                        in = v13;
                    }

                    ContentProviderHolderOreo.provider.set(holder, in);
                    ContentProviderHolderOreo.info.set(holder, info);
                    return holder;
                }
                if (BuildCompat.isOreo()) {
                    IInterface provider = ContentProviderHolderOreo.provider.get(holder);
                    if (provider != null) {
                        provider = VActivityManager.get().acquireProviderClient(userId, info);
                    }
                    if (provider == null) {
                        VLog.e("VAM", "acquireProviderClient fail: " + info.authority + "(" + info.processName + ")");
                        return null;
                    }
                    ContentProviderHolderOreo.provider.set(holder, provider);
                    ContentProviderHolderOreo.info.set(holder, info);
                } else {
                    IInterface provider = IActivityManager.ContentProviderHolder.provider.get(holder);
                    if (provider != null) {
                        provider = VActivityManager.get().acquireProviderClient(userId, info);
                    }
                    if (provider == null) {
                        VLog.e("VAM", "acquireProviderClient fail: " + info.authority);
                        return null;
                    }
                    IActivityManager.ContentProviderHolder.provider.set(holder, provider);
                    IActivityManager.ContentProviderHolder.info.set(holder, info);
                }
                return holder;
            }
            Object holder = method.invoke(who, args);
            if (holder != null) {
                if (BuildCompat.isOreo()) {
                    IInterface provider = ContentProviderHolderOreo.provider.get(holder);
                    info = ContentProviderHolderOreo.info.get(holder);
                    if (provider != null) {
                        provider = ProviderHook.createProxy(true, info.authority, provider);
                    }
                    ContentProviderHolderOreo.provider.set(holder, provider);
                } else {
                    IInterface provider = IActivityManager.ContentProviderHolder.provider.get(holder);
                    info = IActivityManager.ContentProviderHolder.info.get(holder);
                    if (provider != null) {
                        provider = ProviderHook.createProxy(true, info.authority, provider);
                    }
                    IActivityManager.ContentProviderHolder.provider.set(holder, provider);
                }
                return holder;
            }
            return null;
        }


        public int getProviderNameIndex() {
            if (BuildCompat.isQ()) {
                return 2;
            }
            return 1;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess() || isServerProcess();
        }
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public static class SetTaskDescription extends MethodProxy {
        @Override
        public String getMethodName() {
            return "setTaskDescription";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ActivityManager.TaskDescription td = (ActivityManager.TaskDescription) args[1];
            String label = td.getLabel();
            Bitmap icon = td.getIcon();

            // If the activity label/icon isn't specified, the application's label/icon is shown instead
            // Android usually does that for us, but in this case we want info about the contained app, not VIrtualApp itself
            if (label == null || icon == null) {
                Application app = PClient.get().getCurrentApplication();
                if (app != null) {
                    try {
                        if (label == null) {
                            label = app.getApplicationInfo().loadLabel(app.getPackageManager()).toString();
                        }
                        if (icon == null) {
                            Drawable drawable = app.getApplicationInfo().loadIcon(app.getPackageManager());
                            if (drawable != null) {
                                icon = DrawableUtils.drawableToBitMap(drawable);
                            }
                        }
                        td = new ActivityManager.TaskDescription(label, icon, td.getPrimaryColor());
                    } catch (Throwable e) {
                        e.printStackTrace();
                    }
                }
            }

            TaskDescriptionDelegate descriptionDelegate = PCore.get().getTaskDescriptionDelegate();
            if (descriptionDelegate != null) {
                td = descriptionDelegate.getTaskDescription(td);
            }

            args[1] = td;
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class StopServiceToken extends MethodProxy {

        @Override
        public String getMethodName() {
            return "stopServiceToken";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ComponentName componentName = (ComponentName) args[0];
            IBinder token = (IBinder) args[1];
            if (!VActivityManager.get().isVAServiceToken(token)) {
                return method.invoke(who, args);
            }
            int startId = (int) args[2];
            if (componentName != null) {
                return VActivityManager.get().stopServiceToken(componentName, token, startId);
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess() || isServerProcess();
        }
    }

    public static class StartActivityWithConfig extends StartActivity {
        @Override
        public String getMethodName() {
            return "startActivityWithConfig";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return super.call(who, method, args);
        }
    }

    static class StartNextMatchingActivity extends StartActivity {
        @Override
        public String getMethodName() {
            return "startNextMatchingActivity";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return false;
        }
    }

    // lds
    static class BroadcastIntentWithFeature extends BroadcastIntent {
        public BroadcastIntentWithFeature() {
            iAdd = 1;
        }

        @Override
        public String getMethodName() {
            return "broadcastIntentWithFeature";
        }
    }

    static class BroadcastIntent extends MethodProxy {
        public static final HashSet<String> mBlockAction = new HashSet<>();
        protected int iAdd = 0;  // lds

        static {
            mBlockAction.add("com.google.android.gms.walletp2p.phenotype.ACTION_PHENOTYPE_REGISTER");
            mBlockAction.add("com.facebook.zero.ACTION_ZERO_REFRESH_TOKEN");
            mBlockAction.add("com.google.android.gms.magictether.SCANNED_DEVICE");
            mBlockAction.add("com.google.android.gms.update.INSTALL_UPDATE");
            //mBlockAction.add("com.google.android.libraries.storage.protostore.SIGNAL_ACTION");
        }

        public static HashSet<String> getBlockAction() {
            return mBlockAction;
        }

        @Override
        public String getMethodName() {
            return "broadcastIntent";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            Intent intent = (Intent) args[iAdd + 1];
            if (mBlockAction.contains(intent.getAction())) {
                return 0;
            }
            String type = (String) args[iAdd + 2];
            intent.setDataAndType(intent.getData(), type);
            if (PCore.get().getAppCallback() != null) { // lds
                PCore.get().getAppCallback().handleIntent(intent);
            }
            Intent newIntent = handleIntent(intent);
            if (newIntent != null) {
                args[iAdd + 1] = newIntent;
            } else {
                return 0;
            }
            if (args[iAdd + 7] instanceof String || args[iAdd + 7] instanceof String[]) {
                // clear the permission
                args[iAdd + 7] = null;
            }
            MethodParameterUtils.replaceLastAppUid(args);
            if ((args[args.length - 1] instanceof Integer) && (int) args[args.length - 1] < 0) {
                args[args.length - 1] = PCore.get().myUserId();
            }
            try {
                return method.invoke(who, args);
            } catch (Throwable th) {
                return 0;
            }
        }


        private Intent handleIntent(final Intent intent) {
            final String action = intent.getAction();
            if ("android.intent.action.CREATE_SHORTCUT".equals(action)
                    || "com.android.launcher.action.INSTALL_SHORTCUT".equals(action)
                    || "com.aliyun.homeshell.action.INSTALL_SHORTCUT".equals(action)) {

                return getConfig().isAllowCreateShortcut() ? handleInstallShortcutIntent(intent) : null;

            } else if ("com.android.launcher.action.UNINSTALL_SHORTCUT".equals(action)
                    || "com.aliyun.homeshell.action.UNINSTALL_SHORTCUT".equals(action)) {

                handleUninstallShortcutIntent(intent);

            } else if (Intent.ACTION_MEDIA_SCANNER_SCAN_FILE.equals(action)) {
                return handleMediaScannerIntent(intent);
            } else if (BadgerManager.handleBadger(intent)) {
                return null;
            } else {
                return ComponentUtils.proxyBroadcastIntent(intent, VUserHandle.myUserId());
            }
            return intent;
        }

        private Intent handleMediaScannerIntent(Intent intent) {
            if (intent == null) {
                return null;
            }
            Uri data = intent.getData();
            if (data == null) {
                return intent;
            }
            String scheme = data.getScheme();
            if (!"file".equalsIgnoreCase(scheme)) {
                return intent;
            }
            String path = data.getPath();
            if (path == null) {
                return intent;
            }
            String newPath = ProNEngine.getRedirectedPath(path); // lds
            File newFile = new File(newPath);
            if (!newFile.exists()) {
                return intent;
            }
            intent.setData(Uri.fromFile(newFile));
            return intent;
        }

        private Intent handleInstallShortcutIntent(Intent intent) {
            Intent shortcut = intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT);
            if (shortcut != null) {
                ComponentName component = shortcut.resolveActivity(PCore.getPM());
                if (component != null) {
                    String pkg = component.getPackageName();
                    Intent newShortcutIntent = new Intent();
                    newShortcutIntent.addCategory(Intent.CATEGORY_DEFAULT);
                    newShortcutIntent.setAction(Constants.ACTION_SHORTCUT);
                    newShortcutIntent.setPackage(getHostPkg());
                    newShortcutIntent.putExtra("_VA_|_intent_", shortcut);
                    newShortcutIntent.putExtra("_VA_|_uri_", shortcut.toUri(0));
                    newShortcutIntent.putExtra("_VA_|_user_id_", VUserHandle.myUserId());
                    intent.removeExtra(Intent.EXTRA_SHORTCUT_INTENT);
                    intent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, newShortcutIntent);

                    Intent.ShortcutIconResource icon = intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE);
                    if (icon != null && !TextUtils.equals(icon.packageName, getHostPkg())) {
                        try {
                            Resources resources = PCore.get().getResources(pkg);
                            int resId = resources.getIdentifier(icon.resourceName, "drawable", pkg);
                            if (resId > 0) {
                                //noinspection deprecation
                                Drawable iconDrawable = resources.getDrawable(resId);
                                Bitmap newIcon = BitmapUtils.drawableToBitmap(iconDrawable);
                                if (newIcon != null) {
                                    intent.removeExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE);
                                    intent.putExtra(Intent.EXTRA_SHORTCUT_ICON, newIcon);
                                }
                            }
                        } catch (Throwable e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
            return intent;
        }

        private void handleUninstallShortcutIntent(Intent intent) {
            Intent shortcut = intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT);
            if (shortcut != null) {
                ComponentName componentName = shortcut.resolveActivity(getPM());
                if (componentName != null) {
                    Intent newShortcutIntent = new Intent();
                    newShortcutIntent.putExtra("_VA_|_uri_", shortcut.toUri(0));
                    newShortcutIntent.setClassName(getHostPkg(), Constants.SHORTCUT_PROXY_ACTIVITY_NAME);
                    newShortcutIntent.removeExtra(Intent.EXTRA_SHORTCUT_INTENT);
                    intent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, newShortcutIntent);
                }
            }
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetActivityClassForToken extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getActivityClassForToken";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            return VActivityManager.get().getActivityForToken(token);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GrantUriPermission extends MethodProxy {

        @Override
        public String getMethodName() {
            return "grantUriPermission";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            for (int i = 0; i < args.length; i++) {
                Object uri = args[i];
                if (uri instanceof Uri) {
                    Uri wrapperUri = ProxyFCPUriCompat.get().wrapperUri((Uri) uri);
                    if (wrapperUri != null) {
                        args[i] = wrapperUri;
                    }
                }
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class CheckGrantUriPermission extends MethodProxy {

        @Override
        public String getMethodName() {
            return "checkGrantUriPermission";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class ServiceDoneExecuting extends MethodProxy {

        @Override
        public String getMethodName() {
            return "serviceDoneExecuting";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            if (!VActivityManager.get().isVAServiceToken(token)) {
                return method.invoke(who, args);
            }
            int type = (int) args[1];
            int startId = (int) args[2];
            int res = (int) args[3];
            VActivityManager.get().serviceDoneExecuting(token, type, startId, res);
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class isUserRunning extends MethodProxy {
        @Override
        public String getMethodName() {
            return "isUserRunning";
        }

        @Override
        public Object call(Object who, Method method, Object... args) {
            int userId = (int) args[0];
            for (VUserInfo userInfo : VUserManager.get().getUsers()) {
                if (userInfo.id == userId) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetPackageProcessState extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPackageProcessState";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {

            return 4/*ActivityManager.PROCESS_STATE_FOREGROUND_SERVICE*/;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    public static class OverridePendingTransition extends MethodProxy {

        @Override
        public String getMethodName() {
            return "overridePendingTransition";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (!PClient.get().isDynamicApp()) {
                return 0;
            }
            return super.call(who, method, args);
        }
    }

    // lds
    static class GetIntentSenderWithSourceToken extends MethodProxy {
        @Override
        public final String getMethodName() {
            return "getIntentSenderWithSourceToken";
        }

        @Override
        public final Object call(Object who, Method method, Object[] args) throws Throwable {
            String creator = (String) args[1];
            args[1] = MethodProxy.getHostPkg();
            if ((args[args.length - 1] instanceof Integer)) {
                args[args.length - 1] = (int) 0;
            }

            String[] v5 = (String[]) args[7];
            ArrayUtils.indexOfFirst(args, IBinder.class);
            Intent[] intents = (Intent[]) args[6];
            if (intents.length > 0) {
                Intent v14 = new Intent(intents[intents.length - 1]);
                if (v5 != null && v5.length >= intents.length) {
                    v14.setDataAndType(v14.getData(), v5[intents.length - 1]);
                }

                Intent v7_1 = ComponentUtils.redirectIntentSender(((Integer) args[0]).intValue(), creator, v14);
                if (v7_1 == null) {
                    return null;
                }

                args[6] = new Intent[]{v7_1};
                args[7] = new String[]{null};
                args[8] = (int) (((int) (((Integer) args[8]))) & 0xFFFFFF00);
                IInterface v0 = (IInterface) method.invoke(who, args);
                if (v0 != null) {
                    IntentSenderData v1 = new IntentSenderData(creator, v0.asBinder(), v14, ((int) (((Integer) args[8]))), ((int) (((Integer) args[0]))), VUserHandle.myUserId(), PClient.get().getVUid());
                    VActivityManager.get().addOrUpdateIntentSender(v1);
                }

                return v0;
            }

            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return MethodProxy.isAppProcess();
        }
    }

    // 4.0.2
    static class GetUidForIntentSender extends MethodProxy {

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if (((result instanceof Integer)) && ((Integer) result) != MethodProxy.getRealUid()) {
                return result;
            }

            if (args != null && ((args[0] instanceof IInterface))) {
                IInterface v4 = (IInterface) args[0];
                int v5 = VActivityManager.get().getUidForIntentSender(v4.asBinder());
                return v5 < 0 ? result : ((int) VUserHandle.getAppId(v5));
            }

            return result;
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return super.call(who, method, args);
        }

        @Override
        public String getMethodName() {
            return "getUidForIntentSender";
        }

        @Override
        public boolean isEnable() {
            return MethodProxy.isAppProcess();
        }
    }

    // 4.0.2
    static class UpdateServiceGroup extends MethodProxy {

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return null;
        }

        @Override
        public String getMethodName() {
            return "updateServiceGroup";
        }

        @Override
        public boolean isEnable() {
            return MethodProxy.isAppProcess();
        }
    }

    // 4.1.2把ActivityManagerStub中的函数移到这里
    static class ActivityResumed extends StaticMethodProxy {
        public ActivityResumed() {
            super("activityResumed");
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            VActivityManager.get().onActivityResumed(token);
            return super.call(who, method, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    // 4.1.2把ActivityManagerStub中的函数移到这里
    static class ActivityDestroyed extends StaticMethodProxy {
        public ActivityDestroyed() {
            super("activityDestroyed");
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IBinder token = (IBinder) args[0];
            VActivityManager.get().onActivityDestroy(token);
            return super.call(who, method, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    // 4.1.2把ActivityManagerStub中的函数移到这里
    static class FinishActivity extends StaticMethodProxy {
        public FinishActivity() {
            super("finishActivity");
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (!AdProxyManager.get().isInited()) { // 4.0.2
                PCore.get().sendBroadcast(getHostPkg() + ".app.FINISH_ACTIVITY", "resume_activity_pkg_name", PClient.get().getCurrentPackage());
            }
            IBinder token = (IBinder) args[0];
            VActivityManager.get().onFinishActivity(token);
            // 4.0.2
            int index = ArrayUtils.indexOfLast(args, Intent.class, 0);
            if (index > 0) {
                Intent intent = ProxyFCPUriCompat.get().fakeFileUri(((Intent) args[index]));
                if (intent != null) {
                    args[index] = intent;
                }
            }
            return super.call(who, method, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    // 4.1.2把ActivityManagerStub中的函数移到这里
    static class FinishActivityAffinity extends StaticMethodProxy {
        public FinishActivityAffinity() {
            super("finishActivityAffinity");
        }

        @Override
        public Object call(Object who, Method method, Object... args) {
            IBinder token = (IBinder) args[0];
            return VActivityManager.get().finishActivityAffinity(getAppUserId(), token);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    // 4.1.2把ActivityManagerStub中的函数移到这里
    static class SetRequestedOrientation extends StaticMethodProxy {
        public SetRequestedOrientation() {
            super("setRequestedOrientation");
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            try {
                return super.call(who, method, args);
            } catch (Throwable e) {
                e.printStackTrace();
            }
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    @TargetApi(16)
    public static boolean handleSendIntentSender(Context context, Object sender, Intent fillIn, IBinder arg7,
                                                 String arg8, int arg9, int flags, int arg11, Bundle options,
                                                 final IInterface intentReceiver, boolean arg14, int arg15) { // 4.1.2
        if (sender != null && ((sender instanceof IInterface))) {
            IBinder v5 = ((IInterface) sender).asBinder();
            IntentSenderData data = VActivityManager.get().getIntentSender(v5);
            if (data == null) {
                return false;
            }
            final Intent v14 = data.intent;
            if (data.type != 2) {
                return false;
            }

            if (v14 == null) {
                return false;
            }

            if (fillIn != null) {
                v14.fillIn(fillIn, data.flags);
            }

            v14.setFlags(arg11 & flags | v14.getFlags() & (flags ^ -1));
            RecordItem v5_2 = arg7 == null ? null : RuntimeEnv.getRecord(arg7);
            if (v5_2 == null) {
                v14.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(v14, options);
            } else {
                Activity v5_3 = v5_2.activity;
                if (v5_3 == null) {
                    v14.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(v14, options);
                } else {
                    v5_3.startActivityForResult(v14, arg9, options);
                }
            }
            if (Build.VERSION.SDK_INT > 16 && intentReceiver != null) {
                final ConditionVariable lock = new ConditionVariable(false);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        IIntentReceiverJB_Safely.performReceive(intentReceiver, new Intent(v14), 0, null, null, false, false, UserHandle.myUserId());
                        lock.open();
                    }
                }).start();
                lock.block(10000L);
            }
            return true;
        }
        return false;
    }

    public static class GetCurrentUserId extends MethodProxy { // 4.1.2
        @Override
        public String getMethodName() {
            return "getCurrentUserId";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            VLog.d("VAM", "getCurrentUserId force return 0");
            return 0;
        }
    }

    static class GetInfoForIntentSender extends MethodProxy { // 4.1.2
        @Override
        public String getMethodName() {
            return "getInfoForIntentSender";
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if (((result instanceof Parcelable)) && args != null && ((args[0] instanceof IInterface))) {
                if (PendingIntentInfo.mCreatorUid(result) != MethodProxy.getRealUid()) {
                    return result;
                }

                IInterface sender = (IInterface) args[0];
                IntentSenderData origSender = VActivityManager.get().getIntentSender(sender.asBinder());
                VLog.d("VAM", "getInfoForIntentSender " + result + ", sender " + sender + ", pkg " + PendingIntentInfo.mCreatorPackage(result) + ", uid " + PendingIntentInfo.mCreatorUid(result) + ", origSender " + origSender + ", token " + sender.asBinder());
                if (origSender != null) {
                    int v5 = origSender.vuid;
                    if (v5 > 0) {
                        PendingIntentInfo.mCreatorUid(result, v5);
                    }
                }

                if (origSender != null) {
                    if (origSender.creator != null) {
                        PendingIntentInfo.mCreatorPackage(result, origSender.creator);
                    }
                }
            }

            return result;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }
}
