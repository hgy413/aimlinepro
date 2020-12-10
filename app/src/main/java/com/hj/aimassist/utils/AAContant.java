package com.hj.aimassist.utils;

public class AAContant {

    // custom
    public static final String EBALL_PKGNAME = "com.miniclip.eightballpool";
    public static final String MAIN_PKGNAME = "com.gy.aimassist";
    public static final String MAIN_LABEL = "AimAssist";
    public static final String MATE_TITLE = "Aiming Assist";
    public static final String MATE_TEST1 = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    public static final String MATE_TEST2 = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
    public static final String MATE_TEST3 = "ccccccccccccccccccc";

    // aimassist_checkidlist不是远程配置，premium_subs_checkidlist才是，别搞错了
    public static final String aimassist_checkidlist = "aimassist_year/aimassist_month";
    public static final String aimassist_year = "aimassist_year";
    public static final String aimassist_month = "aimassist_month";
    public static final String aimassist_onetime = "aimassist_onetime";

    public static final String thin = "thin";
    public static final String normal = "normal";
    public static final String thick = "thick";

    // service
    public static final String action_stop = "action_stop";
    public static final String eballservice_notify = "eballservice_custom_notify";
    public static final String eballservice_restart_notify = "eballservice_restart_notify";

    // mmkv
    public static final String eball_curversion = "eball_curversion"; // 当前8球的版本
    public static final String first_splash = "first_splash";
    public static final String show_notify_guide = "show_notify_guide";
    public static final String show_notify_setting = "show_notify_setting";
    public static final String pay_status = "pay_status";
    public static final String bank_shot = "bank_shot";
    public static final String three_lines = "three_lines";
    public static final String vafullmode_lines = "vafullmode_lines";
    public static final String lengthen_trackline = "lengthen_trackline";
    public static final String guideline_style = "guideline_style";
    public static final String reward_timestamp = "reward_timestamp";
    public static final String time_last_bubble = "time_last_bubble";
    public static final String saved_location = "saved_location";
    public static final String permission_capture_showed = "permission_capture_showed";
    public static final String recommend_rating = "recommend_rating";
    public static final String recommend_rating_launch_count = "recommend_rating_launch_count";
    public static final String app_launch_count = "app_launch_count";
    public static final String already_request_float = "already_request_float";
    public static final String save_forcecheck_beforenum = "save_forcecheck_beforenum";
    public static final String startchoose_noprompt = "startchoose_noprompt"; // 不再提示启动选择
    public static final String startchoose_gametype = "startchoose_gametype"; // 当前的gametype,只有0，1，2
    public static final String rp_local_viptoken = "rp_local_viptoken"; // 记录本地的viptoken，如果和当前不同，就从远程数据库中清除之前的
    public static final String rp_expired_period = "rp_expired_period"; // 生成随机包的过期时间，以分为单位

    // extra
    public static final String main_page_launch_game = "main_page_launch_game";
    public static final String main_page_switch = "main_page_switch";

    // remote config
    public static final String reward_btn_text = "reward_btn_text";
    public static final String reward_valid_period = "reward_valid_period";
    public static final String reward_invalid_remind_duration = "reward_invalid_remind_duration";
    public static final String support_reward_video = "support_reward_video";
    public static final String reward_ad_quota = "reward_ad_quota";
    public static final String reward_ad_id = "reward_ad_id";
    public static final String reward_ad_second_id = "reward_ad_second_id";
    public static final String reward_no_ad_progress = "reward_no_ad_progress"; // 默认为30，也就是30s

    public static final String premium_button_text = "premium_button_text";     // main界面的付费按钮文本
    public static final String premium_game_button_text = "premium_game_button_text"; // 弹出或游戏中界面的付费按钮文本
    public static final String premium_description = "premium_description";    // main界面的付费文本描述
    public static final String premium_game_description = "premium_game_description";    // 弹出或游戏中界面的付费文本描述
    public static final String premium_subs_id = "premium_subs_id";              // main界面的订阅商品id
    public static final String premium_game_subs_id = "premium_game_subs_id";    //  弹出或游戏中界面的订阅商品id
    public static final String premium_subs_checkidlist = "premium_subs_checkidlist";
    public static final String premium_onetime_text = "premium_onetime_text"; // 永久VIP的付费按钮文本
    public static final String premium_onetime_description = "premium_onetime_description"; // 永久VIP的付费文本描述
    public static final String premium_onetime_id = "premium_onetime_id"; // 永久VIP的商品id
    public static final String premium_forcecheck = "premium_forcecheck"; // 强校验，必须通过在线网络校验
    public static final String premium_forcecheck_beforenum = "premium_forcecheck_beforenum"; // 在多少次后开启强校验


    public static final String enable_rewarded_user_vote = "enable_rewarded_user_vote";
    public static final String ads_engine = "ads_engine";
    public static final String overlay_guide_transparent = "overlay_guide_transparent";
    public static final String overlay_guide_black_mask = "overlay_guide_black_mask";
    public static final String minimum_fetch_interval_in_seconds = "minimum_fetch_interval_in_seconds";

    public static final String line_width = "line_width";

