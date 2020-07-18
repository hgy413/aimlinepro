package com.eballtool.aimexpert.bill;

import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;

import com.eballtool.aimexpert.utils.MLog;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

public class Security {
    private static final String TAG = "IABUtil/Security";
    private static final String KEY_FACTORY_ALGORITHM = "RSA";
    private static final String SIGNATURE_ALGORITHM = "SHA1withRSA";

//    public static final String BASE_64_ENCODED_PUBLIC_KEY =
//        "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAlHlNQtHdkr4PqgrlgI1NGM9" +
//                "AJzND4c9qKJ/1BmEO73v1oBW8lRHmlsFdI5C24IMieNWy38A6oEW5Nx3LLhk" +
//                "H5gNBbAHqOUPXZ7iI+bWqdAf81dAqi4EeOyx6jlaDmZWEOhjm1FQ7RPJq3njl" +
//                "5ki2zXh4VpuuqCyQ+8EL+5+/gkJ55JO4gyHTDDbc/bS5hDkjpWvIMR52Iid2gi" +
//                "2jfPlq5i65PUT5bIFT6+ZrG2M2aamrfXk//AT3JqAF/OQL2GbAjjLYJEEkJbeR3l" +
//                "q59Bb/1GxeU/Pv3tBNnq80tql+EzfaYw+q5Okla+a/2Bch9DwNW+isDWX1m8bgGah" +
//                "tH2RWpQIDAQAB";

    // 测试使用的key
    public static final String BASE_64_ENCODED_PUBLIC_KEY =
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAl2rXS9V45MqlBInLTdfk4Pq" +
                    "wDtO64MAbLOir3ab00c9lz5ns8IoDmdGEo8nl9zfNvrfEUi1Lu/CBbEpBP3yw" +
                    "z1l8pojl6kQfalbpz5DHhco8Qjy2/uEJ4CvzVPevVw7yPYkaGE2UcB9JblQu" +
                    "R+VuPwkVD7TayAY/2NmR" +
                    "jpoPXv9ztAArhIJpnr5TAjkB+Y+70gbLWiSEHRsv53HZx5o5+psDYoX" +
                    "q5GqCdt1VlXxFTdrsF9UPn6oezkCw0mosqDOJqC8tsU5XEDnc4WJsqrJkv" +
                    "Kmxy0AlXDUh6Ir3b3qvOg42oiAv3x3jWPGUWVU+RuyK19DWdlMhBDU4kUNYzXqVvwIDAQAB";


    static boolean verifyPurchase(String base64PublicKey, String signedData, String signature) {
        if ((TextUtils.isEmpty(signedData) || TextUtils.isEmpty(base64PublicKey)
                || TextUtils.isEmpty(signature))
        ) {
            MLog.w(TAG, "Purchase verification failed: missing data.");
            return false;
        }
        PublicKey key = generatePublicKey(base64PublicKey);
        return verify(key, signedData, signature);
    }

    private static boolean verify(PublicKey publicKey, String signedData, String signature) {
        byte[] signatureBytes;
        try {
            signatureBytes = Base64.decode(signature, Base64.DEFAULT);
        } catch (Throwable e) {
            MLog.w(TAG, "Base64 decoding failed.");
            return false;
        }
        try {
            Signature signatureAlgorithm = Signature.getInstance(SIGNATURE_ALGORITHM);
            signatureAlgorithm.initVerify(publicKey);
            signatureAlgorithm.update(signedData.getBytes());
            if (!signatureAlgorithm.verify(signatureBytes)) {
                MLog.w(TAG, "Signature verification failed...");
                return false;
            }
            return true;
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return false;
    }

    private static PublicKey generatePublicKey(String encodedPublicKey) {
        try {
            byte[] decodedKey = Base64.decode(encodedPublicKey, Base64.DEFAULT);
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_FACTORY_ALGORITHM);
            return keyFactory.generatePublic(new X509EncodedKeySpec(decodedKey));
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (InvalidKeySpecException e) {
            e.printStackTrace();
        }
        return null;
    }
}
