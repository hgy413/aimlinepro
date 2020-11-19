package com.aimexpert.engine.client.core;

import android.content.ComponentName;
import android.os.Bundle;

public interface VirtualEngineCallback {
    VirtualEngineCallback EMPTY = new EmptyDelegate();

    class EmptyDelegate implements VirtualEngineCallback {

        @Override
        public Bundle invokeFromAnyWhere(Bundle param) {
            return null;
        }

        @Override
        public void onProcessDied(String pkg, String processName) {

        }

        @Override
        public void onProcessCreate(String pkg, String processName) {

        }

        @Override public void onActivityCreated(ComponentName componentName) {

        }

        @Override public void onActivityDestroyed(ComponentName componentName) {

        }

        @Override
        public boolean isShowForegroundNotification() {
            return true;
        }
    }

    Bundle invokeFromAnyWhere(Bundle param);

    void onProcessDied(String pkg, String processName);
    void onProcessCreate(String pkg, String processName);
    void onActivityCreated(ComponentName componentName);
    void onActivityDestroyed(ComponentName componentName);
    boolean isShowForegroundNotification();
}
