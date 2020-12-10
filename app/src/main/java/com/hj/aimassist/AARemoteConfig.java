package com.hj.aimassist;

import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.gy.aimassist.BuildConfig;
import com.gy.aimassist.R;
import com.hj.aimassist.data.AADataBase;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMMKVUtils;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;

import java.net.URL;
import java.net.URLConnection;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class AARemoteConfig {
    private static final String TAG = "AARC";
    private static volatile AARemoteConfig instance;
    private FirebaseRemoteConfig firebaseRemoteConfig;
    public long mInitNetTime = 0;
    private boolean mIsTryVip = false;
    public boolean isInitNetTime = false;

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
            if (AAMainApp.getApp().isMainApp()) {
                AACustomUtils.tryForceCheckVip();
                initTryVip(); // 尝试初始化一次，但这时网络时间可能没有获取到
                AAMainApp.getApp().InitBilling();
            } else {
                AAMainApp.getApp().setVipState(true);// 强制设置vip为true
                AADataBase.getInstance().init(); // rp在远程配置拉取成功后，开始初始化
            }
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
        initNetTime();
        HashMap hashMap = new HashMap();

        hashMap.put(AAContant.minimum_fetch_interval_in_seconds, 3600L); // 拉取配置的时间

        hashMap.put(AAContant.ads_engine, AAContant.AdMob);
        hashMap.put(AAContant.reward_btn_text, AAMainApp.getApp().getString(R.string.ad_watch_a_video));
        hashMap.put(AAContant.reward_valid_period, 900000L); // 900000/60000 = 15分钟
        hashMap.put(AAContant.reward_invalid_remind_duration, 120000L);  // 最后2分钟弹toast提醒
        hashMap.put(AAContant.support_reward_video, false);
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
        hashMap.put(AAContant.antipkg_or_list, "com.forkliu.aimmaster/info.loveai.luckycat.eightball");
        hashMap.put(AAContant.antipkg_tipformat, AAMainApp.getApp().getString(R.string.antipkg_tipformat));

        // va检测
        hashMap.put(AAContant.antiva_ischeck, false);

        // gamebooster
        hashMap.put(AAContant.gameboost_isenable, true);
        hashMap.put(AAContant.gameboost_white_app_list, "com.google.android.gms/com.android.chrome/com.miniclip.eightballpool");

        // 三条提示语+一长条提示语
        hashMap.put(AAContant.remote_premium_safe, AAMainApp.getApp().getString(R.string.premium_safe));
        hashMap.put(AAContant.remote_premium_auto_lengthen, AAMainApp.getApp().getString(R.string.premium_auto_lengthen));
        hashMap.put(AAContant.remote_premium_bank_shot, AAMainApp.getApp().getString(R.string.premium_bank_shot));
        hashMap.put(AAContant.remote_tips, AAMainApp.getApp().getString(R.string.remote_tips));

        hashMap.put(AAContant.rp_remote_premium_safe, AAMainApp.getApp().getString(R.string.premium_safe));
        hashMap.put(AAContant.rp_remote_premium_auto_lengthen, AAMainApp.getApp().getString(R.string.premium_auto_lengthen));
        hashMap.put(AAContant.rp_remote_premium_bank_shot, AAMainApp.getApp().getString(R.string.premium_bank_shot));
        hashMap.put(AAContant.rp_remote_tips, AAMainApp.getApp().getString(R.string.rp_remote_tips));

        // va启动
        hashMap.put(AAContant.gamestart_type, 1); // 0 正常启动 1 va启动 其他 弹框提示，退出
        hashMap.put(AAContant.gamestart_exit_title, AAMainApp.getApp().getString(R.string.gamestart_exit_title));
        hashMap.put(AAContant.gamestart_exit_content, AAMainApp.getApp().getString(R.string.gamestart_exit_content));
        hashMap.put(AAContant.gamestart_exit_btn_text, AAMainApp.getApp().getString(R.string.gamestart_exit_btn_text));
        hashMap.put(AAContant.gamestart_min_vcode, 0);
        hashMap.put(AAContant.gamestart_max_vcode, 0xffffff);

        // 启动提示
        hashMap.put(AAContant.gamestart_choose_isenable, true);
        hashMap.put(AAContant.startchoose_title, AAMainApp.getApp().getString(R.string.startchoose_title));
        hashMap.put(AAContant.startchoose_content, AAMainApp.getApp().getString(R.string.startchoose_content));
        hashMap.put(AAContant.startchoose_outbtn, AAMainApp.getApp().getString(R.string.startchoose_outbtn));
        hashMap.put(AAContant.startchoose_inbtn, AAMainApp.getApp().getString(R.string.startchoose_inbtn));
        hashMap.put(AAContant.startchoose_cbx, AAMainApp.getApp().getString(R.string.startchoose_cbx));

        // try vip
        hashMap.put(AAContant.main_marquee_text, AAMainApp.getApp().getString(R.string.premium_feature));
        hashMap.put(AAContant.tryvip_marquee_text, AAMainApp.getApp().getString(R.string.premium_feature));
        hashMap.put(AAContant.tryvip_timestart, "2020-01-01-00:00:00");
        hashMap.put(AAContant.tryvip_timeduration, "10");

        // full mode
        hashMap.put(AAContant.vafullmode_isenable, false); // 主包默认不开启

        // 随机包
        hashMap.put(AAContant.rp_vafullmode_isenable, true); // 随机包默认开启
        hashMap.put(AAContant.rp_giftbox_isenable, false);// 默认不开启，由后台开启
        hashMap.put(AAContant.rp_giftbox_content, AAMainApp.getApp().getString(R.string.rp_giftbox_content));
        hashMap.put(AAContant.rp_maxcount, 5);
        hashMap.put(AAContant.rp_check_datebase_isenable, true);
        hashMap.put(AAContant.rp_check_time_net_isenable, true);
        hashMap.put(AAContant.rp_mainapp_pkgname, "com.gy.aimassist");
        hashMap.put(AAContant.rp_expired_period, 5760); // 默认为4天有效期

        hashMap.put(AAContant.rp_tip_title, AAMainApp.getApp().getString(R.string.rp_tip_title));
        hashMap.put(AAContant.rp_tip_content, AAMainApp.getApp().getString(R.string.rp_tip_content));
        hashMap.put(AAContant.rp_tip_btn_text, AAMainApp.getApp().getString(R.string.rp_tip_btn_text));
        hashMap.put(AAContant.rp_tip_min_vcode, 0);
        hashMap.put(AAContant.rp_tip_max_vcode, 0xffffff);

        firebaseRemoteConfig.setDefaults(hashMap);
    }

    public boolean isTryVip() {
        return getBoolean(AAContant.tryvip_isenable) && mIsTryVip;
    }

    private void initTryVip() {
        if (!AAMainApp.getApp().isMainApp()) {
            return;
        }
        mIsTryVip = false;
        if (getBoolean(AAContant.tryvip_isenable) && mInitNetTime != 0) {
            String timestart = getString(AAContant.tryvip_timestart);
            long timeduration = getLong(AAContant.tryvip_timeduration); // 单位为min， 方便配置
            if (TextUtils.isEmpty(timestart) || timeduration <= 0 || mInitNetTime == 0) {
                //
            } else {
                try {
                    long validStartTime = AACustomUtils.convertBJTime(timestart) / 1000;
                    long currTime = mInitNetTime / 1000;
                    Log.e(TAG, "parseTime:" + validStartTime + " currTime:" + currTime);
                    if (currTime >= validStartTime && currTime <= validStartTime + timeduration * 60) {
                        mIsTryVip = true;
                    }
                } catch (Throwable e) {
                    //
                }
            }
        }
        Log.e(TAG, "g-fb-try:" + mIsTryVip);
    }

    private void initNetTime() {
        new Thread(() -> {
            try {
                if (mInitNetTime == 0) {
                    URL url = new URL("https://www.bing.com");
                    URLConnection urlConnection = url.openConnection();
                    urlConnection.connect();
                    mInitNetTime = urlConnection.getDate();
                    Date date = new Date(urlConnection.getDate());
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss", Locale.CHINA);
                    String dateString = dateFormat.format(date);
                    Log.e(TAG, dateString);
                    isInitNetTime = true;
                    initTryVip();
                }
            } catch (Throwable e) {
                isInitNetTime = true;
                Log.e(TAG, e.toString());
            }
        }).start();
    }
}
