package com.lj.aimlinelz.ext;

import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.lj.aimlinelz.BuildConfig;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.ext.zipio.ZioEntry;
import com.lj.aimlinelz.ext.zipio.ZipInput;
import com.lj.aimlinelz.ext.zipio.ZipOutput;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.util.Base64;
import android.util.Log;

import androidx.core.content.FileProvider;

import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MD5Utils;
import com.lj.aimlinelz.utils.MLog;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.DigestOutputStream;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.JarFile;
import java.util.regex.Pattern;

import sys.util.jar.Attributes;
import sys.util.jar.Manifest;

import static android.content.pm.PackageManager.MATCH_DEFAULT_ONLY;

public class RpSigner {
    private static final String TAG = "RpSigner";
    private static final String ANDROID_MANIFEST_NAME = "AndroidManifest.xml";
    private static final String CLASS_DEX_NAME = "classes.dex";
    private static final String RESOURCES_ARSC_NAME = "resources.arsc";
    private static final String CERT_SF_NAME = "META-INF/CERT.SF";
    private static final String CERT_RSA_NAME = "META-INF/CERT.RSA";
    private static Pattern stripPattern = Pattern.compile("^META-INF/(.*)[.](SF|RSA|DSA)$");
    private boolean canceled = false;
    String mInputApkPath;
    String mOutputApkPath;
    String mNewPackageName;
    String mNewLabel;
    IRpListener mListener;
    X509Certificate mPublicKey = null;
    PrivateKey mPrivateKey = null;
    String mTest1 = ""; // 本phone校验key
    String mTest2 = ""; // 购买token md5

    public RpSigner(List<String> strParams, IRpListener listener) {
        mTest1 = strParams.get(0);
        mTest2 = strParams.get(1);
        mInputApkPath = RpHelper.getInputApkPath();
        mOutputApkPath = RpHelper.getOutputApkPath();
        // 包名不能写错，全小写，前面最好带个com.
        mNewPackageName = ALDataBase.getInstance().mRpPkgName;
        mNewLabel = RpHelper.getNewLabel();
        mListener = listener;
    }

    public void run() {
        try {
            if (checkParams()) {
                repackZip(mInputApkPath, mOutputApkPath);
            }
        } catch (Throwable e) {
            mListener.onFailed(e.toString(), e);
        }
    }

    public boolean checkParams() {
        try {
            if (mInputApkPath == null) {
                mListener.onFailed("Parameter inputApkPath is null", null);
                return false;
            }
            if (mOutputApkPath == null) {
                mListener.onFailed("Parameter outputApkPath is null", null);
                return false;
            }
            File inFile = new File(mInputApkPath).getCanonicalFile();
            File outFile = new File(mOutputApkPath).getCanonicalFile();
            if (inFile.equals(outFile)) {
                mListener.onSucessed(mOutputApkPath, mNewPackageName);
                return false;
            }

            if (!inFile.exists()) {
                mListener.onFailed("inputApk is not exist", null);
                return false;
            }
        } catch (IOException e) {
            Log.e(TAG, e.toString());
            mListener.onFailed(e.toString(), e);
            return false;
        }
        return true;
    }

    public void repackZip(String inputZipFilename, String outputZipFilename) throws Throwable {
        ZipInput input = ZipInput.read(inputZipFilename);
        repackZip(input.getEntries(), new FileOutputStream(outputZipFilename), outputZipFilename);
    }

