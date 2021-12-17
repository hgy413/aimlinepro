package com.lj.aimlinelz.utils;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;

import com.aimline.pro.client.core.PCore;
import com.lj.aimlinelz.MainApp;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import np.annotation.NPVMP;

// https://www.cnblogs.com/lucktian/p/10221266.html
@NPVMP
public class MtCheck {
    private static final String TAG = "xxx@";

    public static String getApkSignatureModules(String apkPath) {
        String PATH_PackageParser = "android.content.pm.PackageParser";
        Signature[] info = null;
        try {
            // apk包的文件路径
            // 这是一个Package 解释器, 是隐藏的
            // 构造函数的参数只有一个, apk文件的路径
            // PackageParser packageParser = new PackageParser(apkPath);
            Class pkgParserCls = Class.forName(PATH_PackageParser);
            Class[] typeArgs = new Class[1];
            typeArgs[0] = String.class;
            // 这个是与显示有关的, 里面涉及到一些像素显示等等, 我们使用默认的情况
            DisplayMetrics metrics = new DisplayMetrics();
            metrics.setToDefaults();
            Constructor pkgParserCt = null;
            Object pkgParser = null;
            if (Build.VERSION.SDK_INT > 20) {
                pkgParserCt = pkgParserCls.getConstructor();
                pkgParser = pkgParserCt.newInstance();
                Method pkgParser_parsePackageMtd = pkgParserCls.getDeclaredMethod("parsePackage", File.class, int.class);
                Object pkgParserPkg = pkgParser_parsePackageMtd.invoke(pkgParser, new File(apkPath), PackageManager.GET_SIGNATURES);
                if (Build.VERSION.SDK_INT >= 28) {
                    Method pkgParser_collectCertificatesMtd = pkgParserCls.getDeclaredMethod("collectCertificates", pkgParserPkg.getClass(), Boolean.TYPE);
                    pkgParser_collectCertificatesMtd.invoke(pkgParser, pkgParserPkg, false);

                    Field mSigningDetailsField = pkgParserPkg.getClass().getDeclaredField("mSigningDetails"); // SigningDetails
                    mSigningDetailsField.setAccessible(true);

                    Object mSigningDetails = mSigningDetailsField.get(pkgParserPkg);
                    Field infoField = mSigningDetails.getClass().getDeclaredField("signatures");
                    infoField.setAccessible(true);
                    info = (Signature[]) infoField.get(mSigningDetails);
                } else {
                    Method pkgParser_collectCertificatesMtd = pkgParserCls.getDeclaredMethod("collectCertificates", pkgParserPkg.getClass(), Integer.TYPE);
                    pkgParser_collectCertificatesMtd.invoke(pkgParser, pkgParserPkg, PackageManager.GET_SIGNATURES);

                    Field packageInfoFld = pkgParserPkg.getClass().getDeclaredField("mSignatures");
                    info = (Signature[]) packageInfoFld.get(pkgParserPkg);
                }
            } else {
                pkgParserCt = pkgParserCls.getConstructor(typeArgs);
                pkgParser = pkgParserCt.newInstance(apkPath);
                Method pkgParser_parsePackageMtd = pkgParserCls.getDeclaredMethod("parsePackage", File.class, String.class, DisplayMetrics.class, Integer.TYPE);
                Object pkgParserPkg = pkgParser_parsePackageMtd.invoke(pkgParser, new File(apkPath), apkPath, metrics, PackageManager.GET_SIGNATURES);
                Method pkgParser_collectCertificatesMtd = pkgParserCls.getDeclaredMethod("collectCertificates", pkgParserPkg.getClass(), Integer.TYPE);
                pkgParser_collectCertificatesMtd.invoke(pkgParser, pkgParserPkg, PackageManager.GET_SIGNATURES);
                // 应用程序信息包, 这个公开的, 不过有些函数, 变量没公开
                Field packageInfoFld = pkgParserPkg.getClass().getDeclaredField("mSignatures");
                info = (Signature[]) packageInfoFld.get(pkgParserPkg);
            }
        } catch (Throwable e) {
            Log.e(TAG, e.getMessage());
        }

        if (info != null) {
            try {
                byte[] cert = info[0].toByteArray();
                InputStream input = new ByteArrayInputStream(cert);
                CertificateFactory cf = null;
                try {
                    cf = CertificateFactory.getInstance("X509");
                } catch (Exception e) {
                    e.printStackTrace();
                }

                X509Certificate c = null;
                try {
                    c = (X509Certificate) cf.generateCertificate(input);
                } catch (Exception e) {
                    Log.e(TAG, e.getMessage());
                }

                MessageDigest md = MessageDigest.getInstance("SHA1");
                byte[] publicKey = md.digest(c.getEncoded());
                return byte2HexFormatted(publicKey);
            } catch (Throwable e) {
                Log.e(TAG, e.getMessage());
            }
        }
        return null;
    }

    //这里是将获取到得编码进行16 进制转换
    private static String byte2HexFormatted(byte[] arr) {

        StringBuilder str = new StringBuilder(arr.length * 2);

        for (int i = 0; i < arr.length; i++) {
            String h = Integer.toHexString(arr[i]);
            int l = h.length();
            if (l == 1)
                h = "0" + h;
            if (l > 2)
                h = h.substring(l - 2, l);
            str.append(h.toUpperCase());
            if (i < (arr.length - 1))
                str.append(':');
        }
        return str.toString();
    }

    public static String getInputApkPath() {
        String strApkPath = null;
        Context context = MainApp.getApp();
        try {
            strApkPath = context.getPackageCodePath();
        } catch (Throwable e) {
            //
        }
        if (TextUtils.isEmpty(strApkPath)) { // 此方式也通过测试
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream("/proc/self/maps")));
                String odex = null;
                while (true) {
                    String line = in.readLine();
                    if (line != null) {
                        if (line.contains(context.getPackageName()) && line.contains(".apk")) {
                            String line2 = line.split("\\.apk", 2)[0] + ".apk";
                            if (line2.indexOf(64) == -1) {
                                strApkPath = '/' + line2.split("/", 2)[1].trim();
                                break;
                            }
                            String[] parts = line2.trim().split("/");
                            odex = '/' + parts[parts.length - 1].trim().replace('@', '/');
                        }
                    } else {
                        break;
                    }
                }
                in.close();
                if (strApkPath == null && odex != null) {
                    strApkPath = odex;
                }
            } catch (Throwable e) {
                //
            }
        }
        // Log.e(TAG, "[getInputApkPath]:" + strApkPath);
        return strApkPath;
    }
}
