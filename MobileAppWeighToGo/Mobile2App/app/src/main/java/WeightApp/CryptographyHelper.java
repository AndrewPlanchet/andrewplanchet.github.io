package WeightApp;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class CryptographyHelper {
    private static final String AndroidKeyStore = "AndroidKeyStore";
    private static final String AES_ALIAS = "WeightAppPhoneKey";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    // Generate Key if not already present
    public static void generateKeyIfNeeded() {
        try {
            KeyStore keyStore = KeyStore.getInstance(AndroidKeyStore);
            keyStore.load(null);
            if (!keyStore.containsAlias(AES_ALIAS)) {
                KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, AndroidKeyStore);
                keyGenerator.init(new KeyGenParameterSpec.Builder(AES_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .build());
                keyGenerator.generateKey();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Encrypt text
    public static String encrypt(String plainText) {
        try {
            generateKeyIfNeeded();
            KeyStore keyStore = KeyStore.getInstance(AndroidKeyStore);
            keyStore.load(null);
            SecretKey secretKey = (SecretKey) keyStore.getKey(AES_ALIAS, null);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] iv = cipher.getIV();
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));

            // Combine and store in a single database column string
            byte[] combined = new byte[iv.length + encryptedBytes.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);
            return Base64.encodeToString(combined, Base64.DEFAULT);
        } catch (Exception e) { return plainText; }
    }

    // Decrypt text
    public static String decrypt(String encryptedText) {
        try {
            KeyStore keyStore = KeyStore.getInstance(AndroidKeyStore);
            keyStore.load(null);
            SecretKey secretKey = (SecretKey) keyStore.getKey(AES_ALIAS, null);
            byte[] combined = Base64.decode(encryptedText, Base64.DEFAULT);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(128, combined, 0, 12);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);
            byte[] decryptedBytes = cipher.doFinal(combined, 12, combined.length - 12);
            return new String(decryptedBytes, "UTF-8");
        } catch (Exception e) { return encryptedText; }
    }
}