package com.hj.assistpro.ext;

import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.gy.assistpro.BuildConfig;
import com.gy.assistpro.R;
import com.hj.assistpro.APMainApp;
import com.hj.assistpro.data.APDataBase;
import com.hj.assistpro.ext.zipio.ZioEntry;
import com.hj.assistpro.ext.zipio.ZipInput;
import com.hj.assistpro.ext.zipio.ZipOutput;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.util.Base64;
import android.util.Log;

import androidx.core.content.FileProvider;

import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APCustomUtils;
import com.hj.assistpro.utils.APMD5Utils;
import com.hj.assistpro.utils.APMLog;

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
    String mTest2 = ""; // 购买token

    public RpSigner(List<String> strParams, IRpListener listener) {
        mTest1 = strParams.get(0);
        mTest2 = strParams.get(1);
        mInputApkPath = RpHelper.getInputApkPath();
        mOutputApkPath = RpHelper.getOutputApkPath();
        // 包名不能写错，全小写，前面最好带个com.
        mNewPackageName = APDataBase.getInstance().mRpPkgName;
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
            if (APCustomUtils.isAppInstalled(APMainApp.getApp(), mNewPackageName)) {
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

            byte[][] replaces = new byte[4][];// 每个对应一个替换的字符串
            // label，android:label="AimAssist"一定不要使用@string这种引用，不然可能找不到
            replaces[0] = APContant.MAIN_LABEL.getBytes(StandardCharsets.UTF_16LE);
            replaces[1] = mNewLabel.getBytes(StandardCharsets.UTF_16LE);

            replaces[2] = APContant.MAIN_PKGNAME.getBytes(StandardCharsets.UTF_16LE);
            replaces[3] = mNewPackageName.getBytes(StandardCharsets.UTF_16LE);

            for (int index = 0; index < replaces.length; index += 2) {
                byte[] src = replaces[index];
                List<Integer> list = RpHelper.matchIndexListOf(data, data.length, src);
                for (int offset : list) {
                    if (offset >= 0) {
                        Log.e(TAG, String.format("[fixManifest]-[%d]-offset:0x08x", index, offset));
                        System.arraycopy(replaces[index + 1], 0, data, offset, replaces[index + 1].length);
                    }
                }
            }

            // 更新随机包的mate-date
            String md5AndroidIdKey = APMD5Utils.getMD5String(mTest1);
            String md5VipToken = APMD5Utils.getMD5String(mTest2);
            String eTimout = APCustomUtils.encryptAndDencrypt(APDataBase.getInstance().mstrTimeOut, 'c');
            APMLog.e(TAG, "[mTest] %s(%s)-%s(%s)-%s", mTest1, md5AndroidIdKey, mTest2, md5VipToken, eTimout);

            byte[][] replacesOnce = new byte[8][];// 每个对应一个替换的字符串
            replacesOnce[0] = APContant.MATE_TEST1.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[1] = md5AndroidIdKey.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[2] = APContant.MATE_TEST2.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[3] = md5VipToken.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[4] = APContant.MATE_TITLE.getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[5] = String.format("%s-PRO", mNewLabel).getBytes(StandardCharsets.UTF_16LE);
            replacesOnce[6] = APContant.MATE_TEST3.getBytes(StandardCharsets.UTF_16LE);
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

    // mt v1签两次，比较，或者删除最后的0x100余下的
    private byte[] getSigBlockTemplate() {
        String certEntityString = "MIIFCAYJKoZIhvcNAQcCoIIE+TCCBPUCAQExCzAJBgUrDgMCGgUAMAsGCSqGSIb3\n" +
                "DQEHAaCCA00wggNJMIICMaADAgECAgREJstVMA0GCSqGSIb3DQEBCwUAMFQxDDAK\n" +
                "BgNVBAYTA3BybzEMMAoGA1UECBMDcHJvMQwwCgYDVQQHEwNwcm8xDDAKBgNVBAoT\n" +
                "A3BybzEMMAoGA1UECxMDcHJvMQwwCgYDVQQDEwNwcm8wIBcNMjAxMjExMDYxNjA0\n" +
                "WhgPMjEyMDExMTcwNjE2MDRaMFQxDDAKBgNVBAYTA3BybzEMMAoGA1UECBMDcHJv\n" +
                "MQwwCgYDVQQHEwNwcm8xDDAKBgNVBAoTA3BybzEMMAoGA1UECxMDcHJvMQwwCgYD\n" +
                "VQQDEwNwcm8wggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCCteIgCCJb\n" +
                "guh0MDqDGeZO0/pzk+INy+M/mdnFlXDF1XISMQZUMEqQ+6rVvckukhbkmUTFz5hR\n" +
                "4FRZLyRlLDFmhLh/DuRByyPH8YaoGJEHbT6SWU42OPzip93OSuPsv1QaTPv7l3bF\n" +
                "MJC4reIvOgNeqA1tRrfJilFSjURJvRkECzTr9CM7Cq1cPQXJipsYQj/m5KW34PGg\n" +
                "HIrMAwf7piS9t2gerKLEfBnvcTUuCdw/KO6UqbIMNyV9sPeKwlNl6/251NDgP2E/\n" +
                "nn1MRdKzFyZcyQsxu3tK+WYHEIlcuHDcNeqeyPmIHNmU9cuisOEesRlrZt5EpWbY\n" +
                "HJRAU3lEFQwpAgMBAAGjITAfMB0GA1UdDgQWBBTOUQ2hj03LXhvTn2hoISCaXy+y\n" +
                "jjANBgkqhkiG9w0BAQsFAAOCAQEAIB7A/5O/4hG7mLVRtqDWN04mZo/tRc3ecmtM\n" +
                "PJ2Cbq3UCySNhOKX+DIgqmikHyhqokRTcxp98EEvNkJqlCGM1Fpym50v1ryyUu4x\n" +
                "7XqBSyboG1dv3ht3vSmo5ePRz56b4moEsqnbU6uYTCqHB+oJeVyFe5l8SLvGm0H0\n" +
                "1YtgBQCUiJdaruuigLo/iMuoARy/DuXhReQnn9gKKv6eLv5WWm1kIkfrhmNwqfy6\n" +
                "hnZieC31f3XcuFFt7OBmkfJJqUPzpOoyNKOGwRsemKsqf+FPpaO6FIsTSGLd9VQ5\n" +
                "t2ADE7Suap2S8a6cwqzNOt1TD2aIb9nkyOr99LAsgLEJp1XyGTGCAYMwggF/AgEB\n" +
                "MFwwVDEMMAoGA1UEBhMDcHJvMQwwCgYDVQQIEwNwcm8xDDAKBgNVBAcTA3BybzEM\n" +
                "MAoGA1UEChMDcHJvMQwwCgYDVQQLEwNwcm8xDDAKBgNVBAMTA3BybwIERCbLVTAJ\n" +
                "BgUrDgMCGgUAMA0GCSqGSIb3DQEBAQUABIIBAA==\n";
        return Base64.decode(certEntityString, 0);
    }


    private PrivateKey getPrivateKey() throws GeneralSecurityException {
        if (null == mPrivateKey) { // 从pem中直接提取的，不知道可不可以
            String privateKeyString = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCn5V7YB7YE6nKO\n" +
                    "XYjM9ufIBAmGRbDDFVikibq50H6JGAszLWRrahsDNUOim2kkuDq2xd38021RG6Ou\n" +
                    "F8SUSggifynAic9MK/GpE3zseLSNVIKMdqd04R8i3FLlhdS5N6x/ZsWai4lz0aYq\n" +
                    "xCkbM2S38+YIut7a+64wU6ZQxBTGGYA2IBy08oih1sFA6VcHhKs6JfQA6tNZclxg\n" +
                    "fDsdJI8nDwtldl7EXsAYQoHHmMGl+OibINij7/xCzRwdc+YVN6EOiqGjLOMuJBjG\n" +
                    "P3/+fTrwSPotWYSZHuXlDTCVlyrHD7H3mRvq6oe9VTTckyor8ZF2QVgq0zaY63vr\n" +
                    "EBJdSfslAgMBAAECggEBAIThb6Aw8imP2Jy+gJAf9jACqfsgWxb7ZQ3MiAGadxtP\n" +
                    "8UVO7sRo1PpEBMTElYHfYXDYx6nbOBDSfEhEPWxT735GAKiHKY8S1I/Jgbyyh8u3\n" +
                    "kB9VpZFGv1ra360Sr9rrqlWm5Ew9lcsZqZb9a79AfL1uhqhwJgNQ4HsVKXOQzRQ/\n" +
                    "PJ4i7g4NkVB9ibjAsVgY2w21Xymwf7EJcYgYw4wUp3Ir1vKk77PT6SmaT1iwmFYH\n" +
                    "FDcyODMM6nFZ8d6oWdJL9DODe9FtEgAXUCQMopzU7hMQRgXA5xjWSp9HtAiLqj9i\n" +
                    "kQaiN0lsZUwTZ/xE+D1DToJ8CzP/qZgRFoEC2me4MIECgYEA8Tm5Pp6+n0cS4PVJ\n" +
                    "FyJ1oxG9bnPv7QaRUqvK+mcMOZXfjVaQSJ7X9jqU38MSft1UFZPL+RpO0Z3MDDlc\n" +
                    "P1QiGgq+gyJtWNW7cz3XnPs4IxxhSUWyffw0jKHvuHkuPCvfjEbHRttx24OVu33w\n" +
                    "8yyaQC8BW6aP7AVMp9FuefpzAqECgYEAsi3h7vxqpkQQAV8saaUxNaQGoubhz4Tg\n" +
                    "BzxDtLikCoiOjL0sFw+SAcrn+xGwEIR3s+Oe99LtHyS7tk22Eu/7f//JTKFyTrQu\n" +
                    "3EpgnlFqhP8QekiRBikAxz9IltVTQZ3Gc4SNR0Zdnh9b9sren3slStLeLQ1gfyp0\n" +
                    "xSy1zJdSLgUCgYAjPzP6GmfwDgqMJEsRvk9CDI2JXhdootUJJ2D5RaVbpLKNjGB4\n" +
                    "u/0CVXz7VR2Wu/BVVssvEtEBf/UYtCjud/SjqX482wLvQAurwxWGMo75UmREuJJk\n" +
                    "Jj3nbqIAanR/BkobzRvBFr+EO63dP4G9hn7jcfrY0XWmHwAcZVWnLRkxAQKBgQCH\n" +
                    "FvJtV0MkvAXGhHoPvwcIPEwrxhD+XSfdVHug0TzOH6q0WdjLwypX4ZbwbACpBUYc\n" +
                    "RT+JdYoCSr9nAJRC12A/M5dTWjRoJ4Q/0MRgRCoWm6vKiqopmXzVk81dTm/JF+4W\n" +
                    "NzFGELt53xzCiB0xnRQxHp8EWVgIEhBmTfeoHjJYYQKBgAvbF9tLknCizypi0zCA\n" +
                    "kgoBKooorZv/EzXHh8D3lhJHVZCqR1/e7D8EyNJTk1Jgz7/1DVHTFtmjpvDVRYqr\n" +
                    "nKUbI/P5QbTlMvSg1R/2+pLm7WLwp3bz408G2E/MbN6WLRFC3m91ajIjS2O2RksU\n" +
                    "FLiiH8T9a6plr425OK3qsZRg";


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
            // KeyStore Explorer 右键选中签名文件，Expert --> Export Certification Chain
            String certEntityString = "MIIDSTCCAjGgAwIBAgIEbg4eGTANBgkqhkiG9w0BAQsFADBUMQwwCgYDVQQGEwNh\n" +
                    "aW0xDDAKBgNVBAgTA2FpbTEMMAoGA1UEBxMDYWltMQwwCgYDVQQKEwNhaW0xDDAK\n" +
                    "BgNVBAsTA2FpbTEMMAoGA1UEAxMDYWltMCAXDTIwMTEwMzA4NDIyNloYDzIxMjAx\n" +
                    "MDEwMDg0MjI2WjBUMQwwCgYDVQQGEwNhaW0xDDAKBgNVBAgTA2FpbTEMMAoGA1UE\n" +
                    "BxMDYWltMQwwCgYDVQQKEwNhaW0xDDAKBgNVBAsTA2FpbTEMMAoGA1UEAxMDYWlt\n" +
                    "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAp+Ve2Ae2BOpyjl2IzPbn\n" +
                    "yAQJhkWwwxVYpIm6udB+iRgLMy1ka2obAzVDoptpJLg6tsXd/NNtURujrhfElEoI\n" +
                    "In8pwInPTCvxqRN87Hi0jVSCjHandOEfItxS5YXUuTesf2bFmouJc9GmKsQpGzNk\n" +
                    "t/PmCLre2vuuMFOmUMQUxhmANiActPKIodbBQOlXB4SrOiX0AOrTWXJcYHw7HSSP\n" +
                    "Jw8LZXZexF7AGEKBx5jBpfjomyDYo+/8Qs0cHXPmFTehDoqhoyzjLiQYxj9//n06\n" +
                    "8Ej6LVmEmR7l5Q0wlZcqxw+x95kb6uqHvVU03JMqK/GRdkFYKtM2mOt76xASXUn7\n" +
                    "JQIDAQABoyEwHzAdBgNVHQ4EFgQUsdMhjwbbuPbCMrC77WD5yLYy+74wDQYJKoZI\n" +
                    "hvcNAQELBQADggEBAG7drW5MeolO8jbOxYkLtgjF8xAUHqNqo/zp88fSTWv+C+VS\n" +
                    "d5xUL20rBfpqM7CMjXFfF52FMrysGRfDOmCXC6MPLHFCQmKGFNwYop58Qm8VM2om\n" +
                    "zSoSO/J33/3PdGCgMCePMKydNdlp27vS/GUfozR7sskxotrlUWrMyIAXwoZOvKBk\n" +
                    "aYOx1nk8X+Wv/dG/I7dOnN6eHUjzyCIejtapwrn1A89q1Gs84d8cCP3QTBn4Tz5S\n" +
                    "ot7wl+jV64K+D/gHeTmsMtBFBLcA+hou6nfJRi1N6b2WIlk2kh9IFUNGTqr5/73w\n" +
                    "acAzqIYG0OJPU1bJ/EXB+rXcyYhWIJZSOeQhjgs=";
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
        if (!APCustomUtils.isAppInstalled(APMainApp.getApp(), mNewPackageName)) {
            Intent intent = getInstallIntent();
            try {
                waitForResult(intent, 1);
            } catch (Exception e) {
                APMLog.e(TAG, e.toString());
            }
        }
    }

    public int waitResult = 0;
    private void waitForResult(Intent intent, int requestCode) {
        waitResult |= requestCode;
        Runnable timoutRunnable = () -> waitResult &= requestCode ^ -1;
        APMainApp.getApp().postDelayed(timoutRunnable, 300000); // 5分钟
        if (APMainApp.getApp().mMainActivity != null) {
            APMainApp.getApp().mMainActivity.startActivityForResult(intent, requestCode);
        }
        while ((waitResult & requestCode) == requestCode) {
            try {
                Thread.sleep(800);
                if (requestCode == 1 && APCustomUtils.isAppInstalled(APMainApp.getApp(), mNewPackageName)) {
                    waitResult &= requestCode ^ -1;
                }
            } catch (InterruptedException e) {
            }
        }
        APMLog.e(TAG, "waitForResult end");
        APMainApp.getApp().removeCallbacks(timoutRunnable);
    }

    public int iTryFirst = 0;
    public void onActivityResult(Context context, int requestCode, int resultCode, Intent intent) {
        if (APCustomUtils.isAppInstalled(APMainApp.getApp(), mNewPackageName)) {
            APMLog.e(TAG, "install successed");
            waitResult &= requestCode ^ -1;
        } else {
            // 弹框继续
            if (iTryFirst != 0) {
                APMLog.e(TAG, "install failed");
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
                            if (APMainApp.getApp().mMainActivity != null) {
                                APMainApp.getApp().mMainActivity.startActivityForResult(installIntent, 1);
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
            uri = FileProvider.getUriForFile(APMainApp.getApp(), BuildConfig.APPLICATION_ID + ".fileprovider", new File(mOutputApkPath));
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
            List<ResolveInfo> list = APMainApp.getApp().getPackageManager().queryIntentActivities(intent, MATCH_DEFAULT_ONLY);
            for (ResolveInfo item : list) {
                APMainApp.getApp().grantUriPermission(item.activityInfo.packageName, intent.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
        } catch (Exception e) {
            APMLog.e(TAG, e.toString());
        }
        try {
            APMainApp.getApp().grantUriPermission("com.android.packageinstaller", intent.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception e) {
            APMLog.e(TAG, e.toString());
        }
        return intent;
    }
}
