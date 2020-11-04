package android.ext;

import android.ext.zipio.ZioEntry;
import android.ext.zipio.ZipInput;
import android.ext.zipio.ZipOutput;
import android.util.Base64;
import android.util.Log;

import com.hj.aimassist.utils.Contant;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class RepackSigner {
    private static final String TAG = "RepackSigner";
    private static final String ANDROID_MANIFEST_NAME = "AndroidManifest.xml";
    private static final String RESOURCES_ARSC_NAME = "resources.arsc";
    private boolean canceled = false;
    String mInputApkPath;
    String mOutputApkPath;
    String mNewPackageName;
    String mNewLabel;
    IRepackListener mListener;
    X509Certificate mPublicKey = null;

    public RepackSigner(IRepackListener listener) {
        mInputApkPath = RepackHelper.getInputApkPath();
        mOutputApkPath = RepackHelper.getOutputApkPath();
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

            // resources.arsc
            ZioEntry resEntry = fixResources(zioEntries);
            zipOutput.write(resEntry);
            mListener.onProgress(50);


        } catch (IOException e) {
            e.printStackTrace();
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
}
