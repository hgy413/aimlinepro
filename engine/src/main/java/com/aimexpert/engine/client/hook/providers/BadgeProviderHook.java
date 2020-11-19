package com.aimexpert.engine.client.hook.providers;

import android.os.Bundle;

import com.aimexpert.engine.client.AClient;
import com.aimexpert.engine.client.hook.base.MethodBox;
import com.aimexpert.engine.client.ipc.VActivityManager;
import com.aimexpert.engine.os.VUserHandle;
import com.aimexpert.engine.remote.BadgerInfo;

import java.lang.reflect.InvocationTargetException;

public class BadgeProviderHook extends ExternalProviderHook {
    public BadgeProviderHook(Object base) {
        super(base);
    }

    @Override
    public Bundle call(MethodBox methodBox, String method, String arg, Bundle extras) throws InvocationTargetException {
        if("change_badge".equals(method)){
            BadgerInfo info = new BadgerInfo();
            info.userId = VUserHandle.myUserId();
            info.packageName = extras.getString("package");
            info.className = extras.getString("class");
            info.badgerCount = extras.getInt("badgenumber");
            VActivityManager.get().notifyBadgerChange(info);
            Bundle out = new Bundle();
            out.putBoolean("success", true);
            return out;
        } else if ("setAppBadgeCount".equals(method)) {
            BadgerInfo info = new BadgerInfo();
            info.userId = VUserHandle.myUserId();
            info.packageName = AClient.get().getCurrentPackage();
            info.badgerCount = extras.getInt("app_badge_count");
            VActivityManager.get().notifyBadgerChange(info);
            Bundle out = new Bundle();
            out.putBoolean("success", true);
        }
        return super.call(methodBox, method, arg, extras);
    }
}
