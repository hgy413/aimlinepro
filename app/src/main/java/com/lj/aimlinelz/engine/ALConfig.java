package com.lj.aimlinelz.engine;

import android.os.Bundle;
import android.text.TextUtils;

import com.aimline.pro.client.core.VirtualEngineCallback;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.lj.aimlinelz.utils.FBUtils.FBLOGIN_WEB;

public class ALConfig extends  VirtualEngineCallback.EmptyDelegate {
    private static final String TAG = "APConfig";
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
        if (method.equals("getPassPkgOrList")) {
            Bundle bundle = getPassPkgOrList(param);
            if (bundle != null) return bundle;
        }
        if (method.equals("savePadFrameData")) {
            savePadFrameData(param);
        }
        if (method.equals("queryFBLoginType")) {
            Bundle bundle = queryFBLoginType(param);
            if (bundle != null) return bundle;
        }
        return super.invokeFromAnyWhere(param);
    }

    private void savePadFrameData(Bundle param) {
        try {
            if (param.containsKey("rcFrame")) {
                String strFrame = param.getString("rcFrame");
                MMKVUtils.putString(Contants.pad_rcframe_localdata, strFrame);
                MLog.e("pad", "savePadFrameData:" + strFrame);
            }
        } catch (Exception e) {
            //
        }
    }

    private Bundle queryFBLoginType(Bundle param) {
        Bundle bundle = new Bundle();
        try {
            int type = (int) MMKVUtils.getInt(Contants.facebook_login_default_type, FBLOGIN_WEB);
            if (MMKVUtils.contains(Contants.facebooklogin_type)) {
                type = MMKVUtils.getInt(Contants.facebooklogin_type, FBLOGIN_WEB);
            }
            bundle.putInt(Contants.facebooklogin_type, type);
        } catch (Throwable e) {
            //
        }

        return bundle;
    }

    private Bundle getNoRecordCtrl(Bundle param) {
        Bundle bundle = new Bundle();
        try {
            bundle.putBoolean(Contants.vafullmode_lines, MMKVUtils.getBoolean(Contants.vafullmode_lines, false));
            bundle.putBoolean(Contants.lengthen_trackline, MMKVUtils.getBoolean(Contants.lengthen_trackline, false));
            bundle.putBoolean(Contants.bank_shot, MMKVUtils.getBoolean(Contants.bank_shot, false));
            bundle.putBoolean(Contants.three_lines, MMKVUtils.getBoolean(Contants.three_lines, false));
            bundle.putBoolean(Contants.four_lines, MMKVUtils.getBoolean(Contants.four_lines, false));
            String style = CustomUtils.getGuideLineStyle();
            if (style.equalsIgnoreCase(Contants.thin)) {
                bundle.putInt(Contants.guideline_style, 0); // bundle传int，不是mmkv
            } else if (style.equalsIgnoreCase(Contants.normal)) {
                bundle.putInt(Contants.guideline_style, 1);
            } else {
                bundle.putInt(Contants.guideline_style, 2);
            }
            if (param.getBoolean("json")) {
                String eBallVersionName = MMKVUtils.getString(Contants.eball_curversion, "");
                if (!TextUtils.isEmpty(eBallVersionName)) {
                    bundle.putString("json", MMKVUtils.getString(eBallVersionName, ""));
                }
            }
        } catch (Exception e) {
            //
        }
        return bundle;
    }

    private Bundle getPassPkgOrList(Bundle param) {
        Bundle bundle = new Bundle();
        try {
            bundle.putString(Contants.passpkg_or_list, MMKVUtils.getString(Contants.passpkg_or_list, ""));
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
            Set<String> set = MMKVUtils.getStringSet(Contants.anti_showmsg_list);
            MLog.e("MyTest", "title:" + title + ",set:" + set + ",message:" + message);
            Map<String, Object> map = new HashMap<>();
            map.put("title", title);
            map.put("msg", message);
            reportToAppsFlyer(Contants.showmsg_ret, map);
            if (set != null) {
                for (String match : set) {
                    if (title.contains(match.toLowerCase())) {
                        bundle.putBoolean("result", false);
                        map.put("ret", false);
                        reportToAppsFlyer(Contants.showmsg_ret_off, map);
                        return bundle;
                    }
                }
                for (String match : set) { // 如 thrid-party只会出现在message中
                    if (message.contains(match.toLowerCase())) {
                        bundle.putBoolean("result", false);
                        map.put("ret", false);
                        reportToAppsFlyer(Contants.showmsg_ret_off, map);
                        return bundle;
                    }
                }
            } else {
                if (title.contains("ban") || title.contains("alert")) {
                    bundle.putBoolean("result", false);
                    map.put("ret", false);
                    reportToAppsFlyer(Contants.showmsg_ret_off, map);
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
}
