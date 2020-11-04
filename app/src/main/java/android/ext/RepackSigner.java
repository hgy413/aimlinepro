package android.ext;

import android.ext.zipio.ZioEntry;
import android.ext.zipio.ZipInput;
import android.ext.zipio.ZipOutput;
import android.util.Base64;
import android.util.Log;

import com.hj.aimassist.utils.Contant;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.RandomAccessFile;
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

public class RepackSigner {
    private static final String TAG = "RepackSigner";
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
    IRepackListener mListener;
    X509Certificate mPublicKey = null;
    PrivateKey mPrivateKey = null;

    public RepackSigner(IRepackListener listener) {
        mInputApkPath = RepackHelper.getInputApkPath();
        mOutputApkPath = RepackHelper.getOutputApkPath();
        // 包名不能写错，全小写，前面最好带个com.
        mNewPackageName = RepackHelper.getNewPackageName();
        mNewLabel = RepackHelper.getNewLabel();
        mListener = listener;
        run();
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
                mListener.onSucessed();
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
            ZioEntry dexEntry = fixDex(zioEntries);
            zipOutput.write(dexEntry);
            mListener.onProgress(40);

            // resources.arsc
            ZioEntry resEntry = fixResources(zioEntries);
            zipOutput.write(resEntry);
            mListener.onProgress(50);

            // MANIFEST.MF
            Manifest manifest =  addDigestsToManifest(zioEntries, androidManifestEntry, dexEntry, resEntry);
            if (canceled) return;
            ZioEntry ze = new ZioEntry(JarFile.MANIFEST_NAME);
            ze.setTime(timestamp);
            manifest.write(ze.getOutputStream());
            zipOutput.write(ze);
            mListener.onProgress(60);

            // CERT.SF
            ze = new ZioEntry(CERT_SF_NAME);
            ze.setTime(timestamp);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            generateSignatureFile(manifest, out);
            if (canceled) return;
            byte[] sfBytes = out.toByteArray();
            ze.getOutputStream().write(sfBytes);
            zipOutput.write(ze);
            mListener.onProgress(70);

            // CERT.RSA
            ze = new ZioEntry(CERT_RSA_NAME);
            ze.setTime(timestamp);
            writeSignatureBlock(sfBytes, ze.getOutputStream());
            zipOutput.write(ze);
            if (canceled) return;
            mListener.onProgress(80);

            // Everything else
            copyFiles(manifest, zioEntries, zipOutput, timestamp);
            mListener.onProgress(90);
            if (canceled) return;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            zipOutput.close();
            mListener.onProgress(100);
            mListener.onSucessed();
            if (canceled) {
                try {
                    if (outputZipFilename != null) new File(outputZipFilename).delete();
                } catch (Throwable t) {
                    Log.e(TAG, t.getClass().getName() + ":" + t.getMessage());
                }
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
            replaces[0] = Contant.MAIN_LABEL.getBytes(StandardCharsets.UTF_16LE);
            replaces[1] = mNewLabel.getBytes(StandardCharsets.UTF_16LE);

            replaces[2] = Contant.MAIN_PKGNAME.getBytes(StandardCharsets.UTF_16LE);
            replaces[3] = mNewPackageName.getBytes(StandardCharsets.UTF_16LE);

            for (int index = 0; index < replaces.length; index += 2) {
                byte[] src = replaces[index];
                List<Integer> list = RepackHelper.matchIndexListOf(data, data.length, src);
                for (int offset : list) {
                    if (offset >= 0) {
                        Log.e(TAG, String.format("[fixManifest]-[%d]-offset:0x08x", index, offset));
                        System.arraycopy(replaces[index + 1], 0, data, offset, replaces[index + 1].length);
                    }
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
    private Manifest addDigestsToManifest(Map<String, ZioEntry> entries, ZioEntry androidManifestEntry, ZioEntry dexEntry, ZioEntry resEntry)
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
                } else if (name.equals(CLASS_DEX_NAME)) {
                    data = dexEntry.getInputStream();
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
            if (name.equals(CLASS_DEX_NAME)) {
                continue;
            }
            if (canceled) break;
            i += 1;
            ZioEntry inEntry = input.get(name);
            inEntry.setTime(timestamp);
            output.write(inEntry);
        }
    }

    private byte[] getSigBlockTemplate() {
        String certEntityString = "MIIFmgYJKoZIhvcNAQcCoIIFizCCBYcCAQExCzAJBgUrDgMCGgUAMAsGCSqGSIb3\n" +
                "DQEHAaCCA60wggOpMIICkaADAgECAgQ/XQivMA0GCSqGSIb3DQEBCwUAMIGEMRQw\n" +
                "EgYDVQQGDAtmbGFzaGRvZ19mZjEUMBIGA1UECAwLZmxhc2hkb2dfZmYxFDASBgNV\n" +
                "BAcMC2ZsYXNoZG9nX2ZmMRQwEgYDVQQKDAtmbGFzaGRvZ19mZjEUMBIGA1UECwwL\n" +
                "Zmxhc2hkb2dfZmYxFDASBgNVBAMMC2ZsYXNoZG9nX2ZmMB4XDTE5MDUwNjA2NDUy\n" +
                "M1oXDTQ0MDQyOTA2NDUyM1owgYQxFDASBgNVBAYMC2ZsYXNoZG9nX2ZmMRQwEgYD\n" +
                "VQQIDAtmbGFzaGRvZ19mZjEUMBIGA1UEBwwLZmxhc2hkb2dfZmYxFDASBgNVBAoM\n" +
                "C2ZsYXNoZG9nX2ZmMRQwEgYDVQQLDAtmbGFzaGRvZ19mZjEUMBIGA1UEAwwLZmxh\n" +
                "c2hkb2dfZmYwggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCf6oAhTMjt\n" +
                "mNPB4jkqV/efLnYH8Kn2mzzBdX4qojZA8xDlDPYC6KuAEggjWSqVvExoHBBcYwcy\n" +
                "4I057jbBi2VnUX2XezBdfICr6Qu/YBsPbmUjGxPRm9Hm8sOQAogrUTInua4XJv+g\n" +
                "x6zKOcFkPSiLQKYGAz0bgufZLNvkXZkQHlG6YVuhE0yRqM5IRKPRWHNHy5600N67\n" +
                "y4VLfKEGiFFcT2vdP5mN2OzibkLzf1J59iLNzuBOhJFLDS1XT+IVAzGfEpOs/JiW\n" +
                "VJBHOUD9zGBkIuliflwkZFKjkd8y0dhMmfY+eOtX0wILYghLcccvlR5ZfGABmABC\n" +
                "ufSIkRCXKhTHAgMBAAGjITAfMB0GA1UdDgQWBBQ22tSBJ7JvAxjOUS5AxskkpToQ\n" +
                "njANBgkqhkiG9w0BAQsFAAOCAQEAH+cJl6+ul2dmb22WY6n5pYVo/LusIUuYhkd5\n" +
                "VJOrmvXaI4Nw27xo0tjfp9dPcBRuF0l8EnPflkgNmEXDZ1UCCG+IYtpRxnjnecC2\n" +
                "8oFp0TYxiz40+ZqThbvm6zLhgVDl3NaSiJhf/WknpKoljDPVFpyPWt2xovNG/3iN\n" +
                "lF6zz5dwO2xKZpWhJhlT2Byo5HtI+UnlD6ybJpaVstw9YqUpB1W5dgxYqM135iHh\n" +
                "IeL0Cmb+EvJB/YUqtV/wOpeB4s4ktXQ43ITEk1Qzmv+dtJwOBL3rhvc0FEtcxeqR\n" +
                "CqKZBA5IYPG0PJE8OAPNQdjw0mjF9wupPuGADTDCZxhvklELeTGCAbUwggGxAgEB\n" +
                "MIGNMIGEMRQwEgYDVQQGDAtmbGFzaGRvZ19mZjEUMBIGA1UECAwLZmxhc2hkb2df\n" +
                "ZmYxFDASBgNVBAcMC2ZsYXNoZG9nX2ZmMRQwEgYDVQQKDAtmbGFzaGRvZ19mZjEU\n" +
                "MBIGA1UECwwLZmxhc2hkb2dfZmYxFDASBgNVBAMMC2ZsYXNoZG9nX2ZmAgQ/XQiv\n" +
                "MAkGBSsOAwIaBQAwDQYJKoZIhvcNAQEBBQAEggEA\n";
        return Base64.decode(certEntityString, 0);
    }

    private PrivateKey getPrivateKey() throws GeneralSecurityException {
        if (null == mPrivateKey) {
            String privateKeyString = "MIIEpAIBAAKCAQEAn+qAIUzI7ZjTweI5Klf3ny52B/Cp9ps8wXV+KqI2QPMQ5Qz2\n" +
                    "AuirgBIII1kqlbxMaBwQXGMHMuCNOe42wYtlZ1F9l3swXXyAq+kLv2AbD25lIxsT\n" +
                    "0ZvR5vLDkAKIK1EyJ7muFyb/oMesyjnBZD0oi0CmBgM9G4Ln2Szb5F2ZEB5RumFb\n" +
                    "oRNMkajOSESj0VhzR8uetNDeu8uFS3yhBohRXE9r3T+Zjdjs4m5C839SefYizc7g\n" +
                    "ToSRSw0tV0/iFQMxnxKTrPyYllSQRzlA/cxgZCLpYn5cJGRSo5HfMtHYTJn2Pnjr\n" +
                    "V9MCC2IIS3HHL5UeWXxgAZgAQrn0iJEQlyoUxwIDAQABAoIBAAccRCo24dA+tVuv\n" +
                    "lV8enjIDvNfJiaUfbeokMUHwCH2G0T99/gpPEiEVrCr2MgCKaNNQPCH/fThz55Ol\n" +
                    "1eVxL0cSxoTPw2zEtmvuZslRmqJrBDA1agIt7X1ZWfyzQB6883/0r5rz7vXVKweq\n" +
                    "3cB5P65BZ6Bo0HTCs1BiwDw9NSsUO/laYdA70GrfN4ajPlV4vjltIB1o/nUp7Qh1\n" +
                    "A0/lGf7ahmgGDrRHgC70N1pcBn98zKdr3H6uRbAT3ki97k/pKtuBz8FcGG8IHEx3\n" +
                    "sKRokpI820tglctRiX9uOX6HqVZ0prUurMJmY4HduEnx7l/zm8yJfJFh9lzqjDrQ\n" +
                    "Ezg59zECgYEA3Uk2uepUm2Nvmhym88dEgkuDK7EFCNoy6GTMiHZt0tQgVkM9eJVH\n" +
                    "bGAZiJK682GxYaMR4Pfa3bR2wns8grd+oaqxBk85y/6ilPkZ3KgOPaMXNihSgy2z\n" +
                    "0UMqVCKo/bioKRatE7ElkpKkHxGW8sL6bZDpHo7L5te/B1bE16Ww900CgYEAuQCv\n" +
                    "XG69OrI1eqPnv8oz8jNV19JTfX0PXwUUnl6EzfQyIugn11JVuN63RU8TXNp7j8Zd\n" +
                    "xgL17KlASnoDpG5BYEebEnJU07KHsilmzkaGhwJ1Kc55wcd75fg8lx7RMHyTsqOL\n" +
                    "tzoq5Vin7zq2yE+dWRg7TozBOl96vO6m+G7/OmMCgYEAzOxnLMaP8ZKlIE/WYD0x\n" +
                    "+YOahpSZN/hxWns2Wk1qKOrew2Pjgk6j5P4dxzcyv/7BeMy92ttNKTFdJX9gqyDo\n" +
                    "uShMZa5qtLorr8/7njdXcMce0L2IpAhn1KvhgCbU3pnpyJtCTtEnHVSFfmwYoNnl\n" +
                    "dh/TcsQEmdNECbTV92putqUCgYEAsBIz04/dbtCOz1LRTJpACCHNcGNPbJ4qk+98\n" +
                    "6SDh2jWvxcMXr/k/dnwZBtC0h+m0MWjEdKD6tyt58afgcY0xkVV1BABmNTizpt96\n" +
                    "ZZV/kVzIb2qAPOoDRCKWX+lHhJL76sd2QIMOskpHQgqqTUhgY5wJTb/uYwTeBpRH\n" +
                    "uyfApysCgYBF5YfgDe49uL8q91WSJWguCian0hEOC4o5iydY+uubqK6BMABbObbn\n" +
                    "J5pFmyKt8CUKXx4HYX2czMznfxinkiNLDXlryvE8V1Lh5Ue15RXH9ZBqwqPOU6j3\n" +
                    "xn2FO88wDAlwYy/aShY0nH8WQSma2q0Pl7q4qYjl97CJ6ZnoxQ1aGQ==";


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
            String certEntityString = "MIIDqTCCApGgAwIBAgIEP10IrzANBgkqhkiG9w0BAQsFADCBhDEUMBIGA1UEBgwL\n" +
                    "Zmxhc2hkb2dfZmYxFDASBgNVBAgMC2ZsYXNoZG9nX2ZmMRQwEgYDVQQHDAtmbGFz\n" +
                    "aGRvZ19mZjEUMBIGA1UECgwLZmxhc2hkb2dfZmYxFDASBgNVBAsMC2ZsYXNoZG9n\n" +
                    "X2ZmMRQwEgYDVQQDDAtmbGFzaGRvZ19mZjAeFw0xOTA1MDYwNjQ1MjNaFw00NDA0\n" +
                    "MjkwNjQ1MjNaMIGEMRQwEgYDVQQGDAtmbGFzaGRvZ19mZjEUMBIGA1UECAwLZmxh\n" +
                    "c2hkb2dfZmYxFDASBgNVBAcMC2ZsYXNoZG9nX2ZmMRQwEgYDVQQKDAtmbGFzaGRv\n" +
                    "Z19mZjEUMBIGA1UECwwLZmxhc2hkb2dfZmYxFDASBgNVBAMMC2ZsYXNoZG9nX2Zm\n" +
                    "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAn+qAIUzI7ZjTweI5Klf3\n" +
                    "ny52B/Cp9ps8wXV+KqI2QPMQ5Qz2AuirgBIII1kqlbxMaBwQXGMHMuCNOe42wYtl\n" +
                    "Z1F9l3swXXyAq+kLv2AbD25lIxsT0ZvR5vLDkAKIK1EyJ7muFyb/oMesyjnBZD0o\n" +
                    "i0CmBgM9G4Ln2Szb5F2ZEB5RumFboRNMkajOSESj0VhzR8uetNDeu8uFS3yhBohR\n" +
                    "XE9r3T+Zjdjs4m5C839SefYizc7gToSRSw0tV0/iFQMxnxKTrPyYllSQRzlA/cxg\n" +
                    "ZCLpYn5cJGRSo5HfMtHYTJn2PnjrV9MCC2IIS3HHL5UeWXxgAZgAQrn0iJEQlyoU\n" +
                    "xwIDAQABoyEwHzAdBgNVHQ4EFgQUNtrUgSeybwMYzlEuQMbJJKU6EJ4wDQYJKoZI\n" +
                    "hvcNAQELBQADggEBAB/nCZevrpdnZm9tlmOp+aWFaPy7rCFLmIZHeVSTq5r12iOD\n" +
                    "cNu8aNLY36fXT3AUbhdJfBJz35ZIDZhFw2dVAghviGLaUcZ453nAtvKBadE2MYs+\n" +
                    "NPmak4W75usy4YFQ5dzWkoiYX/1pJ6SqJYwz1Racj1rdsaLzRv94jZRes8+XcDts\n" +
                    "SmaVoSYZU9gcqOR7SPlJ5Q+smyaWlbLcPWKlKQdVuXYMWKjNd+Yh4SHi9Apm/hLy\n" +
                    "Qf2FKrVf8DqXgeLOJLV0ONyExJNUM5r/nbScDgS964b3NBRLXMXqkQqimQQOSGDx\n" +
                    "tDyRPDgDzUHY8NJoxfcLqT7hgA0wwmcYb5JRC3k=";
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
}
