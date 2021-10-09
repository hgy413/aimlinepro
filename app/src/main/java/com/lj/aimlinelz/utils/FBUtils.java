package com.lj.aimlinelz.utils;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.Nullable;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.VirtualEngineCall;
import com.aimline.pro.helper.utils.Reflect;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstallResult;
import com.lj.aimlinelz.MainApp;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.util.concurrent.atomic.AtomicBoolean;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

public class FBUtils {
    private static final String TAG = "FBUtils";
    public static int FBLOGIN_WEB = 4;
    public static int FBLOGIN_APP = 1;
    public static void initFBook() {
        installFBook();
    }

    public static void installFBook() {
        try {
            if (PCore.get().isAppInstalled(Contants.FACEBOOK_PKGNAME)) {
                Log.e(TAG, "facebook already installed");
                return;
            }

            PackageInfo pkgInfo = MainApp.getApp().getPackageManager().getPackageInfo(Contants.FACEBOOK_PKGNAME, 0);
            if (pkgInfo == null) {
                return;
            }
            ThreadUtil.execute(() -> {
                InstallResult result = PCore.get().installPackageSync(getSourceDir(pkgInfo.packageName), InstallOptions.USE_SOURCE_LOCATIONAPK);
                if (result != null && (result.isSuccess)) {
                    Log.e(TAG,"install " + pkgInfo.packageName + " userId " + 0 + " success ");
                } else {
                    Log.e(TAG, "install " + pkgInfo.packageName + " userId " + 0 + " fail " + result == null ? "unknown" : result.error);
                }
            });
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    public static String getSourceDir(String pkgName) {
        try {
            return MainApp.getApp().getPackageManager().getPackageInfo(pkgName, 0).applicationInfo.sourceDir;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean loopCheckFaceBookLogin(Activity activity) {
        Class cls = null;
        try {
            cls = Class.forName("com.facebook.internal.WebDialog$DialogWebViewClient", false, activity.getClass().getClassLoader());
        } catch (Throwable e) {
            cls = null;
            hookFaceBookLogin();
            return true;
        }

        try {
            Object fm = Reflect.on(activity).call("getSupportFragmentManager").get();
            Object facebookDialogFragment = Reflect.on(fm).call("findFragmentByTag", "FacebookDialogFragment").get();
            Object webViewDialog = Reflect.on(facebookDialogFragment).get("dialog");
            Constructor construct = cls.getDeclaredConstructors()[0];
            construct.setAccessible(true);
            Object client = construct.newInstance(webViewDialog);
            WebView webView = Reflect.on(webViewDialog).get("webView");
            webView.setVisibility(View.VISIBLE);
            webView.setWebViewClient(new WebViewClient() {

                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return Reflect.on(client).call("shouldOverrideUrlLoading", view, url).get();
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    Reflect.on(client).call("onPageStarted", view, url, favicon);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    Reflect.on(client).call("onPageFinished", view, url);
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                    Reflect.on(client).call("onReceivedError", view, request, error);
                }

                @Override
                public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                    Reflect.on(client).call("onReceivedSslError", view, handler, error);
                }

                @Nullable
                @Override
                public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                    String url = request.getUrl().toString();
                    if (!url.contains("https://m.facebook.com/oauth/error/?error_code=PLATFORM__LOGIN_DISABLED_FROM_WEBVIEW")) {
                        return super.shouldInterceptRequest(view, request);
                    }
                    return new WebResourceResponse("", "", new InputStream() {
                        @Override
                        public int read() throws IOException {
                            return 0;
                        }
                    });
                }
            });
            Log.e(TAG, "loopCheckFaceBookLogin set true");
            return true;
        } catch (Throwable e) {
            Log.e(TAG, e.toString());
            MainApp.getApp().postDelayed(() -> loopCheckFaceBookLogin(activity), 200L);
            return false;
        }
    }

    public static AtomicBoolean mIsHooked = new AtomicBoolean(false);
    public static void hookFaceBookLogin() {
        if (mIsHooked.compareAndSet(false, true)) {
            try {
                Log.e(TAG, "detectFaceBookLogin");
                if (Build.VERSION.SDK_INT >= 21) {
                    XposedHelpers.findAndHookMethod(WebViewClient.class, "shouldInterceptRequest", WebView.class, WebResourceRequest.class, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            try {
                                final WebResourceRequest request = (WebResourceRequest) param.args[1];
                                String url = request.getUrl().toString();
                                if (!url.contains("https://m.facebook.com/oauth/error/?error_code=PLATFORM__LOGIN_DISABLED_FROM_WEBVIEW")) {
                                    return;
                                }
                                WebView webView = (WebView) param.args[0];
                                if (webView != null) {
                                    param.setResult(new WebResourceResponse("", "", new InputStream() {
                                        @Override
                                        public int read() throws IOException {
                                            return 0;
                                        }
                                    }));
                                    return;
                                }
                            } catch (Throwable e) {
                                e.printStackTrace();
                            }
                        }
                    });
                }
            } catch (Throwable e) {
                //
            }
        }
    }

    public static int queryFBLoginType() {
        try {
            Bundle bundle = new Bundle();
            bundle.putString("method", "queryFBLoginType");
            Bundle ret = VirtualEngineCall.invoke(bundle);
            return ret.getInt(Contants.facebooklogin_type, FBLOGIN_WEB);
        } catch (Throwable e) {
            Log.e(TAG, e.toString());
            return FBLOGIN_WEB;
        }
    }
}
