package com.aimline.pro.client.hook.providers;

import android.content.ContentValues;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.base.MethodBox;
import com.aimline.pro.client.hook.utils.MethodParameterUtils;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.VLog;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import mirror.android.content.AttributionSource;
import mirror.android.content.IContentProvider;

/**
 *
 */

public class ProviderHook implements InvocationHandler {
    private static final String TAG = "ProviderHook";

    public static final String QUERY_ARG_SQL_SELECTION = "android:query-arg-sql-selection";

    public static final String QUERY_ARG_SQL_SELECTION_ARGS =
            "android:query-arg-sql-selection-args";
    public static final String QUERY_ARG_SQL_SORT_ORDER = "android:query-arg-sql-sort-order";


    private static final Map<String, HookFetcher> PROVIDER_MAP = new HashMap<>();
    private static Map<Integer, Parcelable> PARCE_MAP = new HashMap<>(); // 4.1.2
    protected boolean mIsInternal;  // 4.1.2

    static {
        PROVIDER_MAP.put("settings", new HookFetcher() {
            @Override
            public ProviderHook fetch(boolean external, IInterface provider) {
                return new SettingsProviderHook(provider);
            }
        });
        PROVIDER_MAP.put("downloads", new HookFetcher() {
            @Override
            public ProviderHook fetch(boolean external, IInterface provider) {
                return new DownloadProviderHook(provider);
            }
        });
        PROVIDER_MAP.put("com.android.badge", new HookFetcher() {
            @Override
            public ProviderHook fetch(boolean external, IInterface provider) {
                return new BadgeProviderHook(provider);
            }
        });
        PROVIDER_MAP.put("com.huawei.android.launcher.settings", new HookFetcher() {
            @Override
            public ProviderHook fetch(boolean external, IInterface provider) {
                return new BadgeProviderHook(provider);
            }
        });
    }

    protected final Object mBase;

    public ProviderHook(Object base) {
        this.mBase = base;
    }

    public ProviderHook(Object base, boolean isInternal) {
        this.mIsInternal = false;
        this.mBase = base;
        this.mIsInternal = isInternal;
    }

    private static HookFetcher fetchHook(String authority) {
        HookFetcher fetcher = PROVIDER_MAP.get(authority);
        if (fetcher == null) {
            fetcher = new HookFetcher() {
                @Override
                public ProviderHook fetch(boolean external, IInterface provider) {
                    if (external) {
                        return new ExternalProviderHook(provider);
                    }
                    return new InternalProviderHook(provider, true);
                }
            };
        }
        return fetcher;
    }

    private static IInterface createProxy(IInterface provider, ProviderHook hook) {
        if (provider == null || hook == null) {
            return null;
        }
        return (IInterface) Proxy.newProxyInstance(provider.getClass().getClassLoader(), new Class[]{
                IContentProvider.TYPE,
        }, hook);
    }

    public static IInterface createProxy(boolean external, String authority, IInterface provider) {
        if (provider instanceof Proxy && Proxy.getInvocationHandler(provider) instanceof ProviderHook) {
            return provider;
        }
        ProviderHook.HookFetcher fetcher = ProviderHook.fetchHook(authority);
        if (fetcher != null) {
            ProviderHook hook = fetcher.fetch(external, provider);
            IInterface proxyProvider = ProviderHook.createProxy(provider, hook);
            if (proxyProvider != null) {
                provider = proxyProvider;
            }
        }
        return provider;
    }

    public Bundle call(MethodBox methodBox, String method, String arg, Bundle extras) throws InvocationTargetException {
        return methodBox.call();
    }

    public Uri insert(MethodBox methodBox, Uri url, ContentValues initialValues) throws InvocationTargetException {

        return (Uri) methodBox.call();
    }

    public Cursor query(MethodBox methodBox, Uri url, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder, Bundle originQueryArgs) throws InvocationTargetException {
        return (Cursor) methodBox.call();
    }

    public String getType(MethodBox methodBox, Uri url) throws InvocationTargetException {
        return (String) methodBox.call();
    }

    public int bulkInsert(MethodBox methodBox, Uri url, ContentValues[] initialValues) throws InvocationTargetException {
        return (int) methodBox.call();
    }

    public int delete(MethodBox methodBox, Uri url, String selection, String[] selectionArgs) throws InvocationTargetException {
        return (int) methodBox.call();
    }

    public int update(MethodBox methodBox, Uri url, ContentValues values, String selection,
                      String[] selectionArgs) throws InvocationTargetException {
        return (int) methodBox.call();
    }

    public ParcelFileDescriptor openFile(MethodBox methodBox, Uri url, String mode) throws InvocationTargetException {
        return (ParcelFileDescriptor) methodBox.call();
    }

    public AssetFileDescriptor openAssetFile(MethodBox methodBox, Uri url, String mode) throws InvocationTargetException {
        return (AssetFileDescriptor) methodBox.call();
    }