    public static final String antiva_ischeck = "antiva_ischeck";   // va检测
    public static final String antipkg_ischeck = "antipkg_ischeck"; // 反包名检测
    public static final String antipkg_or_list = "antipkg_or_list"; // 反包名or列表, 任一个存在，都不启动，包名以/分隔
    public static final String antipkg_tipformat = "antipkg_tipformat"; // 检测到反包名后弹toast提示文本,  需要有一个%s

    public static final String anti_showmsg_list = "anti_showmsg_list"; // 匹配到showMessageBox时，任一个被包含，都直接不弹showMessageBox

    public static final String tip_title = "tip_title";         // 标题
    public static final String tip_content = "tip_content";     // 内容， html格式
    public static final String tip_btn_text = "tip_btn_text";   // 按钮文本
    public static final String tip_url = "tip_url";             // 按钮跳转url
    public static final String tip_iscancel = "tip_iscancel";   // tips是否可以被取消

    public static final String tip_min_vcode = "tip_min_vcode"; // 最小版本限制
    public static final String tip_max_vcode = "tip_max_vcode"; // 最大版本限制

    public static final String switch_new_3line = "switch_new_3line"; // 开启新3线逻辑

    public static final String switch_notification_restart = "switch_notification_restart";

    // gamebooster
    public static final String gameboost_isenable = "gameboost_isenable"; // 是否开启gameboost
    public static final String gameboost_white_app_list = "gameboost_white_app_list";  // 白名单

    public static final String remote_premium_safe = "remote_premium_safe";
    public static final String remote_premium_auto_lengthen = "remote_premium_auto_lengthen";
    public static final String remote_premium_bank_shot = "remote_premium_bank_shot";
    public static final String remote_tips = "remote_tips"; // 总是存在的tips

    public static final String gamestart_type = "gamestart_type";  // 0 正常启动 1 va启动 2或其他 弹框提示，退出
    public static final String gamestart_choose_isenable = "gamestart_choose_isenable"; // 是否出现启动选择
    public static final String gamestart_exit_title = "gamestart_exit_title"; // 2或其他 弹框标题
    public static final String gamestart_exit_content = "gamestart_exit_content"; // 2或其他 内容， html格式
    public static final String gamestart_exit_btn_text = "gamestart_exit_btn_text"; // 2或其他 内容，按钮文本
    public static final String gamestart_exit_url = "gamestart_exit_url"; // 2或其他 内容，按钮跳转url
    public static final String gamestart_min_vcode = "gamestart_min_vcode"; // 最小版本限制
    public static final String gamestart_max_vcode = "gamestart_max_vcode"; // 最大版本限制

    public static final String startchoose_title = "startchoose_title"; // 启动选择标题
    public static final String startchoose_content = "startchoose_content"; // 启动选择内容
    public static final String startchoose_outbtn = "startchoose_outbtn"; // 外部启动按钮内容
    public static final String startchoose_inbtn = "startchoose_inbtn"; // 内部启动按钮内容
    public static final String startchoose_cbx = "startchoose_cbx"; // 不再提示内容

    // 免费体验时间
    public static final String main_marquee_text = "main_marquee_text"; // 主界面的默认循环提示语
    public static final String tryvip_marquee_text = "tryvip_marquee_text"; // 主界面的tryvip时循环提示语
    public static final String tryvip_isenable = "tryvip_isenable"; // 是否启用免费VIP
    public static final String tryvip_timestart = "tryvip_timestart"; // 免费VIP的起始时间
    public static final String tryvip_timeduration = "tryvip_timeduration"; // 免费VIP的体验时间，以分为单位

    // full mode
    public static final String vafullmode_isenable = "vafullmode_isenable"; // 主包是否支持va full mode

    // 随机包相关
    public static final String rp_vafullmode_isenable = "rp_vafullmode_isenable"; // 随机包是否支持va full mode
    public static final String rp_giftbox_isenable = "rp_giftbox_isenable"; // 是否支持显示随机包
    public static final String rp_giftbox_content = "rp_giftbox_content"; // giftbox弹框内容

    public static final String rp_maxcount = "rp_maxcount"; // 最多能生成随机包的个数
    public static final String rp_check_datebase_isenable = "rp_check_datebase_isenable"; // 是否启用远程数据库校验
    public static final String rp_check_time_net_isenable = "rp_check_time_net_isenable"; // 是否必须获得远程时间
    public static final String rp_mainapp_pkgname = "rp_mainapp_pkgname"; // 如果主包未安装，设置主包的包名

    public static final String rp_tip_title = "rp_tip_title";         // 标题
    public static final String rp_tip_content = "rp_tip_content";     // 内容， html格式
    public static final String rp_tip_btn_text = "rp_tip_btn_text";   // 按钮文本
    public static final String rp_tip_url = "rp_tip_url";             // 按钮跳转url
    public static final String rp_tip_iscancel = "rp_tip_iscancel";   // tips是否可以被取消

    public static final String rp_tip_min_vcode = "rp_tip_min_vcode"; // 最小版本限制
    public static final String rp_tip_max_vcode = "rp_tip_max_vcode"; // 最大版本限制

