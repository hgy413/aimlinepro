package com.hj.aimassist;

import android.util.Log;

import androidx.annotation.NonNull;

import com.gy.aimassist.BuildConfig;
import com.gy.aimassist.R;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMMKVUtils;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class AARemoteConfig {
    private static final String TAG = "AIMRC";
    private static volatile AARemoteConfig instance;
    private FirebaseRemoteConfig firebaseRemoteConfig;

    AARemoteConfig() {
        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        long cacheTime = AAMMKVUtils.getLong(AAContant.minimum_fetch_interval_in_seconds, TimeUnit.HOURS.toSeconds(1));
        if (BuildConfig.DEBUG) {
            cacheTime = 0;
        }
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(cacheTime)
                .build();
        firebaseRemoteConfig.setConfigSettingsAsync(configSettings);
        setDefault();
    }

    public static AARemoteConfig getInstance() {
        if (instance == null) {
            synchronized (AARemoteConfig.class) {
                if (instance == null) {
                    instance = new AARemoteConfig();
                }
            }
        }
        return instance;
    }

    public void fetchFromRemote() { // 只调用一次
        firebaseRemoteConfig.fetchAndActivate().addOnCompleteListener(task -> {
            AAMainApp.getApp().getAppState().setRemoteLoad(true); // 无论成功或失败，只要远端返回即可
            if (task.isSuccessful()) {
                Log.e(TAG, "g-fb-s");
                AAMMKVUtils.putLong(AAContant.minimum_fetch_interval_in_seconds, getLong(AAContant.minimum_fetch_interval_in_seconds));
            } else {
                Log.e(TAG, "g-fb-f");
            }
            AACustomUtils.tryForceCheckVip();
            AAMainApp.getApp().InitBilling();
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
        return this.firebaseRemoteConfig.getLong(AAContant.reward_valid_period);
    }

    public List<String> getCheckSubsList() {
        String strSubsList = firebaseRemoteConfig.getString(AAContant.premium_subs_checkidlist);
        return Arrays.asList(strSubsList.split("/"));
    }

    public List<String> getAntiPkgOrList() {
        try {
            String strList = firebaseRemoteConfig.getString(AAContant.antipkg_or_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<String> getGameBoostWhiteList() {
        try {
            String strList = firebaseRemoteConfig.getString(AAContant.gameboost_white_app_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public String getSubsName(boolean isFromMain) {
        if (isFromMain) {
            return firebaseRemoteConfig.getString(AAContant.premium_subs_id);
        } else {
            return firebaseRemoteConfig.getString(AAContant.premium_game_subs_id);
        }
    }

    public String getRewardId(boolean isAdMob) {
        if (BuildConfig.DEBUG) {
            return AAContant.admob_test_reward_id;
        }
        return firebaseRemoteConfig.getString(AAContant.reward_ad_id);
    }

    public String getSecondRewardId() {
        if (BuildConfig.DEBUG) {
            return AAContant.admob_test_reward_id;
        }
        return firebaseRemoteConfig.getString(AAContant.reward_ad_second_id);
    }

    public boolean isSupport3Line() {
        return firebaseRemoteConfig.getBoolean(AAContant.switch_new_3line);
    }

    public boolean isSupportNotificationRestart() {
        return firebaseRemoteConfig.getBoolean(AAContant.switch_notification_restart);
    }

    private void setDefault() {
        HashMap hashMap = new HashMap();

        hashMap.put(AAContant.minimum_fetch_interval_in_seconds, 3600L); // 拉取配置的时间

        hashMap.put(AAContant.ads_engine, AAContant.AdMob);
        hashMap.put(AAContant.reward_btn_text, AAMainApp.getApp().getString(R.string.ad_watch_a_video));
        hashMap.put(AAContant.reward_valid_period, 900000L); // 900000/60000 = 15分钟
        hashMap.put(AAContant.reward_invalid_remind_duration, 120000L);  // 最后2分钟弹toast提醒
        hashMap.put(AAContant.support_reward_video, true);
        hashMap.put(AAContant.reward_ad_quota, 4);
        hashMap.put(AAContant.reward_ad_id, AAContant.admob_reward_id);
        hashMap.put(AAContant.reward_ad_second_id, AAContant.admob_reward_second_id);
        hashMap.put(AAContant.reward_no_ad_progress, 30);

        hashMap.put(AAContant.premium_button_text, AAMainApp.getApp().getString(R.string.premium_button_text));
        hashMap.put(AAContant.premium_game_button_text, AAMainApp.getApp().getString(R.string.premium_game_button_text));
        hashMap.put(AAContant.premium_description, AAMainApp.getApp().getString(R.string.premium_description));
        hashMap.put(AAContant.premium_game_description, AAMainApp.getApp().getString(R.string.premium_game_description));
        hashMap.put(AAContant.premium_subs_id, AAContant.aimassist_year);
        hashMap.put(AAContant.premium_game_subs_id, AAContant.aimassist_month);

        // 强校验, 默认不开启
        hashMap.put(AAContant.premium_forcecheck, false);
        hashMap.put(AAContant.premium_forcecheck_beforenum, 1);

        // 新增永久vip
        hashMap.put(AAContant.premium_onetime_text, AAMainApp.getApp().getString(R.string.onetime_premium_button_text));
        hashMap.put(AAContant.premium_onetime_description, AAMainApp.getApp().getString(R.string.onetime_premium_description));
        hashMap.put(AAContant.premium_onetime_id, AAContant.aimassist_onetime);

        hashMap.put(AAContant.premium_subs_checkidlist, AAContant.aimassist_checkidlist);

        hashMap.put(AAContant.line_width, 2);

        hashMap.put(AAContant.enable_rewarded_user_vote, false);
        hashMap.put(AAContant.overlay_guide_transparent, true);
        hashMap.put(AAContant.overlay_guide_black_mask, true);

        hashMap.put(AAContant.tip_title, AAMainApp.getApp().getString(R.string.tip_title));
        hashMap.put(AAContant.tip_content, AAMainApp.getApp().getString(R.string.tip_content));
        hashMap.put(AAContant.tip_btn_text, AAMainApp.getApp().getString(R.string.tip_btn_text));
        hashMap.put(AAContant.tip_min_vcode, 0);
        hashMap.put(AAContant.tip_max_vcode, 0xffffff);

        // 是否开启新三线绘制逻辑，默认开启
        hashMap.put(AAContant.switch_new_3line, true);

        // 反包名检测
        hashMap.put(AAContant.antipkg_ischeck, false);
        hashMap.put(AAContant.antipkg_or_list, "com.lulu.lulubox/com.virtualbackup");
        hashMap.put(AAContant.antipkg_tipformat, AAMainApp.getApp().getString(R.string.antipkg_tipformat));

        // va检测
        hashMap.put(AAContant.antiva_ischeck, false);

        // gamebooster
        hashMap.put(AAContant.gameboost_isenable, true);
        hashMap.put(AAContant.gameboost_white_app_list, "com.google.android.gms/com.android.chrome/com.miniclip.eightballpool");


        hashMap.put(AAContant.gamestart_type, 1); // 1 正常启动 2.其他 弹框提示，退出
        hashMap.put(AAContant.gamestart_exit_title, AAMainApp.getApp().getString(R.string.gamestart_exit_title));
        hashMap.put(AAContant.gamestart_exit_content, AAMainApp.getApp().getString(R.string.gamestart_exit_content));
        hashMap.put(AAContant.gamestart_exit_btn_text, AAMainApp.getApp().getString(R.string.gamestart_exit_btn_text));
        hashMap.put(AAContant.gamestart_min_vcode, 0);
        hashMap.put(AAContant.gamestart_max_vcode, 0xffffff);

        firebaseRemoteConfig.setDefaults(hashMap);
    }
}
