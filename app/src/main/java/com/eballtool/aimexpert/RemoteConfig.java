package com.eballtool.aimexpert;

import android.util.Log;

import androidx.annotation.NonNull;

import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.eballtool.aimexpert.utils.MMKVUtils;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.eballtool.aimexpert.utils.Contant.premium_forcecheck;
import static com.eballtool.aimexpert.utils.Contant.premium_forcecheck_beforenum;
import static com.eballtool.aimexpert.utils.Contant.premium_subs_checkidlist;

public class RemoteConfig {
    private static final String TAG = "AIMRC";
    private static volatile RemoteConfig instance;
    private FirebaseRemoteConfig firebaseRemoteConfig;

    RemoteConfig() {
        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        long cacheTime = MMKVUtils.getLong(Contant.minimum_fetch_interval_in_seconds, TimeUnit.HOURS.toSeconds(1));
        if (BuildConfig.DEBUG) {
            cacheTime = 0;
        }
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(cacheTime)
                .build();
        firebaseRemoteConfig.setConfigSettingsAsync(configSettings);
        setDefault();
    }

    public static RemoteConfig getInstance() {
        if (instance == null) {
            synchronized (RemoteConfig.class) {
                if (instance == null) {
                    instance = new RemoteConfig();
                }
            }
        }
        return instance;
    }

    public void fetchFromRemote() { // 只调用一次
        firebaseRemoteConfig.fetchAndActivate().addOnCompleteListener(task -> {
            MainApp.getApp().getAppState().setRemoteLoad(true); // 无论成功或失败，只要远端返回即可
            if (task.isSuccessful()) {
                Log.e(TAG, "g-fb-s");
                MMKVUtils.putLong(Contant.minimum_fetch_interval_in_seconds, getLong(Contant.minimum_fetch_interval_in_seconds));
            } else {
                Log.e(TAG, "g-fb-f");
            }
            CustomUtils.tryForceCheckVip();
            MainApp.getApp().InitBilling();
        });
    }

    public long getLong(@NonNull String key) {
        return firebaseRemoteConfig.getLong(key);
    }

    public String getString(@NonNull String key) {
        return firebaseRemoteConfig.getString(key);
    }

    public boolean getBoolean(@NonNull String key) {
        return firebaseRemoteConfig.getBoolean(key);
    }

    public long getRewardValidPeriod() {
        return this.firebaseRemoteConfig.getLong(Contant.reward_valid_period);
    }

    public List<String> getCheckSubsList() {
        String strSubsList = firebaseRemoteConfig.getString(premium_subs_checkidlist);
        return Arrays.asList(strSubsList.split("/"));
    }