    public void repackZip(Map<String, ZioEntry> zioEntries, OutputStream outputStream, String outputZipFilename)
            throws Throwable {
        ZipOutput zipOutput = null;
        try {
            zipOutput = new ZipOutput(outputStream);
            // Assume the certificate is valid for at least an hour.
            long timestamp = getPublicKey().getNotBefore().getTime() + 3600L * 1000;
            mListener.onProgress(20);

            // AndroidManifest.xml
            ZioEntry androidManifestEntry = fixManifest(zioEntries);
            zipOutput.write(androidManifestEntry);
            mListener.onProgress(30);

            // class.dex
//            ZioEntry dexEntry = fixDex(zioEntries);
//            zipOutput.write(dexEntry);
//            mListener.onProgress(40);

            // resources.arsc
            ZioEntry resEntry = fixResources(zioEntries);
            zipOutput.write(resEntry);
            mListener.onProgress(40);

            // MANIFEST.MF
            Manifest manifest =  addDigestsToManifest(zioEntries, androidManifestEntry, resEntry);
            if (canceled) return;
            ZioEntry ze = new ZioEntry(JarFile.MANIFEST_NAME);
            ze.setTime(timestamp);
            manifest.write(ze.getOutputStream());
            zipOutput.write(ze);
            mListener.onProgress(50);

            // CERT.SF
            ze = new ZioEntry(CERT_SF_NAME);
            ze.setTime(timestamp);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            generateSignatureFile(manifest, out);
            if (canceled) return;
            byte[] sfBytes = out.toByteArray();
            ze.getOutputStream().write(sfBytes);
            zipOutput.write(ze);
            mListener.onProgress(60);

            // CERT.RSA
            ze = new ZioEntry(CERT_RSA_NAME);
            ze.setTime(timestamp);
            writeSignatureBlock(sfBytes, ze.getOutputStream());
            zipOutput.write(ze);
            if (canceled) return;
            mListener.onProgress(70);

            // copy
            copyFiles(manifest, zioEntries, zipOutput, timestamp);
            mListener.onProgress(80);
            zipOutput.close();
            zipOutput = null;

            instApk();
            if (CustomUtils.RpPkgState.RpPkg_Ok == CustomUtils.RpPkgStateCheck(MainApp.getApp(), mNewPackageName)) {
                mListener.onProgress(100);
                mListener.onSucessed(mOutputApkPath, mNewPackageName);
            } else {
                mListener.onFailed("install failed", null);
            }
            if (canceled) return;
        } catch (IOException e) {
            e.printStackTrace();
            mListener.onFailed("failed", e);
        } finally {
            if (zipOutput != null) {
                zipOutput.close();
            }
            if (canceled) {
                try {
                    if (outputZipFilename != null) new File(outputZipFilename).delete();
                } catch (Throwable t) {
                    Log.e(TAG, t.getClass().getName() + ":" + t.getMessage());
                }
                mListener.onFailed("canceled", null);
            }
        }
    }

    private ZioEntry fixManifest(Map<String, ZioEntry> entries) throws Throwable {
        ZioEntry androidManifestEntry = entries.get(ANDROID_MANIFEST_NAME);

        try {
            ZioEntry copyEntry = androidManifestEntry.getClonedEntry();
            byte[] data = copyEntry.getData();

            byte[][] replaces = new byte[6][];// 每个对应一个替换的字符串
            // label，android:label="AimLinely"一定不要使用@string这种引用，不然可能找不到
            replaces[0] = Contants.MAIN_LABEL.getBytes(StandardCharsets.UTF_16LE);
            replaces[1] = mNewLabel.getBytes(StandardCharsets.UTF_16LE);

            replaces[2] = Contants.MAIN_PKGNAME.getBytes(StandardCharsets.UTF_16LE);
            replaces[3] = mNewPackageName.getBytes(StandardCharsets.UTF_16LE);

            // 一共三处 compileSdkVersion platformBuildVersionCode targetSdkVersion
            replaces[4] = new byte[]{(byte) 0XFF, (byte) 0XFF, (byte) 0XFF, (byte) 0XFF, 0X08, 0X00, 0X00, 0X10, 0X1E, 0X00, 0X00, 0X00};
            replaces[5] = new byte[]{(byte) 0XFF, (byte) 0XFF, (byte) 0XFF, (byte) 0XFF, 0X08, 0X00, 0X00, 0X10, 0X1D, 0X00, 0X00, 0X00};

            for (int index = 0; index < replaces.length; index += 2) {
                byte[] src = replaces[index];
                List<Integer> list = RpHelper.matchIndexListOf(data, data.length, src);
                for (int offset : list) {
                    if (offset >= 0) {
                        Log.e(TAG, String.format("[fixManifest]-[%d]-offset:0x%08x", index, offset));
                        System.arraycopy(replaces[index + 1], 0, data, offset, replaces[index + 1].length);
                    }
                }
            }

            // 更新随机包的mate-date
            String md5AndroidIdKey = MD5Utils.getMD5String(mTest1);
            String md5VipToken = mTest2;
            String eTimout = CustomUtils.encryptAndDencrypt("1970-01-01-00:00:00", 'c');
            MLog.e(TAG, "[mTest] %s(%s)-%s(%s)-%s", mTest1, md5AndroidIdKey, mTest2, md5VipToken, eTimout);

            byte[][] replacesOnce = new byte[8][];// 每个对应一个替换的字符串
            replacesOnce[0] = Contants.MATE_TEST1.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[1] = md5AndroidIdKey.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[2] = Contants.MATE_TEST2.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[3] = md5VipToken.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[4] = Contants.MATE_TITLE.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[5] = String.format("%s-PRO", mNewLabel).getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[6] = Contants.MATE_TEST3.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[7] = eTimout.getBytes(StandardCharsets.UTF_16LE);

            for (int index = 0; index < replacesOnce.length; index += 2) {
                byte[] src = replacesOnce[index];
                int offset = RpHelper.matchIndexOf(data, 0, data.length, src);
                if (offset >= 0) {
                    Log.e(TAG, String.format("[fixManifest]-[%d]-offsetOnce:0x08x", index, offset));
                    System.arraycopy(replacesOnce[index + 1], 0, data, offset, replacesOnce[index + 1].length);
                }
            }

            copyEntry.getOutputStream().write(data);
            return copyEntry;
        } catch (IOException e) {
            Log.e(TAG, "fixManifest failed:", e);
            return androidManifestEntry;
        }
    }

