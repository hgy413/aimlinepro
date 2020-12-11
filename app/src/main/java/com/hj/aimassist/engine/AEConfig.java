package com.hj.aimassist.engine;

import android.os.Bundle;
import android.text.TextUtils;

import com.aimassist.pro.client.core.VirtualEngineCallback;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AAMMKVUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AEConfig extends  VirtualEngineCallback.EmptyDelegate {
    @Override
    public Bundle invokeFromAnyWhere(Bundle param) {
        String method = param.getString("method");
        if (TextUtils.isEmpty(method)) {
            return super.invokeFromAnyWhere(param);
        }

        if (method.equals("isBanMessageBox")) {
            Bundle bundle = isBanMessageBox(param);
            if (bundle != null) return bundle;
        }
        if (method.equals("getNoRecordCtrl")) {
            Bundle bundle = getNoRecordCtrl(param);
            if (bundle != null) return bundle;
        }
        return super.invokeFromAnyWhere(param);
    }

    private Bundle getNoRecordCtrl(Bundle param) {
        Bundle bundle = new Bundle();
        try {
            bundle.putBoolean(AAContant.vafullmode_lines, AAMMKVUtils.getBoolean(AAContant.vafullmode_lines, false));
            bundle.putBoolean(AAContant.lengthen_trackline, AAMMKVUtils.getBoolean(AAContant.lengthen_trackline, false));
            bundle.putBoolean(AAContant.bank_shot, AAMMKVUtils.getBoolean(AAContant.bank_shot, false));
            String style = AACustomUtils.getGuideLineStyle();
            if (style.equalsIgnoreCase(AAContant.thin)) {
                bundle.putInt(AAContant.guideline_style, 0); // bundle传int，不是mmkv
            } else if (style.equalsIgnoreCase(AAContant.normal)) {
                bundle.putInt(AAContant.guideline_style, 1);
            } else {
                bundle.putInt(AAContant.guideline_style, 2);
            }
            if (param.getBoolean("json")) {
                String eBallVersionName = AAMMKVUtils.getString(AAContant.eball_curversion, "");
                if (!TextUtils.isEmpty(eBallVersionName)) {
                    bundle.putString("json", AAMMKVUtils.getString(eBallVersionName, ""));
                }
            }
        } catch (Exception e) {
            //
        }
        return bundle;
    }

    private Bundle isBanMessageBox(Bundle param) {
        Bundle bundle = new Bundle();
        try {
            String title = param.getString("title").toLowerCase();
            String message = param.getString("message").toLowerCase();
            Set<String> set = AAMMKVUtils.getStringSet(AAContant.anti_showmsg_list);
            AAMLog.e("MyTest", "title:" + title + ",set:" + set + ",message:" + message);
            Map<String, Object> map = new HashMap<>();
            map.put("title", title);
            map.put("msg", message);
            reportToAppsFlyer(AAContant.showmsg_ret, map);
            if (set != null) {
                for (String match : set) {
                    if (title.contains(match.toLowerCase())) {
                        bundle.putBoolean("result", false);
                        map.put("ret", false);
                        reportToAppsFlyer(AAContant.showmsg_ret_off, map);
                        return bundle;
                    }
                }
                for (String match : set) { // 如 thrid-party只会出现在message中
                    if (message.contains(match.toLowerCase())) {
                        bundle.putBoolean("result", false);
                        map.put("ret", false);
                        reportToAppsFlyer(AAContant.showmsg_ret_off, map);
                        return bundle;
                    }
                }
            } else {
                if (title.contains("ban") || title.contains("alert")) {
                    bundle.putBoolean("result", false);
                    map.put("ret", false);
                    reportToAppsFlyer(AAContant.showmsg_ret_off, map);
                    return bundle;
                }
            }
        } catch (Throwable ignore) {
            //
        }
        bundle.putBoolean("result", true);
        return bundle;
    }

    private void reportToAppsFlyer(String key, Map<String, Object> map) {
        try {
            // AppsFlyerLib.getInstance().trackEvent(MainApp.getApp(), key, map);
        } catch (Exception e) {
        }
    }

    @Override
    public boolean isShowForegroundNotification() {
        return false;
    }
}
