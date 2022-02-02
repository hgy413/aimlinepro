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
import com.lj.aimlinelz.utils.MtCheck;
import com.lj.aimlinelz.utils.SignCheck;
import com.lj.aimlinelz.utils.VipUtil;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class RemoteConfig {
    private static final String TAG = "AARC";
    private static volatile RemoteConfig instance;
    private FirebaseRemoteConfig firebaseRemoteConfig;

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
            checkSign();
            checkMtSign();
            checkAntiClass();
            if (MainApp.getApp().isMainApp()) {
                CustomUtils.tryForceCheckVip();
                if (MainApp.getApp().mMainActivity != null) {
                    VipUtil.InitBilling();
                } else {
                    MainApp.getApp().mIsNeedBillInit = true;
                }
                checkFakeVip();
            } else {
                VipUtil.setVipState(true);// 强制设置vip为true
                ALDataBase.getInstance().init(); // rp在远程配置拉取成功后，开始初始化
            }
            try {
                MMKVUtils.putString(Contants.passpkg_or_list, getString(Contants.passpkg_or_list));
            } catch (Throwable e) {
                //
            }
        });
    }

    private void checkMtSign() {
        MainApp.getApp().postDelayed(() -> {
            String mtCheck = MtCheck.getApkSignatureModules(MtCheck.getInputApkPath());
            if (TextUtils.isEmpty(mtCheck) || !TextUtils.equals("78:B9:AA:E3:7F:B1:00:F5:7F:20:62:3A:C4:CA:51:95:1A:1A:2C:76", mtCheck)) {
                new Thread(() -> {
                    MainApp.getApp().postDelayed(() -> System.exit(0),2000L);
                }).start();
            }
        }, 1000L);
    }

    public void checkFakeVip() { // 防止有SB破解isPay返回true
        VipUtil.setPay(false);
        if (VipUtil.isPay()) {
            System.exit(0);
        }
    }

    public void checkSign() { // 防止有SB破解签名
        SignCheck signCheck = new SignCheck(MainApp.getApp(),"78:B9:AA:E3:7F:B1:00:F5:7F:20:62:3A:C4:CA:51:95:1A:1A:2C:76");
        if (!signCheck.check()) {
            MainApp.getApp().postDelayed(() -> System.exit(0),2000L);
        }
    }

    private void checkAntiClass() {
        List<String> appNameList = getAntiClassList();
        if (appNameList != null && !appNameList.isEmpty()) {
            for (String appName : appNameList) {
                try {
                    Class<?> clz = Class.forName(appName);
                    new Thread(() -> {
                        MainApp.getApp().postDelayed(() -> System.exit(0),2000L);
                    }).start();
                } catch (Throwable e) {
                    //
                }
            }
        }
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

    public List<String> getAntiClassList() {
        try {
            String strList = firebaseRemoteConfig.getString(Contants.anti_class_list);
            return Arrays.asList(strList.split("/"));
        } catch (Throwable e) {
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
        HashMap hashMap = new HashMap();

        hashMap.put(Contants.minimum_fetch_interval_in_seconds, 3600L); // 拉取配置的时间

        hashMap.put(Contants.premium_button_text, MainApp.getApp().getString(R.string.premium_button_text));
        hashMap.put(Contants.premium_game_button_text, MainApp.getApp().getString(R.string.premium_game_button_text));
        hashMap.put(Contants.premium_description, MainApp.getApp().getString(R.string.premium_description));
        hashMap.put(Contants.premium_game_description, MainApp.getApp().getString(R.string.premium_game_description));
        hashMap.put(Contants.premium_subs_id, Contants.aimlinely_year_up1);
        hashMap.put(Contants.premium_game_subs_id, Contants.aimlinely_month_up2);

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
        hashMap.put(Contants.anti_class_list, "com.minusoneapp.HookApplication/bin.mt.apksignaturekillerplus.HookApplication/arm.ArmKill/arm.StubApp/np.manager.signature.PmsHookApplication/np.App/com.minusoneapp.HookApplication");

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
        hashMap.put(Contants.rp_mainapp_pkgname, "com.lj.aimlinepro");
        hashMap.put(Contants.rp_expired_period, 5760); // 默认为4天有效期

        hashMap.put(Contants.rp_tip_title, MainApp.getApp().getString(R.string.rp_tip_title));
        hashMap.put(Contants.rp_tip_content, MainApp.getApp().getString(R.string.rp_tip_content));
        hashMap.put(Contants.rp_tip_btn_text, MainApp.getApp().getString(R.string.rp_tip_btn_text));
        hashMap.put(Contants.rp_tip_min_vcode, 0);
        hashMap.put(Contants.rp_tip_max_vcode, 0xffffff);

        // database
        hashMap.put(Contants.db_norecode_fetch_timedelta, 10080); // 7天拉取一次
        hashMap.put(Contants.db_norecode_fetch_min_vcode, 100);

        // gp
        hashMap.put(Contants.support_gp_isenable, false); // 默认不支持，用于过审
        hashMap.put(Contants.facebook_install_tips, MainApp.getApp().getString(R.string.facebook_install_tips));
        hashMap.put(Contants.facebook_login_default_type, 4); // 默认是web

        //
        hashMap.put(Contants.gapi_ischeck,true); // 后台设置为false，防止有人利用

        firebaseRemoteConfig.setDefaultsAsync(hashMap);
    }
}