    public List<String> getAntiPkgOrList() {
        try {
            String strList = firebaseRemoteConfig.getString(Contant.antipkg_or_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<String> getGameBoostWhiteList() {
        try {
            String strList = firebaseRemoteConfig.getString(Contant.gameboost_white_app_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public String getSubsName(boolean isFromMain) {
        if (isFromMain) {
            return firebaseRemoteConfig.getString(Contant.premium_subs_id);
        } else {
            return firebaseRemoteConfig.getString(Contant.premium_game_subs_id);
        }
    }

    public String getRewardId(boolean isAdMob) {
        if (isAdMob) {
            if (BuildConfig.DEBUG) {
                return Contant.admob_test_reward_id;
            }
            return firebaseRemoteConfig.getString(Contant.reward_ad_id);
        } else {
            String id = firebaseRemoteConfig.getString(Contant.reward_adfb_id);
            if (BuildConfig.DEBUG) {
                return "VID_HD_9_16_39S_LINK#" + id;
            }
            return id;
        }
    }

    public String getSecondRewardId() {
        if (BuildConfig.DEBUG) {
            return Contant.admob_test_reward_id;
        }
        return firebaseRemoteConfig.getString(Contant.reward_ad_second_id);
    }

    public boolean isSupport3Line() {
        return firebaseRemoteConfig.getBoolean(Contant.switch_new_3line);
    }

    public boolean isSupportNotificationRestart() {
        return firebaseRemoteConfig.getBoolean(Contant.switch_notification_restart);
    }

    private void setDefault() {
        HashMap hashMap = new HashMap();

        hashMap.put(Contant.minimum_fetch_interval_in_seconds, 3600L); // 拉取配置的时间

        hashMap.put(Contant.ads_engine, Contant.AdMob);
        hashMap.put(Contant.reward_btn_text, MainApp.getApp().getString(R.string.ad_watch_a_video));
        hashMap.put(Contant.reward_valid_period, 900000L); // 900000/60000 = 15分钟
        hashMap.put(Contant.reward_invalid_remind_duration, 120000L);  // 最后2分钟弹toast提醒
        hashMap.put(Contant.support_reward_video, true);
        hashMap.put(Contant.reward_ad_quota, 4);
        hashMap.put(Contant.reward_ad_id, Contant.admob_reward_id);
        hashMap.put(Contant.reward_ad_second_id, Contant.admob_reward_second_id);
        hashMap.put(Contant.reward_adfb_id, Contant.adfb_reward_id);
        hashMap.put(Contant.reward_no_ad_progress, 30);

        hashMap.put(Contant.premium_button_text, MainApp.getApp().getString(R.string.premium_button_text));
        hashMap.put(Contant.premium_game_button_text, MainApp.getApp().getString(R.string.premium_game_button_text));
        hashMap.put(Contant.premium_description, MainApp.getApp().getString(R.string.premium_description));
        hashMap.put(Contant.premium_game_description, MainApp.getApp().getString(R.string.premium_game_description));
        hashMap.put(Contant.premium_subs_id, Contant.aimexpert_year);
        hashMap.put(Contant.premium_game_subs_id, Contant.aimexpert_month);

        // 强校验, 默认不开启
        hashMap.put(premium_forcecheck, false);
        hashMap.put(premium_forcecheck_beforenum, 1);

        // 新增永久vip
        hashMap.put(Contant.premium_onetime_text, MainApp.getApp().getString(R.string.onetime_premium_button_text));
        hashMap.put(Contant.premium_onetime_description, MainApp.getApp().getString(R.string.onetime_premium_description));
        hashMap.put(Contant.premium_onetime_id, Contant.aimexpert_onetime);

        hashMap.put(Contant.premium_subs_checkidlist, Contant.aimexpert_checkidlist);

        hashMap.put(Contant.premium_pay_type, 1); // 0为RBilling 1为R2Billing

        hashMap.put(Contant.line_width, 2);

        hashMap.put(Contant.enable_rewarded_user_vote, false);
        hashMap.put(Contant.overlay_guide_transparent, true);
        hashMap.put(Contant.overlay_guide_black_mask, true);

        hashMap.put(Contant.tip_title, MainApp.getApp().getString(R.string.tip_title));
        hashMap.put(Contant.tip_content, MainApp.getApp().getString(R.string.tip_content));
        hashMap.put(Contant.tip_btn_text, MainApp.getApp().getString(R.string.tip_btn_text));
        hashMap.put(Contant.tip_min_vcode, 0);
        hashMap.put(Contant.tip_max_vcode, 0xffffff);

        // 是否开启新三线绘制逻辑，默认开启
        hashMap.put(Contant.switch_new_3line, true);

        // channel检测
        hashMap.put(Contant.channel_ischeck, false);

        // 反包名检测
        hashMap.put(Contant.antipkg_ischeck, false);
        hashMap.put(Contant.antipkg_or_list, "com.lulu.lulubox/com.virtualbackup");
        hashMap.put(Contant.antipkg_tipformat, MainApp.getApp().getString(R.string.antipkg_tipformat));

        // va检测
        hashMap.put(Contant.antiva_ischeck, false);

        // gamebooster
        hashMap.put(Contant.gameboost_isenable, false);
        hashMap.put(Contant.gameboost_white_app_list, "com.google.android.gms/com.android.chrome/com.miniclip.eightballpool");

        firebaseRemoteConfig.setDefaults(hashMap);
    }
}
