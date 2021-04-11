package com.lody.virtual.client.core;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

public interface AppCallback {

    AppCallback EMPTY = new EmptyCallbackDelegate();

    class EmptyCallbackDelegate implements AppCallback {

        @Override
        public void beforeStartApplication(String packageName, String processName, Context context) {
            // Empty
        }

        @Override
        public void beforeApplicationCreate(String packageName, String processName, Application application) {
            // Empty
        }

        @Override
        public void afterApplicationCreate(String packageName, String processName, Application application) {
            // Empty
        }

        @Override
        public void handleIntent(Intent intent) { // lds
            // EMPTY
        }

        @Override
        public void beforeActivityCreate(Activity activity) {
            // Empty
        }

        @Override
        public void beforeActivityResume(Activity activity) {
            // Empty
        }

        @Override
        public void beforeActivityPause(Activity activity) {
            // Empty
        }

        @Override
        public void beforeActivityDestroy(Activity activity) {
            // Empty
        }

        @Override
        public void afterActivityCreate(Activity activity) {
            // Empty
        }

        @Override
        public void afterActivityResume(Activity activity) {
            // Empty
        }

        @Override
        public void afterActivityPause(Activity activity) {
            // Empty
        }

        @Override
        public void afterActivityDestroy(Activity activity) {
            // Empty
        }

        @Override
        public Bundle invokeFromAnyWhere(Bundle param) {
            return null;
        }
    }

    void beforeStartApplication(String packageName, String processName, Context context);

    void beforeApplicationCreate(String packageName, String processName, Application application);

    void handleIntent(Intent intent); // lds

    void afterApplicationCreate(String packageName, String processName, Application application);

    void beforeActivityCreate(Activity activity);

    void beforeActivityResume(Activity activity);

    void beforeActivityPause(Activity activity);

    void beforeActivityDestroy(Activity activity);

    void afterActivityCreate(Activity activity);

    void afterActivityResume(Activity activity);

    void afterActivityPause(Activity activity);

    void afterActivityDestroy(Activity activity);

    Bundle invokeFromAnyWhere(Bundle param);
}