    private ZioEntry fixDex(Map<String, ZioEntry> entries) throws Throwable {
        ZioEntry dexEntry = entries.get(CLASS_DEX_NAME);
        try {
            ZioEntry copyEntry = dexEntry.getClonedEntry();
            return copyEntry;
        } catch (Exception e) {
            Log.e(TAG, "fixDex failed:", e);
            return dexEntry;
        }
    }

    private ZioEntry fixResources(Map<String, ZioEntry> entries) throws Throwable {
        ZioEntry resEntry = entries.get(RESOURCES_ARSC_NAME);
        try {
            ZioEntry copyEntry = resEntry.getClonedEntry();
            byte[] data = copyEntry.getData();

            RandomAccessData raf = new RandomAccessData(data);
            byte[] buf = new byte[8];
            ByteBuffer byBuf = ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN);
            raf.seek(0);
            while (raf.read(buf) != -1) {
                Chunk chunk = new Chunk(byBuf);
                if (chunk.type == 512) {
                    raf.skip(4);
                    Log.e(TAG, String.format("[fixResources]-offset:0x08x",raf.bb.arrayOffset()));
                    raf.write(Arrays.copyOf(this.mNewPackageName.getBytes(StandardCharsets.UTF_16LE), mNewPackageName.length()*2));
                    break;
                } else if (chunk.type == 2) {
                    raf.skip(chunk.headerSize - 8);
                } else {
                    raf.skip(chunk.size - 8);
                }
            }

            copyEntry.getOutputStream().write(data);
            return copyEntry;
        } catch (Exception e) {
            Log.e(TAG, "fixResources failed:", e);
            return resEntry;
        }
    }

    /**
     * Add the SHA1 of every file to the manifest, creating it if necessary.
     */
    private Manifest addDigestsToManifest(Map<String, ZioEntry> entries, ZioEntry androidManifestEntry, ZioEntry resEntry)
            throws IOException, GeneralSecurityException {
        Manifest input = null;
        ZioEntry manifestEntry = entries.get(JarFile.MANIFEST_NAME);
        if (manifestEntry != null) {
            input = new Manifest();
            input.read(manifestEntry.getInputStream());
        }
        Manifest output = new Manifest();
        Attributes main = output.getMainAttributes();
        if (input != null) {
            main.putAll(input.getMainAttributes());
        } else {
            main.putValue("Manifest-Version", "1.0");
            main.putValue("Created-By", "1.0 (Android SignApk)");
        }

        // BASE64Encoder base64 = new BASE64Encoder();
        MessageDigest md = MessageDigest.getInstance("SHA1");
        byte[] buffer = new byte[512];
        int num;

        // We sort the input entries by name, and add them to the
        // output manifest in sorted order.  We expect that the output
        // map will be deterministic.

        TreeMap<String, ZioEntry> byName = new TreeMap<String, ZioEntry>();
        byName.putAll(entries);

        Log.e(TAG, "Manifest entries:");
        for (ZioEntry entry : byName.values()) {
            if (canceled) break;
            String name = entry.getName();
            Log.e(TAG, name);
            if (!entry.isDirectory() && !name.equals(JarFile.MANIFEST_NAME) &&
                    !name.equals(CERT_SF_NAME) && !name.equals(CERT_RSA_NAME) &&
                    (stripPattern == null ||
                            !stripPattern.matcher(name).matches())) {
                InputStream data = entry.getInputStream();
                if (name.equals(ANDROID_MANIFEST_NAME)) {
                    data = androidManifestEntry.getInputStream();
                } else if (name.equals(RESOURCES_ARSC_NAME)) {
                    data = resEntry.getInputStream();
                }
                while ((num = data.read(buffer)) > 0) {
                    md.update(buffer, 0, num);
                }

                Attributes attr = null;
                if (input != null) {
                    Attributes inAttr = input.getAttributes(name);
                    if (inAttr != null) attr = new Attributes(inAttr);
                }
                if (attr == null) attr = new Attributes();
                attr.clear();
                attr.putValue("SHA1-Digest", Base64.encodeToString(md.digest(), Base64.NO_WRAP));
                output.getEntries().put(name, attr);
            }
        }

        return output;
    }

    /**
     * Write the signature file to the given output stream.
     */
    private void generateSignatureFile(Manifest manifest, OutputStream out)
            throws IOException, GeneralSecurityException {
        out.write(("Signature-Version: 1.0\r\n").getBytes());
        out.write(("Created-By: 1.0 (Android SignApk)\r\n").getBytes());


        // BASE64Encoder base64 = new BASE64Encoder();
        MessageDigest md = MessageDigest.getInstance("SHA1");
        PrintStream print = new PrintStream(
                new DigestOutputStream(new ByteArrayOutputStream(), md),
                true, "UTF-8");

        // Digest of the entire manifest
        manifest.write(print);
        print.flush();

        out.write(("SHA1-Digest-Manifest: "
                + Base64.encodeToString(md.digest(), Base64.NO_WRAP)
                + "\r\n\r\n").getBytes());

        Map<String, Attributes> entries = manifest.getEntries();
        for (Map.Entry<String, Attributes> entry : entries.entrySet()) {
            if (canceled) break;
            // Digest of the manifest stanza for this entry.
            String nameEntry = "Name: " + entry.getKey() + "\r\n";
            print.print(nameEntry);
            for (Map.Entry<Object, Object> att : entry.getValue().entrySet()) {
                print.print(att.getKey() + ": " + att.getValue() + "\r\n");
            }
            print.print("\r\n");
            print.flush();

            out.write(nameEntry.getBytes());
            out.write(("SHA1-Digest: " + Base64.encodeToString(md.digest(), Base64.NO_WRAP) + "\r\n\r\n").getBytes());
        }
    }

    /**
     * Write a .RSA file with a digital signature.
     */
    @SuppressWarnings("unchecked")
    private void writeSignatureBlock(byte[] signatureFileBytes, OutputStream out)
            throws IOException, GeneralSecurityException {

        ZipSignature signature = new ZipSignature();
        signature.initSign(getPrivateKey());
        signature.update(signatureFileBytes);
        byte[] signatureBytes = signature.sign();

        out.write(getSigBlockTemplate());
        out.write(signatureBytes);
    }

    private void copyFiles(Manifest manifest, Map<String, ZioEntry> input, ZipOutput output, long timestamp)
            throws IOException {
        Map<String, Attributes> entries = manifest.getEntries();
        List<String> names = new ArrayList<String>(entries.keySet());
        Collections.sort(names);
        int i = 1;
        for (String name : names) {
            if (name.equals(ANDROID_MANIFEST_NAME)||name.equals(RESOURCES_ARSC_NAME)) {
                continue;
            }
            if (canceled) break;
            i += 1;
            ZioEntry inEntry = input.get(name);
            inEntry.setTime(timestamp);
            output.write(inEntry);
        }
    }

    // mt v1签一次，删除最后的0x100，其他的全选，Copy as Base64
    private byte[] getSigBlockTemplate() {
        String certEntityString = "MIIE9gYJKoZIhvcNAQcCoIIE5zCCBOMCAQExCzAJBgUrDgMCGgUAMAsGCSqGSIb3\n" +
                "DQEHAaCCA0EwggM9MIICJaADAgECAgQdJ8/aMA0GCSqGSIb3DQEBCwUAME4xCzAJ\n" +
                "BgNVBAYTAmNuMQswCQYDVQQIEwJjbjELMAkGA1UEBxMCY24xCzAJBgNVBAoTAmNu\n" +
                "MQswCQYDVQQLEwJjbjELMAkGA1UEAxMCY24wIBcNMjEwNDEyMTExOTQyWhgPMjEy\n" +
                "MTAzMTkxMTE5NDJaME4xCzAJBgNVBAYTAmNuMQswCQYDVQQIEwJjbjELMAkGA1UE\n" +
                "BxMCY24xCzAJBgNVBAoTAmNuMQswCQYDVQQLEwJjbjELMAkGA1UEAxMCY24wggEi\n" +
                "MA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCGUOz3QEsZX0y7ZF0kvuqZPTy2\n" +
                "yuyEP57QN4ytNy5fw3Kx6GzclLEZirnDLdp6qVml4TfEpatBLQQFYnnByyd9RIj+\n" +
                "hzXYI26wy3idPEERl9EG+2mzna0gugywKfTUqvt+DUTs/+QlXnJs0/va5r6rkgSu\n" +
                "0fCuLhz8rO7xgCcBNwywATUCTfvr4zJDIHfu0/OVsDZ8w5y80V+H5PhymgYbbTFc\n" +
                "cAeJGBE5AvjF4E+6lPr01HzsZqlWRv+IEBjAeY1dUD0zRwYrs/KSsOIgkODy4LCh\n" +
                "oWwXg8OOuiA1rDrsYtG+QMfvKruK3FcxHBlrB4WqOtOHtqUSTqjlFaiFrEbxAgMB\n" +
                "AAGjITAfMB0GA1UdDgQWBBSwS2wXMsuV22G2o5Kx62w8N4DpLTANBgkqhkiG9w0B\n" +
                "AQsFAAOCAQEAGSQ40np2pXl6wqz76nZiw9/B04B9nELjLzR69yVs4n4XSpBWe+XH\n" +
                "8q5k2kIRqTTtV8ZTpNcPzhOhdiOWJoAHfpMJEVVJCoRHdRb3j4ADsAlkxB4SFdJx\n" +
                "nFwiz8XRjM/4q4Dzt6VcFFNJYjlhkuZQmpZzCsGAfyYFIE8JM+j3nwt+b/7jzbJG\n" +
                "4NJfiJWOOtp74+9eOrGyYCEdZTj0+yofY5zVgY0Eh7lH4jpDso+GRuUz9Yxfgvzr\n" +
                "wpYF4czbTaQbZwZLUbWxxOqgMgjyQWR9zEkYc7bgcX8JFWMnL6tUdNDes5Pm13HE\n" +
                "bcH/rUkputBF4mGLSiExKxinBprx4mYR+TGCAX0wggF5AgEBMFYwTjELMAkGA1UE\n" +
                "BhMCY24xCzAJBgNVBAgTAmNuMQswCQYDVQQHEwJjbjELMAkGA1UEChMCY24xCzAJ\n" +
                "BgNVBAsTAmNuMQswCQYDVQQDEwJjbgIEHSfP2jAJBgUrDgMCGgUAMA0GCSqGSIb3\n" +
                "DQEBAQUABIIBAA==\n";
        return Base64.decode(certEntityString, 0);
    }


    private PrivateKey getPrivateKey() throws GeneralSecurityException {
        if (null == mPrivateKey) { // 从pem中直接提取的
            String privateKeyString = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQCGUOz3QEsZX0y7\n" +
                    "ZF0kvuqZPTy2yuyEP57QN4ytNy5fw3Kx6GzclLEZirnDLdp6qVml4TfEpatBLQQF\n" +
                    "YnnByyd9RIj+hzXYI26wy3idPEERl9EG+2mzna0gugywKfTUqvt+DUTs/+QlXnJs\n" +
                    "0/va5r6rkgSu0fCuLhz8rO7xgCcBNwywATUCTfvr4zJDIHfu0/OVsDZ8w5y80V+H\n" +
                    "5PhymgYbbTFccAeJGBE5AvjF4E+6lPr01HzsZqlWRv+IEBjAeY1dUD0zRwYrs/KS\n" +
                    "sOIgkODy4LChoWwXg8OOuiA1rDrsYtG+QMfvKruK3FcxHBlrB4WqOtOHtqUSTqjl\n" +
                    "FaiFrEbxAgMBAAECggEAeIkVLwnem0VfuedmgzxlkeFXo/7VZBUn81l2gFe94Sin\n" +
                    "vCqFzyoNCIvrCtISd/OURP2pK2s1FYdNTXvDInuq04r2mdxDINUjV7sxYYGaLyyb\n" +
                    "4/UpNYxxuqXcDxeH5HYQvV0xFrLJThPFAg72vMpIH/YpB63VnKo7TzHuOIG1/yrU\n" +
                    "/EVsw+7ETb5UUcorVE6DXkerG9qwdIa0yJ9hUuyPlISkLbHDEyxLQhA3uwlf95js\n" +
                    "hpXU30vkVmYJGFY1rNzs6wunXSPRtgicXnA8SHrM/URIfOXJPmI8m14XBUrRk9u7\n" +
                    "Q6Ktq5KSMJdnAF55wx/WMsYh055V9H7N3PERg2XUAQKBgQDUJvvDeI3U7qs2Xs2U\n" +
                    "9wJ4whU2DL3mBAqcHDxmMwFMJNJ3JLRm25inoJLuGrTqBe2vdxa60zGXBt1f922y\n" +
                    "fdqM4zbrGebmfuIkFXhWLmWWm6+w9ezOvftRyYgGJP9pi8c3S9WjGJuOQaeeCOgI\n" +
                    "HRA/db/1JuyaxBboB5q9Nr8kwQKBgQCiE53HDjq+MZoEWC8Vn6UMTCAEP5Om9Z1Q\n" +
                    "mfwBbh2AW7fvle6CHxqH1SlFTuPgcydB4eNwLtZZEnNGjsdc+tP+WTuhwp6T+2LF\n" +
                    "EcvH12mGPkVDEGNyoGBxQiXdTZNUHVAA8u4js3HB62sb0XEUdkmWludPqiMfKi/A\n" +
                    "XIDVJo++MQKBgAKjZXgd1K20Nh7b+PSESdyUlUzxxZ7JqBQe6cVflwGKZ6+hnji1\n" +
                    "PGXBQnKBlIRghH8tHPQ/0hsNs80Qt6WDmSctYC52SP/OziMivTddJlhEIWAy/rnn\n" +
                    "dOukdPOWnDKE0XpnkAWSNcUEHgCCHdiT+/K+FSAIVuLp01sZVRxLRP9BAoGANFKK\n" +
                    "2+j/E8llhEOHp75rBOZKa7SukPa3u36KeVe4FGkHn0PSxJUP9ovdD+/g5uOl58Hp\n" +
                    "r5yfPBAVwNB1EdIzv+fEtXrjwLgl8aLGG5SyD1FpALZ4tFeL6uRE3wWdK0lvO28x\n" +
                    "a7sRXV4HrOpXTBjHtuKud+xf/D6dPcdfG/Cf9PECgYA/udhvKvjcU6Hy0yicVHMr\n" +
                    "6J05zRUBlagKrFwyMRnauoylhedpUlBTgYPLuDdmrKe8bISPk8qcVeD8S6SMjJ8U\n" +
                    "+DVhCKNKxzad4zMBtYePs0SkKFDDFfUpKCm12y3LTCcQ4Vs2sVbU5JjSSg7cDb0K\n" +
                    "ojTTh+eoF8cRn6fJbpPSRg==";


            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(Base64.decode(privateKeyString, Base64.NO_WRAP));
            try {
                mPrivateKey = KeyFactory.getInstance("RSA").generatePrivate(spec);
            } catch (InvalidKeySpecException e) {
                mPrivateKey = KeyFactory.getInstance("DSA").generatePrivate(spec);
            }
        }
        return mPrivateKey;
    }

    private X509Certificate getPublicKey() throws GeneralSecurityException {
        if (null == mPublicKey) {
            // KeyStore Explorer 右键选中签名文件，Expert --> Export Certification Chain, 和  从pem中直接提取的 一样
            String certEntityString = "MIIDPTCCAiWgAwIBAgIEHSfP2jANBgkqhkiG9w0BAQsFADBOMQswCQYDVQQGEwJj\n" +
                    "bjELMAkGA1UECBMCY24xCzAJBgNVBAcTAmNuMQswCQYDVQQKEwJjbjELMAkGA1UE\n" +
                    "CxMCY24xCzAJBgNVBAMTAmNuMCAXDTIxMDQxMjExMTk0MloYDzIxMjEwMzE5MTEx\n" +
                    "OTQyWjBOMQswCQYDVQQGEwJjbjELMAkGA1UECBMCY24xCzAJBgNVBAcTAmNuMQsw\n" +
                    "CQYDVQQKEwJjbjELMAkGA1UECxMCY24xCzAJBgNVBAMTAmNuMIIBIjANBgkqhkiG\n" +
                    "9w0BAQEFAAOCAQ8AMIIBCgKCAQEAhlDs90BLGV9Mu2RdJL7qmT08tsrshD+e0DeM\n" +
                    "rTcuX8Nysehs3JSxGYq5wy3aeqlZpeE3xKWrQS0EBWJ5wcsnfUSI/oc12CNusMt4\n" +
                    "nTxBEZfRBvtps52tILoMsCn01Kr7fg1E7P/kJV5ybNP72ua+q5IErtHwri4c/Kzu\n" +
                    "8YAnATcMsAE1Ak376+MyQyB37tPzlbA2fMOcvNFfh+T4cpoGG20xXHAHiRgROQL4\n" +
                    "xeBPupT69NR87GapVkb/iBAYwHmNXVA9M0cGK7PykrDiIJDg8uCwoaFsF4PDjrog\n" +
                    "Naw67GLRvkDH7yq7itxXMRwZaweFqjrTh7alEk6o5RWohaxG8QIDAQABoyEwHzAd\n" +
                    "BgNVHQ4EFgQUsEtsFzLLldthtqOSsetsPDeA6S0wDQYJKoZIhvcNAQELBQADggEB\n" +
                    "ABkkONJ6dqV5esKs++p2YsPfwdOAfZxC4y80evclbOJ+F0qQVnvlx/KuZNpCEak0\n" +
                    "7VfGU6TXD84ToXYjliaAB36TCRFVSQqER3UW94+AA7AJZMQeEhXScZxcIs/F0YzP\n" +
                    "+KuA87elXBRTSWI5YZLmUJqWcwrBgH8mBSBPCTPo958Lfm/+482yRuDSX4iVjjra\n" +
                    "e+PvXjqxsmAhHWU49PsqH2Oc1YGNBIe5R+I6Q7KPhkblM/WMX4L868KWBeHM202k\n" +
                    "G2cGS1G1scTqoDII8kFkfcxJGHO24HF/CRVjJy+rVHTQ3rOT5tdxxG3B/61JKbrQ\n" +
                    "ReJhi0ohMSsYpwaa8eJmEfk=";
            InputStream in = new ByteArrayInputStream(Base64.decode(certEntityString, Base64.NO_WRAP));
            CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
            mPublicKey = (X509Certificate) certFactory.generateCertificate(in);
        }
        return mPublicKey;
    }

    private static class Chunk {
        short headerSize;
        int size;
        short type;

        Chunk(ByteBuffer bb) throws IOException {
            bb.position(0);
            this.type = bb.getShort();
            this.headerSize = bb.getShort();
            this.size = bb.getInt();
        }
    }

    private class RandomAccessData {
        private ByteBuffer bb;
        private RandomAccessData(byte[] data) {
            try {
                this.bb = ByteBuffer.wrap(data);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }

        public void seek(long offset) throws IOException {
            this.bb.position((int) offset);
        }

        public void skip(int count) throws IOException {
            this.bb.position(this.bb.position() + count);
        }

        public int read(byte[] buffer, int byteOffset, int byteCount) throws IOException {
            int ret = Math.min(byteCount, this.bb.remaining());
            if (ret == 0) {
                return -1;
            }
            this.bb.get(buffer, byteOffset, ret);
            return ret;
        }

        public void write(byte[] buffer) throws IOException {
            this.bb.put(buffer);
        }

        public void write(byte[] buffer, int byteOffset, int byteCount) throws IOException {
            this.bb.put(buffer, byteOffset, byteCount);
        }

        public int read(byte[] buffer) throws IOException {
            return read(buffer, 0, buffer.length);
        }

        public void close() {
        }
    }

    private void instApk() {
        // 特别注意，在上传之前，我们已经在本地更新了mRPData(trySaveRPDataBeforeRepack)，所以如果时间过期，这里就不再返回RpPkg_NeedUpdateTime，而直接变成了RpPkg_Ok，从而避免覆盖安装
        if (CustomUtils.RpPkgState.RpPkg_Ok != CustomUtils.RpPkgStateCheck(MainApp.getApp(), mNewPackageName)) {
            Intent intent = getInstallIntent();
            try {
                waitForResult(intent, 1);
            } catch (Exception e) {
                MLog.e(TAG, e.toString());
            }
        }
    }

    public int waitResult = 0;
    private void waitForResult(Intent intent, int requestCode) {
        waitResult |= requestCode;
        Runnable timoutRunnable = () -> waitResult &= requestCode ^ -1;
        MainApp.getApp().postDelayed(timoutRunnable, 300000); // 5分钟
        if (MainApp.getApp().mMainActivity != null) {
            MainApp.getApp().mMainActivity.startActivityForResult(intent, requestCode);
        }
        while ((waitResult & requestCode) == requestCode) {
            try {
                Thread.sleep(800);
                if (requestCode == 1 && CustomUtils.isAppInstalled(MainApp.getApp(), mNewPackageName)) {
                    waitResult &= requestCode ^ -1;
                }
            } catch (InterruptedException e) {
            }
        }
        MLog.e(TAG, "waitForResult end");
        MainApp.getApp().removeCallbacks(timoutRunnable);
    }

    public int iTryFirst = 0;
    public void onActivityResult(Context context, int requestCode, int resultCode, Intent intent) {
        if (CustomUtils.RpPkgState.RpPkg_Ok == CustomUtils.RpPkgStateCheck(MainApp.getApp(), mNewPackageName)) {
            MLog.e(TAG, "install successed");
            waitResult &= requestCode ^ -1;
        } else {
            // 弹框继续
            if (iTryFirst != 0) {
                MLog.e(TAG, "install failed");
                waitResult &= requestCode ^ -1;
                return;
            }
            iTryFirst ++;
            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(context);
            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
            builder.setCancelable(false);
            builder.setTitle(context.getString(R.string.enable_feature_title));
            builder.setMessage("try again?");
            builder.addButton(context.getString(R.string.enable_feature_title),
                    context.getResources().getColor(R.color.p_button_text_color),
                    context.getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        try {
                            Intent installIntent = getInstallIntent();
                            if (MainApp.getApp().mMainActivity != null) {
                                MainApp.getApp().mMainActivity.startActivityForResult(installIntent, 1);
                            }
                        } catch (Exception e) {
                            waitResult &= requestCode ^ -1;
                        }
                    });
            builder.addButton("Cancel",
                    context.getResources().getColor(R.color.s_button_text_color),
                    context.getResources().getColor(R.color.s_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        waitResult &= requestCode ^ -1;
                    });
            builder.show();
        }
    }

    private Intent getInstallIntent() {
        Uri uri;
        if (Build.VERSION.SDK_INT >= 24) {
            uri = FileProvider.getUriForFile(MainApp.getApp(), BuildConfig.APPLICATION_ID + ".fileprovider", new File(mOutputApkPath));
        } else {
            uri = Uri.fromFile(new File(mOutputApkPath));
        }
        Intent intent = new Intent(Intent.ACTION_INSTALL_PACKAGE);
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true);
        intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
        intent = grant(intent);
        return intent;
    }

    private Intent grant(Intent intent) {
        try {
            List<ResolveInfo> list = MainApp.getApp().getPackageManager().queryIntentActivities(intent, MATCH_DEFAULT_ONLY);
            for (ResolveInfo item : list) {
                MainApp.getApp().grantUriPermission(item.activityInfo.packageName, intent.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
        }
        try {
            MainApp.getApp().grantUriPermission("com.android.packageinstaller", intent.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
        }
        return intent;
    }
}