    public static final String rp_remote_premium_safe = "rp_remote_premium_safe"; // 随机包的三条提示语
    public static final String rp_remote_premium_auto_lengthen = "rp_remote_premium_auto_lengthen";// 随机包的三条提示语
    public static final String rp_remote_premium_bank_shot = "rp_remote_premium_bank_shot";// 随机包的三条提示语
    public static final String rp_remote_tips = "rp_remote_tips"; // 总是存在的tips

    // report
    public static final String app_start = "app_start";
    public static final String splash_page_show = "splash_page_show";
    public static final String app_remote_config_fast_loaded = "app_remote_config_fast_loaded";
    public static final String app_remote_config_failed_loaded = "app_remote_config_failed_loaded"; // 连续8次都没有拉取成功的
    public static final String init_succeed = "init_succeed";
    public static final String reward_ad_loaded = "reward_ad_loaded";
    public static final String rewarded_video_view_count = "rewarded_video_view_count";
    public static final String rareward_ad_load_failed = "rareward_ad_load_failed";
    public static final String reward_ad_earned_reward = "reward_ad_earned_reward";
    public static final String rareward_no_ad_timeout = "rareward_no_ad_timeout";
    public static final String grant_permissions_continue_button_click = "grant_permissions_continue_button_click";
    public static final String launch_continue_dialog_try_premium = "launch_continue_dialog_try_premium";
    public static final String reward_reach_limit = "reward_reach_limit";
    public static final String launch_continue_dialog_view_video = "launch_continue_dialog_view_video";
    public static final String reward_continue_dialog_show = "reward_continue_dialog_show";
    public static final String launch_continue_dialog_show = "launch_continue_dialog_show";
    public static final String reward_ad_not_loaded = "reward_ad_not_loaded";
    public static final String settings_dialog_lengthen_trackline_button_click = "settings_dialog_lengthen_trackline_button_click";
    public static final String settings_dialog_button_click = "settings_dialog_button_click";
    public static final String settings_dialog_lengthen_trackline_status = "settings_dialog_lengthen_trackline_status";
    public static final String main_page_show_waiting_network_dialog = "main_page_show_waiting_network_dialog";
    public static final String main_page_network_error = "main_page_network_error";
    public static final String main_page_launch_error = "main_page_launch_error";
    public static final String premium_page_close_button_click = "premium_page_close_button_click";
    public static final String premium_page_show = "premium_page_show";
    public static final String permission_no_media_projection = "permission_no_media_projection";
    public static final String permission_screenshot_exception = "permission_screenshot_exception";
    public static final String floating_ball_click = "floating_ball_click";
    public static final String settings_dialog_show = "settings_dialog_show";
    public static final String floating_ball_bubble_close = "floating_ball_bubble_close";
    public static final String floating_ball_bubble_click = "floating_ball_bubble_click";
    public static final String floating_ball_show = "floating_ball_show";
    public static final String location_out_of_time = "location_out_of_time";
    public static final String location_redetect = "location_redetect";
    public static final String rating_dialog_star_click = "rating_dialog_star_click";
    public static final String rating_dialog_gp_button_show = "rating_dialog_gp_button_show";
    public static final String rating_dialog_feedback_button_show = "rating_dialog_feedback_button_show";
    public static final String main_page_rate_me_button_show = "main_page_rate_me_button_show";
    public static final String tip_show = "tip_show";
    public static final String rp_tip_show = "rp_tip_show";
    public static final String eball_no_install = "eball_no_innstall";
    public static final String permission_float_start = "permission_float_start";
    public static final String permission_float_ok = "permission_float_ok";
    public static final String permission_screen_start = "permission_screen_start";
    public static final String permission_screen_ok = "permission_screen_ok";
    public static final String devices_info = "devices_info";

    public static final String bill2_setup_succeed= "bill2_setup_succeed";
    public static final String bill2_setup_failed= "bill2_setup_failed";
    public static final String bill_subscribe_succeed= "bill_subscribe_succeed";
    public static final String bill_from_main_page_bottom_button = "bill_from_main_page_bottom_button";

    public static final String gamestart_exit = "gamestart_exit";
    public static final String bad_exit = "bad_exit";
    public static final String vastart_bad_exit = "vastart_bad_exit";
    public static final String rp_bad_exit = "child_bad_exit";

    public static final String gamestart_type0 = "gamestart_type0";
    public static final String gamestart_type1 = "gamestart_type1";
    public static final String gamestart_type2 = "gamestart_type2";

    // ads
    public static final String AdMob = "AdMob";
    public static final String admob_reward_id = "ca-app-pub-8244857426519184/6543218275";
    public static final String admob_reward_second_id = "ca-app-pub-8244857426519184/2356561250";
    // 测试广告id https://developers.google.com/admob/android/test-ads?hl=zh-cn
    public static final String admob_test_reward_id = "ca-app-pub-3940256099942544/5224354917";

    public static final String first_show_video = "first_show_video";

    public static final String showmsg_ret = "showmsg_ret";
    public static final String showmsg_ret_off = "showmsg_ret_off";
}
