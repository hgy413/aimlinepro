package com.lj.aimlinepro;

import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.lj.aimlinepro.BuildConfig;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.data.APDataBase;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APMMKVUtils;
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

public class APRemoteConfig {
    private static final String TAG = "AARC";
    private static volatile APRemoteConfig instance;
    private FirebaseRemoteConfig firebaseRemoteConfig;
    public long mInitNetTime = 0;
    private boolean mIsTryVip = false;
    public boolean isInitNetTime = false;

    APRemoteConfig() {
        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        long cacheTime = APMMKVUtils.getLong(APContant.minimum_fetch_interval_in_seconds, TimeUnit.HOURS.toSeconds(1));
        if (BuildConfig.DEBUG) {
            cacheTime = 0;
        }
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(cacheTime)
                .build();
        firebaseRemoteConfig.setConfigSettingsAsync(configSettings);
        setDefault();
    }

    public static APRemoteConfig getInstance() {
        if (instance == null) {
            synchronized (APRemoteConfig.class) {
                if (instance == null) {
                    instance = new APRemoteConfig();
                }
            }
        }
        return instance;
    }

    public void fetchFromRemote() { // 只调用一次
        firebaseRemoteConfig.fetchAndActivate().addOnCompleteListener(task -> {
            APMainApp.getApp().getAppState().setRemoteLoad(true); // 无论成功或失败，只要远端返回即可
            if (task.isSuccessful()) {
                Log.e(TAG, "g-fb-s");
                APMMKVUtils.putLong(APContant.minimum_fetch_interval_in_seconds, getLong(APContant.minimum_fetch_interval_in_seconds));
            } else {
                Log.e(TAG, "g-fb-f");
            }
            if (APMainApp.getApp().isMainApp()) {
                APCustomUtils.tryForceCheckVip();
                initTryVip(); // 尝试初始化一次，但这时网络时间可能没有获取到
                APMainApp.getApp().InitBilling();
            } else {
                APMainApp.getApp().setVipState(true);// 强制设置vip为true
                APDataBase.getInstance().init(); // rp在远程配置拉取成功后，开始初始化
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

    public List<String> getCheckSubsList() {
        String strSubsList = firebaseRemoteConfig.getString(APContant.premium_subs_checkidlist);
        return Arrays.asList(strSubsList.split("/"));
    }

    public List<String> getAntiPkgOrList() {
        try {
            String strList = firebaseRemoteConfig.getString(APContant.antipkg_or_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<String> getAntiCountryList() {
        try {
            String strList = firebaseRemoteConfig.getString(APContant.anti_country_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<String> getAntiOrderList() {
        try {
            String strList = firebaseRemoteConfig.getString(APContant.anti_order_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<String> getGameBoostWhiteList() {
        try {
            String strList = firebaseRemoteConfig.getString(APContant.gameboost_white_app_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public String getSubsName(boolean isFromMain) {
        if (isFromMain) {
            return firebaseRemoteConfig.getString(APContant.premium_subs_id);
        } else {
            return firebaseRemoteConfig.getString(APContant.premium_game_subs_id);
        }
    }

    public boolean isSupport3Line() {
        return firebaseRemoteConfig.getBoolean(APContant.switch_new_3line);
    }

    public boolean isSupportNotificationRestart() {
        return firebaseRemoteConfig.getBoolean(APContant.switch_notification_restart);
    }

    private void setDefault() {
        initNetTime();
        HashMap hashMap = new HashMap();

        hashMap.put(APContant.minimum_fetch_interval_in_seconds, 3600L); // 拉取配置的时间

        hashMap.put(APContant.premium_button_text, APMainApp.getApp().getString(R.string.premium_button_text));
        hashMap.put(APContant.premium_game_button_text, APMainApp.getApp().getString(R.string.premium_game_button_text));
        hashMap.put(APContant.premium_description, APMainApp.getApp().getString(R.string.premium_description));
        hashMap.put(APContant.premium_game_description, APMainApp.getApp().getString(R.string.premium_game_description));
        hashMap.put(APContant.premium_subs_id, APContant.aimassist_year);
        hashMap.put(APContant.premium_game_subs_id, APContant.aimassist_month);

        // 强校验, 默认不开启
        hashMap.put(APContant.premium_forcecheck, false);
        hashMap.put(APContant.premium_forcecheck_beforenum, 1);

        // 新增永久vip
        hashMap.put(APContant.premium_onetime_text, APMainApp.getApp().getString(R.string.onetime_premium_button_text));
        hashMap.put(APContant.premium_onetime_description, APMainApp.getApp().getString(R.string.onetime_premium_description));
        hashMap.put(APContant.premium_onetime_id, APContant.aimassist_onetime);

        hashMap.put(APContant.premium_subs_checkidlist, APContant.aimassist_checkidlist);

        hashMap.put(APContant.line_width, 2);

        hashMap.put(APContant.enable_rewarded_user_vote, false);
        hashMap.put(APContant.overlay_guide_transparent, true);
        hashMap.put(APContant.overlay_guide_black_mask, true);

        hashMap.put(APContant.tip_title, APMainApp.getApp().getString(R.string.tip_title));
        hashMap.put(APContant.tip_content, APMainApp.getApp().getString(R.string.tip_content));
        hashMap.put(APContant.tip_btn_text, APMainApp.getApp().getString(R.string.tip_btn_text));
        hashMap.put(APContant.tip_min_vcode, 0);
        hashMap.put(APContant.tip_max_vcode, 0xffffff);

        // 是否开启新三线绘制逻辑，默认开启
        hashMap.put(APContant.switch_new_3line, true);

        // 反包名检测
        hashMap.put(APContant.antipkg_ischeck, false);
        hashMap.put(APContant.antipkg_or_list, "com.forkliu.aimmaster/info.loveai.luckycat.eightball");
        hashMap.put(APContant.antipkg_tipformat, APMainApp.getApp().getString(R.string.antipkg_tipformat));

        // va检测
        hashMap.put(APContant.antiva_ischeck, false);

        // 反order检测
        hashMap.put(APContant.anti_order_list, "");
        hashMap.put(APContant.anti_country_list, "");

        // gamebooster
        hashMap.put(APContant.gameboost_isenable, true);
        hashMap.put(APContant.gameboost_white_app_list, "com.google.android.gms/com.android.chrome/com.miniclip.eightballpool");

        // 三条提示语+一长条提示语
        hashMap.put(APContant.remote_premium_safe, APMainApp.getApp().getString(R.string.premium_safe));
        hashMap.put(APContant.remote_premium_auto_lengthen, APMainApp.getApp().getString(R.string.premium_auto_lengthen));
        hashMap.put(APContant.remote_premium_bank_shot, APMainApp.getApp().getString(R.string.premium_bank_shot));
        hashMap.put(APContant.remote_tips, APMainApp.getApp().getString(R.string.remote_tips));

        hashMap.put(APContant.rp_remote_premium_safe, APMainApp.getApp().getString(R.string.premium_safe));
        hashMap.put(APContant.rp_remote_premium_auto_lengthen, APMainApp.getApp().getString(R.string.premium_auto_lengthen));
        hashMap.put(APContant.rp_remote_premium_bank_shot, APMainApp.getApp().getString(R.string.premium_bank_shot));
        hashMap.put(APContant.rp_remote_tips, APMainApp.getApp().getString(R.string.rp_remote_tips));

        // va启动
        hashMap.put(APContant.gamestart_type, 1); // 0 正常启动 1 va启动 其他 弹框提示，退出
        hashMap.put(APContant.gamestart_exit_title, APMainApp.getApp().getString(R.string.gamestart_exit_title));
        hashMap.put(APContant.gamestart_exit_content, APMainApp.getApp().getString(R.string.gamestart_exit_content));
        hashMap.put(APContant.gamestart_exit_btn_text, APMainApp.getApp().getString(R.string.gamestart_exit_btn_text));
        hashMap.put(APContant.gamestart_min_vcode, 0);
        hashMap.put(APContant.gamestart_max_vcode, 0xffffff);

        // 启动提示
        hashMap.put(APContant.gamestart_choose_isenable, true);
        hashMap.put(APContant.startchoose_title, APMainApp.getApp().getString(R.string.startchoose_title));
        hashMap.put(APContant.startchoose_content, APMainApp.getApp().getString(R.string.startchoose_content));
        hashMap.put(APContant.startchoose_outbtn, APMainApp.getApp().getString(R.string.startchoose_outbtn));
        hashMap.put(APContant.startchoose_inbtn, APMainApp.getApp().getString(R.string.startchoose_inbtn));
        hashMap.put(APContant.startchoose_cbx, APMainApp.getApp().getString(R.string.startchoose_cbx));

        // try vip
        hashMap.put(APContant.main_marquee_text, APMainApp.getApp().getString(R.string.premium_feature));
        hashMap.put(APContant.tryvip_marquee_text, APMainApp.getApp().getString(R.string.premium_feature));
        hashMap.put(APContant.tryvip_timestart, "2020-01-01-00:00:00");
        hashMap.put(APContant.tryvip_timeduration, "10");

        // full mode
        hashMap.put(APContant.vafullmode_isenable, false); // 主包默认不开启

        // 随机包
        hashMap.put(APContant.rp_vafullmode_isenable, true); // 随机包默认开启
        hashMap.put(APContant.rp_giftbox_isenable, false);// 默认不开启，由后台开启
        hashMap.put(APContant.rp_giftbox_content, APMainApp.getApp().getString(R.string.rp_giftbox_content));
        hashMap.put(APContant.rp_maxcount, 5);
        hashMap.put(APContant.rp_check_datebase_isenable, true);
        hashMap.put(APContant.rp_check_time_net_isenable, true);
        hashMap.put(APContant.rp_mainapp_pkgname, "com.lj.aimlinepro");
        hashMap.put(APContant.rp_expired_period, 5760); // 默认为4天有效期

        hashMap.put(APContant.rp_tip_title, APMainApp.getApp().getString(R.string.rp_tip_title));
        hashMap.put(APContant.rp_tip_content, APMainApp.getApp().getString(R.string.rp_tip_content));
        hashMap.put(APContant.rp_tip_btn_text, APMainApp.getApp().getString(R.string.rp_tip_btn_text));
        hashMap.put(APContant.rp_tip_min_vcode, 0);
        hashMap.put(APContant.rp_tip_max_vcode, 0xffffff);

        // officeline
        //hashMap.put(APContant.proxy_pkgname, "com.guide.ballline");
        hashMap.put(APContant.proxy_pkgname, "com.guide.ballline");
        hashMap.put(APContant.proxy_clsname, "com.custom.PayActivity");
        hashMap.put(APContant.proxy_install_tips, APMainApp.getApp().getString(R.string.proxy_install_tips));

        firebaseRemoteConfig.setDefaults(hashMap);
    }

    public boolean isTryVip() {
        return getBoolean(APContant.tryvip_isenable) && mIsTryVip;
    }

    private void initTryVip() {
        if (!APMainApp.getApp().isMainApp()) {
            return;
        }
        mIsTryVip = false;
        if (getBoolean(APContant.tryvip_isenable) && mInitNetTime != 0) {
            String timestart = getString(APContant.tryvip_timestart);
            long timeduration = getLong(APContant.tryvip_timeduration); // 单位为min， 方便配置
            if (TextUtils.isEmpty(timestart) || timeduration <= 0 || mInitNetTime == 0) {
                //
            } else {
                try {
                    long validStartTime = APCustomUtils.convertBJTime(timestart) / 1000;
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
