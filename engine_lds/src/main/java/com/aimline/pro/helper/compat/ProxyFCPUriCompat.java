package com.aimline.pro.helper.compat;

import android.content.ClipData;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.net.Uri.Builder;
import android.os.Build.VERSION;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.ServiceManagerNative;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.helper.utils.Reflect;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VUserHandle;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class ProxyFCPUriCompat {
    private static final boolean DEBUG = true;
    public static final String va_start_uid = "_va_start_uid_";
    public static final String va_end_uid = "_va_end_uid_";
    private static final String SUFFIX = "@_outside";
    private static final String TAG = "UriCompat";
    private static ProxyFCPUriCompat sInstance = new ProxyFCPUriCompat();

    public static ProxyFCPUriCompat get() {
        return sInstance;
    }

    private boolean isInsideuthority(String str) {
        return VPackageManager.get().isVirtualAuthority(str);
    }

    public boolean isOutSide(String str) {
        return str != null && str.endsWith(SUFFIX);
    }

    public String wrapperOutSide(String str) {
        if (str.lastIndexOf(SUFFIX) < 0) {
            return str + SUFFIX;
        }
        return str;
    }

    public String unWrapperOutSide(String str) {
        int lastIndexOf = str.lastIndexOf(SUFFIX);
        if (lastIndexOf > 0) {
            return str.substring(0, lastIndexOf);
        }
        return str;
    }

    public boolean needFake(Intent intent) {
        String str = intent.getPackage();
        if (str != null && PCore.get().isAppInstalled(str)) {
            return false;
        }
        ComponentName component = intent.getComponent();
        if (component == null || !PCore.get().isAppInstalled(component.getPackageName())) {
            return true;
        }
        return false;
    }

    public String getAuthority() {
        return PCore.getConfig().getProxyFileContentProviderAuthority();
    }

    private String encode(String str) throws UnsupportedEncodingException { // 4.0.2
        try {
            String v1 = Uri.parse(str).getAuthority();
            if (!TextUtils.isEmpty(v1) && !v1.contains("_va_start_uid_")) {
                return new String(Base64.encode(str.replace(v1, v1 + "_va_start_uid_"
                        + VUserHandle.myUserId() + "_va_end_uid_").getBytes("utf-8"), 10), "US-ASCII");
            }
        } catch (Exception v0) {
            v0.printStackTrace();
            return new String(Base64.encode(str.getBytes("utf-8"), 10), "US-ASCII");
        }

        return new String(Base64.encode(str.getBytes("utf-8"), 10), "US-ASCII");
    }

    private String decode(String str) throws UnsupportedEncodingException {
        return new String(Base64.decode(str.getBytes("US-ASCII"), 10), "utf-8");
    }

    public Uri wrapperUri(Uri uri) {
        if (uri == null) {
            return null;
        }
        String authority = uri.getAuthority();
        if (getAuthority().equals(authority) || !isInsideuthority(authority)) {
            return uri;
        }
        if (!ServiceManagerNative.CONTENT.equals(uri.getScheme())) {
            return null;
        }
        Builder builder = new Builder();
        builder.scheme(uri.getScheme());
        builder.authority(getAuthority()).appendPath("out");
        try {
            builder.appendQueryParameter("uri", encode(uri.toString()));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        Uri build = builder.build();
        Log.i(TAG, "fake uri:" + uri + "->" + build);
        return build;
    }

    public Uri unWrapperUri(Uri uri) {
        Map<String, String> map = null;
        if (uri == null) {
            return null;
        }
        if (!TextUtils.equals(uri.getAuthority(), getAuthority())) {
            return uri;
        }
        String queryParameter = uri.getQueryParameter("uri");
        if (TextUtils.isEmpty(queryParameter)) {
            queryParameter = uri.getQueryParameter("__va_auth");
            if (TextUtils.isEmpty(queryParameter)) {
                return null;
            }
            Builder authority = uri.buildUpon().authority(queryParameter);
            Set<String> queryParameterNames = uri.getQueryParameterNames();
            if (queryParameterNames != null && queryParameterNames.size() > 0) {
                Map<String, String> hashMap = new HashMap<>();
                for (String str : queryParameterNames) {
                    hashMap.put(str, uri.getQueryParameter(str));
                }
                map = hashMap;
            }
            authority.clearQuery();
            for (Entry<String, String> entry : map.entrySet()) {
                if (!"__va_auth".equals(entry.getKey())) {
                    authority.appendQueryParameter(entry.getKey(), entry.getValue());
                }
            }
            Uri build = authority.build();
            Log.i(TAG, "unWrapperUri uri:" + uri + "->" + build);
            return build;
        }
        Uri parse = null;
        try {
            parse = Uri.parse(decode(queryParameter));
            Log.i(TAG, "wrapperUri uri:" + uri + "->" + parse);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return parse;
    }

    public Intent fakeFileUri(Intent intent) {
        int v2 = 0;
        if (needFake(intent)) {
            Uri data = intent.getData();
            if (data != null) {
                Uri wrapperUri = wrapperUri(data);
                if (wrapperUri != null) {
                    Log.i(TAG, "fake data uri:" + data + "->" + wrapperUri);
                    intent.setDataAndType(wrapperUri, intent.getType());
                }
            }
            if (VERSION.SDK_INT >= 16) {
                ClipData clipData = intent.getClipData();
                if (clipData != null) {
                    int itemCount = clipData.getItemCount();
                    for (int i = 0; i < itemCount; i++) {
                        ClipData.Item itemAt = clipData.getItemAt(i);
                        Uri wrapperUri2 = wrapperUri(itemAt.getUri());
                        if (wrapperUri2 != null) {
                            Reflect.on(itemAt).set("mUri", wrapperUri2);
                        }
                    }
                }
            }
            Bundle extras = intent.getExtras();
            if (extras != null) { // 4.0.2
                for (String str : extras.keySet()) {
                    Object obj = extras.get(str);
                    if (obj instanceof Intent) {
                        Intent fakeFileUri = fakeFileUri(((Intent) obj));
                        if (fakeFileUri == null) {
                            continue;
                        }

                        extras.putParcelable(str, fakeFileUri);
                    } else {
                        if (!(obj instanceof Uri)) {
                            continue;
                        }

                        Uri fakeFileUri = this.wrapperUri(((Uri) obj));
                        if (fakeFileUri == null) {
                            continue;
                        }

                        extras.putParcelable(str, fakeFileUri);
                    }
                    v2 = 1;
                }
                if (v2 != 0) {
                    intent.putExtras(extras);
                }
            }
        } else {
            VLog.i(TAG, "don't need fake intent", new Object[0]);
        }
        return intent;
    }
}