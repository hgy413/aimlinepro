package com.lj.aimlinelz;

import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MMKVUtils;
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

public class RemoteConfig {
    private static final String TAG = "AARC";
    private static volatile RemoteConfig instance;
    private FirebaseRemoteConfig firebaseRemoteConfig;
    public long mInitNetTime = 0;
    private boolean mIsTryVip = false;
    public boolean isInitNetTime = false;

    RemoteConfig() {
        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        long cacheTime = MMKVUtils.getLong(Contants.minimum_fetch_interval_in_seconds, TimeUnit.HOURS.toSeconds(1));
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
                MMKVUtils.putLong(Contants.minimum_fetch_interval_in_seconds, getLong(Contants.minimum_fetch_interval_in_seconds));
            } else {
                Log.e(TAG, "g-fb-f");
            }
            if (MainApp.getApp().isMainApp()) {
                CustomUtils.tryForceCheckVip();
                initTryVip(); // 尝试初始化一次，但这时网络时间可能没有获取到
                if (MainApp.getApp().mMainActivity != null) {
                    MainApp.getApp().InitBilling();
                } else {
                    MainApp.getApp().mIsNeedBillInit = true;
                }
            } else {
                MainApp.getApp().setVipState(true);// 强制设置vip为true
                ALDataBase.getInstance().init(); // rp在远程配置拉取成功后，开始初始化
            }
            try {
                MMKVUtils.putString(Contants.passpkg_or_list, getString(Contants.passpkg_or_list));
            } catch (Throwable e) {
                //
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

    public List<String> getAntiPkgOrList() {
        try {
            String strList = firebaseRemoteConfig.getString(Contants.antipkg_or_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<String> getAntiCountryList() {
        try {
            String strList = firebaseRemoteConfig.getString(Contants.anti_country_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<String> getAntiOrderList() {
        try {
            String strList = firebaseRemoteConfig.getString(Contants.anti_order_list);
            return Arrays.asList(strList.split("/"));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public String getSubsName(boolean isFromMain) {
        if (isFromMain) {
            return firebaseRemoteConfig.getString(Contants.premium_subs_id);
        } else {
            return firebaseRemoteConfig.getString(Contants.premium_game_subs_id);
        }
    }

    public boolean isSupport3Line() {
        return firebaseRemoteConfig.getBoolean(Contants.switch_new_3line);
    }

    public boolean isSupportNotificationRestart() {
        return firebaseRemoteConfig.getBoolean(Contants.switch_notification_restart);
    }

    private void setDefault() {
        initNetTime();
        HashMap hashMap = new HashMap();

        hashMap.put(Contants.minimum_fetch_interval_in_seconds, 3600L); // 拉取配置的时间

        hashMap.put(Contants.premium_button_text, MainApp.getApp().getString(R.string.premium_button_text));
        hashMap.put(Contants.premium_game_button_text, MainApp.getApp().getString(R.string.premium_game_button_text));
        hashMap.put(Contants.premium_description, MainApp.getApp().getString(R.string.premium_description));
        hashMap.put(Contants.premium_game_description, MainApp.getApp().getString(R.string.premium_game_description));
        hashMap.put(Contants.premium_subs_id, Contants.aimlinely_year_up1);
        hashMap.put(Contants.premium_game_subs_id, Contants.aimlinely_month_up1);

        // 新增永久vip
        hashMap.put(Contants.premium_onetime_text, MainApp.getApp().getString(R.string.onetime_premium_button_text));
        hashMap.put(Contants.premium_onetime_description, MainApp.getApp().getString(R.string.onetime_premium_description));
        hashMap.put(Contants.premium_onetime_id, Contants.aimlinely_onetime);

        hashMap.put(Contants.line_width, 2);

        hashMap.put(Contants.tip_title, MainApp.getApp().getString(R.string.tip_title));
        hashMap.put(Contants.tip_content, MainApp.getApp().getString(R.string.tip_content));
        hashMap.put(Contants.tip_btn_text, MainApp.getApp().getString(R.string.tip_btn_text));
        hashMap.put(Contants.tip_min_vcode, 0);
        hashMap.put(Contants.tip_max_vcode, 0xffffff);

        // 是否开启新三线绘制逻辑，默认开启
        hashMap.put(Contants.switch_new_3line, true);

        // 反包名检测
        hashMap.put(Contants.antipkg_ischeck, false);
        hashMap.put(Contants.antipkg_or_list, "com.thuanpq.ballpooltool/com.ballpooltool/com.nadis.iModGame/droidudes.eightballfree/com.devm.eightballpooltool/com.xmodgame/com.gmail.heagoo.appdm/com.skype.ralder/com.appcih/com.gam.kil.ler/eu.chainfire.supersu/com.koushikdutta.superuser/eu.chainfire.supersu.pro/com.gorserapp.superuser/com.mueskor.superuser.su/com.noshufou.android.su.elite/org.masteraxe.superuser/com.bitcubate.android.su.installer/com.reetkam.gg/com.igogoes.workers/com.guardian.chenll.game/es.numget.gguardian17/com.lulu.lulubox/com.ghostapps.guidelinetool/com.miniclip.eightballpoolkcauto/com.eballtool.aimexpert/info.loveai.luckycat.eightball/com.ssystudio.aimmaster/com.forkliu.aimmaster/com.aimtool.eightballpool/com.aimtoolstudio.aimtool/com.aimingstudio.aimingmaster/com.gy.assistpro");
        hashMap.put(Contants.passpkg_or_list, "com.guide.ballline/com.gy.aimassist/com.gy.aimassistpro/com.lj.aimlinepro/com.asst.hidepro");
        hashMap.put(Contants.antipkg_tipformat, MainApp.getApp().getString(R.string.antipkg_tipformat));

        // va检测
        hashMap.put(Contants.antiva_ischeck, false);

        // 反order检测
        hashMap.put(Contants.anti_order_list, "");
        hashMap.put(Contants.anti_country_list, "");

        // 三条提示语+一长条提示语
        hashMap.put(Contants.remote_premium_safe, MainApp.getApp().getString(R.string.premium_safe));
        hashMap.put(Contants.remote_premium_auto_lengthen, MainApp.getApp().getString(R.string.premium_auto_lengthen));
        hashMap.put(Contants.remote_premium_bank_shot, MainApp.getApp().getString(R.string.premium_bank_shot));
        hashMap.put(Contants.remote_tips, MainApp.getApp().getString(R.string.remote_tips));

        hashMap.put(Contants.rp_remote_premium_safe, MainApp.getApp().getString(R.string.premium_safe));
        hashMap.put(Contants.rp_remote_premium_auto_lengthen, MainApp.getApp().getString(R.string.premium_auto_lengthen));
        hashMap.put(Contants.rp_remote_premium_bank_shot, MainApp.getApp().getString(R.string.premium_bank_shot));
        hashMap.put(Contants.rp_remote_tips, MainApp.getApp().getString(R.string.rp_remote_tips));

        // va启动
        hashMap.put(Contants.gamestart_type, 1); // 0 正常启动 1 va启动 其他 弹框提示，退出
        hashMap.put(Contants.gamestart_exit_title, MainApp.getApp().getString(R.string.gamestart_exit_title));
        hashMap.put(Contants.gamestart_exit_content, MainApp.getApp().getString(R.string.gamestart_exit_content));
        hashMap.put(Contants.gamestart_exit_btn_text, MainApp.getApp().getString(R.string.gamestart_exit_btn_text));
        hashMap.put(Contants.gamestart_min_vcode, 0);
        hashMap.put(Contants.gamestart_max_vcode, 0xffffff);

        // 启动提示
        hashMap.put(Contants.gamestart_choose_isenable, true);
        hashMap.put(Contants.startchoose_title, MainApp.getApp().getString(R.string.startchoose_title));
        hashMap.put(Contants.startchoose_content, MainApp.getApp().getString(R.string.startchoose_content));
        hashMap.put(Contants.startchoose_outbtn, MainApp.getApp().getString(R.string.startchoose_outbtn));
        hashMap.put(Contants.startchoose_inbtn, MainApp.getApp().getString(R.string.startchoose_inbtn));
        hashMap.put(Contants.startchoose_cbx, MainApp.getApp().getString(R.string.startchoose_cbx));

        // try vip
        hashMap.put(Contants.main_marquee_text, MainApp.getApp().getString(R.string.premium_feature));
        hashMap.put(Contants.tryvip_marquee_text, MainApp.getApp().getString(R.string.premium_feature));
        hashMap.put(Contants.tryvip_timestart, "2020-01-01-00:00:00");
        hashMap.put(Contants.tryvip_timeduration, "10");

        // full mode
        hashMap.put(Contants.vafullmode_isenable, false); // 主包默认不开启

        // 随机包
        hashMap.put(Contants.rp_vafullmode_isenable, true); // 随机包默认开启
        hashMap.put(Contants.rp_giftbox_isenable, false);// 默认不开启，由后台开启
        hashMap.put(Contants.rp_giftcode_auto_isenable, false);// 默认不开启，由后台开启
        hashMap.put(Contants.rp_giftcode_all_auto_isenable, false); // 默认不开启，由后台开启
        hashMap.put(Contants.rp_vstart_giftcode_isenable, false);// 默认开启
        hashMap.put(Contants.rp_giftbox_content, MainApp.getApp().getString(R.string.rp_giftbox_content));
        hashMap.put(Contants.rp_check_datebase_isenable, true);
        hashMap.put(Contants.rp_check_time_net_isenable, true);
        hashMap.put(Contants.rp_mainapp_pkgname, "com.lj.aimlinepro");
        hashMap.put(Contants.rp_expired_period, 5760); // 默认为4天有效期

        hashMap.put(Contants.rp_tip_title, MainApp.getApp().getString(R.string.rp_tip_title));
        hashMap.put(Contants.rp_tip_content, MainApp.getApp().getString(R.string.rp_tip_content));
        hashMap.put(Contants.rp_tip_btn_text, MainApp.getApp().getString(R.string.rp_tip_btn_text));
        hashMap.put(Contants.rp_tip_min_vcode, 0);
        hashMap.put(Contants.rp_tip_max_vcode, 0xffffff);

        // officeline
        hashMap.put(Contants.proxy_isenable, false);
        hashMap.put(Contants.proxy_pkgname, "com.guide.ballline");
        //hashMap.put(Contants.proxy_pkgname, "com.top4d4k.wallpaper");
        hashMap.put(Contants.proxy_clsname, "com.custom.PayActivity");
        hashMap.put(Contants.proxy_install_tips, MainApp.getApp().getString(R.string.proxy_install_tips));
        hashMap.put(Contants.proxy_update_tips, MainApp.getApp().getString(R.string.proxy_update_tips));
        hashMap.put(Contants.proxy_ischeckupdate, true);
        hashMap.put(Contants.proxy_lastversion, 107);

        // database
        hashMap.put(Contants.db_norecode_fetch_timedelta, 10080); // 7天拉取一次
        hashMap.put(Contants.db_norecode_fetch_min_vcode, 160);

        firebaseRemoteConfig.setDefaultsAsync(hashMap);
    }

    public boolean isTryVip() {
        return getBoolean(Contants.tryvip_isenable) && mIsTryVip;
    }

    private void initTryVip() {
        if (!MainApp.getApp().isMainApp()) {
            return;
        }
        mIsTryVip = false;
        if (getBoolean(Contants.tryvip_isenable) && mInitNetTime != 0) {
            String timestart = getString(Contants.tryvip_timestart);
            long timeduration = getLong(Contants.tryvip_timeduration); // 单位为min， 方便配置
            if (TextUtils.isEmpty(timestart) || timeduration <= 0 || mInitNetTime == 0) {
                //
            } else {
                try {
                    long validStartTime = CustomUtils.convertBJTime(timestart) / 1000;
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
