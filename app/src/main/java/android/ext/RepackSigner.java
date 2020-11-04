package android.ext;

import android.ext.zipio.ZioEntry;
import android.ext.zipio.ZipInput;
import android.ext.zipio.ZipOutput;
import android.util.Base64;
import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Map;

public class RepackSigner {
    private static final String TAG = "RepackSigner";
    private boolean canceled = false;
    String mInputApkPath;
    String mOutputApkPath;
    String newPackageName;
    String newLabel;
    IRepackListener mListener;
    X509Certificate mPublicKey = null;

    public RepackSigner(IRepackListener listener) {
        mInputApkPath = RepackHelper.getInputApkPath();
        mOutputApkPath = RepackHelper.getOutputApkPath();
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


        } catch (IOException e) {
            e.printStackTrace();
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
}
