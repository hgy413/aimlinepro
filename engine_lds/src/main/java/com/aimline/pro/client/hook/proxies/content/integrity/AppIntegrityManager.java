package com.aimline.pro.client.hook.proxies.content.integrity;

import android.content.IntentSender;
import android.content.integrity.IAppIntegrityManager;
import android.os.Bundle;

import java.util.List;

public class AppIntegrityManager extends IAppIntegrityManager.Stub {
    public String getCurrentRuleSetProvider() {
        return null;
    }

    public String getCurrentRuleSetVersion() {
        return null;
    }

    public Bundle getCurrentRules() {
        return null;
    }

    public List<String> getWhitelistedRuleProviders() {
        return null;
    }

    public void updateRuleSet(String str, Bundle bundle, IntentSender intentSender) {
    }
}