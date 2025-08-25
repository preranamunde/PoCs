package com.nutantek.sanjayjaiswal;

import android.content.Context;
import com.facebook.react.bridge.*;
import java.io.InputStream;

public class AppKeyModule extends ReactContextBaseJavaModule {
    public AppKeyModule(ReactApplicationContext context) {
        super(context);
    }

    @Override
    public String getName() {
        return "AppKeyModule";
    }

    @ReactMethod
    public void getEncryptedAppKey(Promise promise) {
        try {
            Context context = getReactApplicationContext();
            InputStream is = context.getAssets().open("app_key.txt");
            byte[] raw = new byte[is.available()];
            is.read(raw);
            is.close();

            String appKey = new String(raw).trim();
            promise.resolve(appKey);  // just return the app key
        } catch (Exception e) {
            promise.reject("FILE_READ_ERROR", e);
        }
    }
}
