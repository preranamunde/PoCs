package com.pocs;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;

import java.io.InputStream;
import java.security.MessageDigest;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class AppKeyModule extends ReactContextBaseJavaModule {

    public AppKeyModule(ReactApplicationContext context) {
        super(context);
    }

    @Override
    public String getName() {
        return "AppKeyModule"; // Must match what you call in JS
    }

    // Generate a fixed AES key from a passphrase
    private SecretKey getFixedKey() throws Exception {
        String passphrase = "MySuperSecretKey"; // change to your own secret
        byte[] keyBytes = MessageDigest.getInstance("SHA-256")
                .digest(passphrase.getBytes("UTF-8"));
        return new SecretKeySpec(keyBytes, "AES");
    }

    @ReactMethod
    public void getEncryptedAppKey(Promise promise) {
        try {
            Context context = getReactApplicationContext();
            SharedPreferences prefs = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE);

            // Return cached encrypted key if exists
            String cached = prefs.getString("app_key_encrypted", null);
            if (cached != null) {
                promise.resolve(cached);
                return;
            }

            // Read app_key.txt safely
            InputStream is;
            try {
                is = context.getAssets().open("app_key.txt");
            } catch (Exception e) {
                promise.reject("FILE_NOT_FOUND", "app_key.txt missing in assets");
                return;
            }

            byte[] raw = new byte[is.available()];
            is.read(raw);
            is.close();
            String appKey = new String(raw).trim();

            // Encrypt with AES safely
            SecretKey key = getFixedKey();
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding"); // safe mode
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = cipher.doFinal(appKey.getBytes("UTF-8"));

            String encryptedStr = Base64.encodeToString(encrypted, Base64.NO_WRAP);

            // Cache it in SharedPreferences
            prefs.edit().putString("app_key_encrypted", encryptedStr).apply();

            promise.resolve(encryptedStr);

        } catch (Exception e) {
            promise.reject("ENCRYPTION_ERROR", e);
        }
    }

    @ReactMethod
    public void decryptAppKey(String encryptedKey, Promise promise) {
        try {
            SecretKey key = getFixedKey();
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key);

            byte[] decoded = Base64.decode(encryptedKey, Base64.NO_WRAP);
            String originalKey = new String(cipher.doFinal(decoded), "UTF-8");

            promise.resolve(originalKey);
        } catch (Exception e) {
            promise.reject("DECRYPTION_ERROR", e);
        }
    }
}