    // lds
    @Override
    public Object invoke(Object proxy, Method method, Object... args) throws Throwable {
        try {
            processArgs(method, args);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        MethodBox methodBox = new MethodBox(method, mBase, args);
        int start = Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2 ? 1 : 0;
        try {
            String name = method.getName();
            if ("call".equals(name)) {
                if (BuildCompat.isS()) { // 4.1.2
                    ++start;
                } else if (BuildCompat.isR()) {
                    start += 2;
                } else if (BuildCompat.isQ()) {
                    ++start;
                }
                String methodName = (String) args[start];
                String arg = (String) args[start + 1];
                Bundle extras = null;
                try { // my
                    extras = (Bundle) args[start + 2];
                } catch (Throwable ignore) {
                    //
                }
                return call(methodBox, methodName, arg, extras);
            } else if ("insert".equals(name)) {
                int newStart = BuildCompat.isR() ? start + 1 : start;
                if (!BuildCompat.isS()) { // 4.1.2
                    start = newStart;
                }
                Uri url = (Uri) args[start];
                ContentValues initialValues = (ContentValues) args[start + 1];
                return insert(methodBox, url, initialValues);
            } else if ("getType".equals(name)) {
                return getType(methodBox, (Uri) args[0]);
            } else if ("delete".equals(name)) {
                int newStart = BuildCompat.isR() ? start + 1 : start;
                if (!BuildCompat.isS()) { //4.1.2
                    start = newStart;
                }
                return BuildCompat.isR() ? deleteAboveR(methodBox, ((Uri) args[start]), ((Bundle) args[start + 1]))
                        : delete(methodBox, ((Uri) args[start]), ((String) args[start + 1]), ((String[]) args[start + 2]));
            } else if ("bulkInsert".equals(name)) {
                int newStart = BuildCompat.isR() ? start + 1 : start;
                if (!BuildCompat.isS()) { // 4.1.2
                    start = newStart;
                }
                Uri url = (Uri) args[start];
                ContentValues[] initialValues = (ContentValues[]) args[start + 1];
                return bulkInsert(methodBox, url, initialValues);
            } else if ("update".equals(name)) {
                int newStart = BuildCompat.isR() ? start + 1 : start;
                if (!BuildCompat.isS()) { // 4.1.2
                    start = newStart;
                }
                Uri url = (Uri) args[start];
                ContentValues values = (ContentValues) args[start + 1];
                return Build.VERSION.SDK_INT < 30 ? update(methodBox, url, values, ((String) args[start + 2]), ((String[]) args[start + 3]))
                        : updateAboveR(methodBox, url, values, ((Bundle) args[start + 2]));
            } else if ("openFile".equals(name)) {
                int newStart = BuildCompat.isR() ? start + 1 : start;
                if (!BuildCompat.isS()) { // 4.1.2
                    start = newStart;
                }
                Uri url = (Uri) args[start];
                String mode = (String) args[start + 1];
                return openFile(methodBox, url, mode);
            } else if ("openAssetFile".equals(name)) {
                int newStart = BuildCompat.isR() ? start + 1 : start;
                if (!BuildCompat.isS()) { // 4.1.2
                    start = newStart;
                }
                Uri url = (Uri) args[start];
                String mode = (String) args[start + 1];
                return openAssetFile(methodBox, url, mode);
            } else if ("query".equals(name)) {
                int newStart = BuildCompat.isR() ? start + 1 : start;
                if (BuildCompat.isS()) { // 4.1.2
                    newStart = start;
                }
                Uri url = (Uri) args[newStart];
                String[] projection = (String[]) args[newStart + 1];
                String selection = null;
                String[] selectionArgs = null;
                String sortOrder = null;
                Bundle queryArgs = null;
                if (BuildCompat.isOreo()) {
                    queryArgs = (Bundle) args[newStart + 2];
                    if (queryArgs != null) {
                        selection = queryArgs.getString(QUERY_ARG_SQL_SELECTION);
                        selectionArgs = queryArgs.getStringArray(QUERY_ARG_SQL_SELECTION_ARGS);
                        sortOrder = queryArgs.getString(QUERY_ARG_SQL_SORT_ORDER);
                    }
                } else {
                    selection = (String) args[start + 2];
                    selectionArgs = (String[]) args[start + 3];
                    sortOrder = (String) args[start + 4];
                }
                return query(methodBox, url, projection, selection, selectionArgs, sortOrder, queryArgs);
            }
            return methodBox.call();
        } catch (Throwable e) {
            VLog.w("ProviderHook", "call: %s (%s) with error", method.getName(), Arrays.toString(args));
            if (e instanceof InvocationTargetException) {
                throw e.getCause();
            }
            throw e;
        }
    }

    protected void processArgs(Method method, Object... args) {

    }

    public interface HookFetcher {
        ProviderHook fetch(boolean external, IInterface provider);
    }

    // lds
    public int updateAboveR(MethodBox methodBox, Uri url, ContentValues values, Bundle bundle) throws InvocationTargetException {
        return (int) methodBox.call();
    }

    // lds
    public int deleteAboveR(MethodBox methodBox, Uri url, Bundle bundle) throws InvocationTargetException {
        return (int) methodBox.call();
    }

    protected static int myUid() { // 4.1.2
        return PCore.get().myUid();
    }

    private int pracelKey(IBinder token, int uid) { // 4.1.2
        return (token + "|" + uid).hashCode();
    }

    protected Object getParceMapObj(Object token, int uid) { // 4.1.2
        if (token == null) {
            return null;
        }

        if (uid <= 0) {
            uid = ProviderHook.myUid();
        }

        IBinder iToken = AttributionSource.getToken(token);
        Object obj = ProviderHook.PARCE_MAP.get(Integer.valueOf(this.pracelKey(iToken, uid)));
        if (obj != null) {
            return obj;
        }

        Parcelable v5 = MethodParameterUtils.newInstance(token, uid, this.mIsInternal, TAG);
        if (v5 != null) {
            Map PARCE_MAP = ProviderHook.PARCE_MAP;
            synchronized (PARCE_MAP) {
                ProviderHook.PARCE_MAP.put(Integer.valueOf(this.pracelKey(iToken, uid)), v5);
                return v5;
            }
        }

        return null;
    }
}
