package com.hj.assistpro.engine;

import android.os.Bundle;
import android.text.TextUtils;

import com.aimassist.pro.client.core.VirtualEngineCallback;
import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APCustomUtils;
import com.hj.assistpro.utils.APMLog;
import com.hj.assistpro.utils.APMMKVUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class APConfig extends  VirtualEngineCallback.EmptyDelegate {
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
            bundle.putBoolean(APContant.vafullmode_lines, APMMKVUtils.getBoolean(APContant.vafullmode_lines, false));
            bundle.putBoolean(APContant.lengthen_trackline, APMMKVUtils.getBoolean(APContant.lengthen_trackline, false));
            bundle.putBoolean(APContant.bank_shot, APMMKVUtils.getBoolean(APContant.bank_shot, false));
            bundle.putBoolean(APContant.three_lines, APMMKVUtils.getBoolean(APContant.three_lines, false));
            String style = APCustomUtils.getGuideLineStyle();
            if (style.equalsIgnoreCase(APContant.thin)) {
                bundle.putInt(APContant.guideline_style, 0); // bundle传int，不是mmkv
            } else if (style.equalsIgnoreCase(APContant.normal)) {
                bundle.putInt(APContant.guideline_style, 1);
            } else {
                bundle.putInt(APContant.guideline_style, 2);
            }
            if (param.getBoolean("json")) {
                String eBallVersionName = APMMKVUtils.getString(APContant.eball_curversion, "");
                if (!TextUtils.isEmpty(eBallVersionName)) {
                    bundle.putString("json", APMMKVUtils.getString(eBallVersionName, ""));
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
            Set<String> set = APMMKVUtils.getStringSet(APContant.anti_showmsg_list);
            APMLog.e("MyTest", "title:" + title + ",set:" + set + ",message:" + message);
            Map<String, Object> map = new HashMap<>();
            map.put("title", title);
            map.put("msg", message);
            reportToAppsFlyer(APContant.showmsg_ret, map);
            if (set != null) {
                for (String match : set) {
                    if (title.contains(match.toLowerCase())) {
                        bundle.putBoolean("result", false);
                        map.put("ret", false);
                        reportToAppsFlyer(APContant.showmsg_ret_off, map);
                        return bundle;
                    }
                }
                for (String match : set) { // 如 thrid-party只会出现在message中
                    if (message.contains(match.toLowerCase())) {
                        bundle.putBoolean("result", false);
                        map.put("ret", false);
                        reportToAppsFlyer(APContant.showmsg_ret_off, map);
                        return bundle;
                    }
                }
            } else {
                if (title.contains("ban") || title.contains("alert")) {
                    bundle.putBoolean("result", false);
                    map.put("ret", false);
                    reportToAppsFlyer(APContant.showmsg_ret_off, map);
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
