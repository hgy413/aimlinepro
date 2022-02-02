package com.lj.aimlinelz.utils;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.text.Html;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.DisplayMetrics;
import android.util.Patterns;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.bill.ALVipActivity;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.activity.ALMainActivity;
import com.lj.aimlinelz.broadcast.InstallReceiver;

import java.util.regex.Matcher;

public class DlgCtrlUtils {

    public static void showToast(String text) {
        showToast(text, 80, 1);
    }

    public static void tryShowFBLoginQustion(Activity activity) {
        try {
            DlgCtrlUtils.showMiddleDialog(activity, R.layout.dialog_fblogin_question, (dialog, view) -> {
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                buttonLeft.setOnClickListener(view12 -> {
                    dialog.dismiss();
                });
            });
        } catch (Throwable e) {
            //
        }
    }

    public static void tryShowGPlayQustion(Activity activity) {
        try {
            DlgCtrlUtils.showMiddleDialog(activity, R.layout.dialog_gplay_question, (dialog, view) -> {
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                Button buttonRight = view.findViewById(R.id.buttonRight);
                buttonLeft.setOnClickListener(view12 -> {
                    dialog.dismiss();
                });
                buttonRight.setOnClickListener(view12 -> {
                    dialog.dismiss();
                    try {
                        Intent intent = new Intent();
                        intent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        intent.setData(Uri.parse("package:" + activity.getPackageName()));
                        activity.startActivity(intent);
                    } catch (Throwable e) {
                        //
                    }
                });
            });
        } catch (Throwable e) {
            //
        }
    }

    static InstallReceiver sInstallReceiver = null;
    public static void registerInstallAppReceiver() {
        IntentFilter intentFilter =new IntentFilter();
        intentFilter.addAction(Intent.ACTION_PACKAGE_ADDED);
        intentFilter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        intentFilter.addDataScheme("package");
        sInstallReceiver = new InstallReceiver();
        MainApp.getApp().registerReceiver(sInstallReceiver, intentFilter);
    }

    public static void handleInstallAppReceiver(String pkgName) {
        if (!TextUtils.isEmpty(pkgName)) { // package:xxx
           if (pkgName.contains(Contants.FACEBOOK_PKGNAME)) {
                try {
                    MainApp.getApp().unregisterReceiver(sInstallReceiver);
                    sInstallReceiver = null;
                    if (sFBDialog != null && sFBDialog.isShowing()) {
                        sFBDialog.dismiss();
                    }
                } catch (Exception e) {
                    //
                }
                FBUtils.initFBook();
            }
        }
    }

    static Dialog sFBDialog = null;
    public static void tryShowFaceBookInstall(Activity activity, View.OnClickListener onCacelListener) {
        if (!CustomUtils.isAppInstalled(MainApp.getApp(), Contants.FACEBOOK_PKGNAME)) {
            if (sFBDialog != null && sFBDialog.isShowing()) {
                return;
            }
            DlgCtrlUtils.showMiddleDialog(activity, R.layout.dialog_facebook_install, (dialog, view) -> {
                sFBDialog = dialog;
                dialog.setCancelable(false);
                TextView msg = view.findViewById(R.id.message);
                msg.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.facebook_install_tips)));
                msg.setMovementMethod(LinkMovementMethod.getInstance());
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                Button buttonRight = view.findViewById(R.id.buttonRight);
                buttonLeft.setOnClickListener(view12 -> {
                    dialog.dismiss();
                    if (onCacelListener != null) {
                        onCacelListener.onClick(view12);
                    }
                });
                buttonRight.setOnClickListener(view1 -> {
                    registerInstallAppReceiver();
                    boolean isNeedJump = true;
                    if (isNeedJump) {
                        CustomUtils.launchAppMarketAction(
                                MainApp.getApp(),
                                Contants.FACEBOOK_PKGNAME,
                                "",
                                "");
                    }
                });
            });
        }
    }

    public static boolean tryShowTip(ALMainActivity activity) {
        if (!MainApp.getApp().isMainApp()) {
            return rp_tryShowTip(activity);
        }
        boolean bRet = false;
        String strText = MMKVUtils.getString(Contants.tip_content, "");
        String strRemoteTitle = RemoteConfig.getInstance().getString(Contants.tip_title);
        String strRemoteText = RemoteConfig.getInstance().getString(Contants.tip_content);
        String strRemoteBtnText = RemoteConfig.getInstance().getString(Contants.tip_btn_text);
        long minVerCode = RemoteConfig.getInstance().getLong(Contants.tip_min_vcode);
        long maxVerCode = RemoteConfig.getInstance().getLong(Contants.tip_max_vcode);
        long curVerCode = CustomUtils.getVerCode();
        if (curVerCode < minVerCode || curVerCode > maxVerCode) {
            return bRet;
        }
        if (!TextUtils.isEmpty(strRemoteText) && !TextUtils.isEmpty(strRemoteTitle) && !TextUtils.isEmpty(strRemoteBtnText)) {
            if (!strText.equals(strRemoteText)) {
                bRet = true;
                MainApp.getApp().postDelayed(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed() && activity.mIsFront) {
                        MMKVUtils.putString(Contants.tip_content, strRemoteText);
                        ReportUtils.getInstance().report(Contants.tip_show, null);

                        try {
                            showMiddleDialog(activity, R.layout.dialog_tips, (dialog, view) -> {
                                dialog.setCancelable(RemoteConfig.getInstance().getBoolean(Contants.tip_iscancel));
                                TextView titleView = view.findViewById(R.id.titleView);
                                TextView contentView = view.findViewById(R.id.contentView);
                                Button okButton = view.findViewById(R.id.okButton);
                                String strRemoteUrl = RemoteConfig.getInstance().getString(Contants.tip_url);
                                titleView.setText(Html.fromHtml(strRemoteTitle));
                                contentView.setText(Html.fromHtml(strRemoteText));
                                contentView.setMovementMethod(LinkMovementMethod.getInstance());
                                okButton.setText(strRemoteBtnText);
                                okButton.setOnClickListener(v -> {
                                    dialog.dismiss();
                                    if (!TextUtils.isEmpty(strRemoteUrl)) {
                                        try {
                                            Matcher matcher = Patterns.WEB_URL.matcher(strRemoteUrl);
                                            if (matcher.find()) {
                                                Uri uri = Uri.parse(matcher.group());
                                                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                                                activity.startActivity(intent);
                                            }
                                        } catch (Throwable e) {
                                            //
                                        }
                                    }
                                });
                            });
                        } catch (Exception e) {
                            //
                        }
                    }
                }, 1000L);
            }
        }
        return bRet;
    }

    public static boolean rp_tryShowTip(ALMainActivity activity) {
        boolean bRet = false;
        String strText = MMKVUtils.getString(Contants.rp_tip_content, "");
        String strRemoteTitle = RemoteConfig.getInstance().getString(Contants.rp_tip_title);
        String strRemoteText = RemoteConfig.getInstance().getString(Contants.rp_tip_content);
        String strRemoteBtnText = RemoteConfig.getInstance().getString(Contants.rp_tip_btn_text);
        long minVerCode = RemoteConfig.getInstance().getLong(Contants.rp_tip_min_vcode);
        long maxVerCode = RemoteConfig.getInstance().getLong(Contants.rp_tip_max_vcode);
        long curVerCode = CustomUtils.getVerCode();
        if (curVerCode < minVerCode || curVerCode > maxVerCode) {
            return bRet;
        }
        if (!TextUtils.isEmpty(strRemoteText) && !TextUtils.isEmpty(strRemoteTitle) && !TextUtils.isEmpty(strRemoteBtnText)) {
            if (!strText.equals(strRemoteText)) {
                bRet = true;
                MainApp.getApp().postDelayed(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed() && activity.mIsFront) {
                        MMKVUtils.putString(Contants.rp_tip_content, strRemoteText);
                        ReportUtils.getInstance().report(Contants.rp_tip_show, null);

                        try {
                            showMiddleDialog(activity, R.layout.dialog_tips, (dialog, view) -> {
                                dialog.setCancelable(RemoteConfig.getInstance().getBoolean(Contants.rp_tip_iscancel));
                                TextView titleView = view.findViewById(R.id.titleView);
                                TextView contentView = view.findViewById(R.id.contentView);
                                Button okButton = view.findViewById(R.id.okButton);
                                String strRemoteUrl = RemoteConfig.getInstance().getString(Contants.rp_tip_url);
                                titleView.setText(Html.fromHtml(strRemoteTitle));
                                contentView.setText(Html.fromHtml(strRemoteText));
                                contentView.setMovementMethod(LinkMovementMethod.getInstance());
                                okButton.setText(strRemoteBtnText);
                                okButton.setOnClickListener(v -> {
                                    dialog.dismiss();
                                    if (!TextUtils.isEmpty(strRemoteUrl)) {
                                        try {
                                            Matcher matcher = Patterns.WEB_URL.matcher(strRemoteUrl);
                                            if (matcher.find()) {
                                                Uri uri = Uri.parse(matcher.group());
                                                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                                                activity.startActivity(intent);
                                            }
                                        } catch (Throwable e) {
                                            //
                                        }
                                    }
                                });
                            });
                        } catch (Exception e) {
                            //
                        }
                    }
                }, 1000L);
            }
        }
        return bRet;
    }

    public static void showToast(String text, int gravity, int duration) {
        try {
            View inflate = LayoutInflater.from(MainApp.getApp()).inflate(R.layout.toastlayout, null);
            ((TextView) inflate.findViewById(R.id.toast_tv)).setText(Html.fromHtml(text));
            Toast toast = new Toast(MainApp.getApp());
            toast.setGravity(gravity, 0, 0);
            toast.setDuration(duration);
            toast.setView(inflate);
            toast.show();
        } catch (Throwable e) {
        }
    }

    public static void showExceedLimitDlg(ALMainActivity activity, boolean isMain) {
        try {
            showMiddleDialog(activity, R.layout.dialog_tips, (dialog, view) -> {
                dialog.setCancelable(false);
                TextView titleView = view.findViewById(R.id.titleView);
                TextView contentView = view.findViewById(R.id.contentView);
                Button okButton = view.findViewById(R.id.okButton);
                titleView.setText("Exceed Limit");
                String strMainContent ="You have exceeded the limit on the number of phones you are running AimLinePro on.\n\nPlease contact us if you have reset your phone";
                String strGiftContent ="You've been using gift code more than the limit.\n\nPlease contact us if you have reset your phone";
                if (isMain) {
                    contentView.setText(strMainContent);
                    okButton.setText("Exit");
                } else {
                    contentView.setText(strGiftContent);
                }

                okButton.setOnClickListener(v -> {
                    if (isMain) {
                        System.exit(0);
                    } else {
                        dialog.dismiss();
                    }
                });
            });
        } catch (Exception e) {
            //
        }
    }

    public static void showGiftBoxNotSupportDlg(ALMainActivity activity) {
        try {
            showMiddleDialog(activity, R.layout.dialog_tips, (dialog, view) -> {
                dialog.setCancelable(false);
                TextView titleView = view.findViewById(R.id.titleView);
                TextView contentView = view.findViewById(R.id.contentView);
                Button okButton = view.findViewById(R.id.okButton);
                titleView.setText("Important Notice");
                String strMainContent = "sorry, Aimlinely currently do not support gift box.<br><br>only <a href=https://aimassist-pro.web.app/>AimAssistPro</a> support.";
                contentView.setText(Html.fromHtml(strMainContent));
                okButton.setText("Jump to AimAssistPro");
                okButton.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://aimassist-pro.web.app/"));
                    activity.startActivity(intent);
                });
            });
        } catch (Exception e) {
            //
        }
    }


    public static void showGameExitDlg(ALMainActivity activity) {
        try {
            String strRemoteTitle = RemoteConfig.getInstance().getString(Contants.gamestart_exit_title);
            String strRemoteText = RemoteConfig.getInstance().getString(Contants.gamestart_exit_content);
            String strRemoteBtnText = RemoteConfig.getInstance().getString(Contants.gamestart_exit_btn_text);

            showMiddleDialog(activity, R.layout.dialog_tips, (dialog, view) -> {
                dialog.setCancelable(false);
                TextView titleView = view.findViewById(R.id.titleView);
                TextView contentView = view.findViewById(R.id.contentView);
                Button okButton = view.findViewById(R.id.okButton);
                String strRemoteUrl = RemoteConfig.getInstance().getString(Contants.gamestart_exit_url);
                titleView.setText(Html.fromHtml(strRemoteTitle));
                contentView.setText(Html.fromHtml(strRemoteText));
                contentView.setMovementMethod(LinkMovementMethod.getInstance());
                okButton.setText(strRemoteBtnText);
                okButton.setOnClickListener(v -> {
                    if (!TextUtils.isEmpty(strRemoteUrl)) {
                        Matcher matcher = Patterns.WEB_URL.matcher(strRemoteUrl);
                        if (matcher.find()) {
                            Uri uri = Uri.parse(matcher.group());
                            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                            activity.startActivity(intent);
                        }
                    }
                    ReportUtils.getInstance().report(Contants.gamestart_exit, null);
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        activity.finish();
                    }
                    System.exit(0);
                });
            });
        } catch (Exception e) {
            //
        }
    }

    public static void showStartChooseDlg(ALMainActivity activity) {
        try {
            showMiddleDialog(activity, R.layout.dialog_startchoose, (dialog, view) -> {
                dialog.setCancelable(true);
                TextView titleView = view.findViewById(R.id.titleView);
                TextView contentView = view.findViewById(R.id.contentView);
                Button outButton = view.findViewById(R.id.outButton);
                Button inButton = view.findViewById(R.id.inButton);
                CheckBox checkBox = view.findViewById(R.id.checkbox);
                titleView.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.startchoose_title)));
                contentView.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.startchoose_content)));
                outButton.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.startchoose_outbtn)));
                inButton.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.startchoose_inbtn)));
                checkBox.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.startchoose_cbx)));

                outButton.setOnClickListener(v -> {
                    dialog.dismiss();
                    MMKVUtils.putLong(Contants.startchoose_gametype, 0);
                    activity.startGameByType(0);
                });
                inButton.setOnClickListener(v -> {
                    if (VipUtil.isPay()) {
                        dialog.dismiss(); // 仅在VIP时消失
                        MMKVUtils.putLong(Contants.startchoose_gametype, 1);
                        activity.startGameByType(1);
                    } else {
                        Intent intent = new Intent(activity, ALVipActivity.class);
                        intent.putExtra("source", Contants.main_page_launch_game);
                        activity.startActivity(intent);
                        ReportUtils.getInstance().report(Contants.launch_continue_dialog_try_premium, null);
                    }
                });
                checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    MMKVUtils.putBoolean(Contants.startchoose_noprompt, isChecked);
                });
            });
        } catch (Exception e) {
            //
        }
    }

    public static void showRateDlg(Context context) {
        try {
            MMKVUtils.putBoolean(Contants.recommend_rating, true);
            ReportUtils.getInstance().report(Contants.rating_dialog_star_click, null);
            showMiddleDialog(context, R.layout.dialog_ratting, (dialog, view) -> {
                dialog.setCanceledOnTouchOutside(false);
                Button commitBtn = view.findViewById(R.id.commit_button);
                TextView voteTip = view.findViewById(R.id.vote_tip);
                TextView tip = view.findViewById(R.id.content_tv);
                tip.setText(Html.fromHtml(context.getString(R.string.rate_content)));
                RatingBar rateBar = view.findViewById(R.id.rating_bar);
                ImageView closeBtn = view.findViewById(R.id.close);
                commitBtn.setVisibility(View.GONE);
                voteTip.setVisibility(View.GONE);
                rateBar.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
                    @Override
                    public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                        rateBar.setEnabled(false);
                        if (rating > 4f) {
                            commitBtn.setVisibility(View.VISIBLE);
                            commitBtn.setText(context.getString(R.string.rate_on_google_play));
                            voteTip.setVisibility(View.VISIBLE);
                            voteTip.setText(context.getString(R.string.good_voting_description));
                        } else {
                            commitBtn.setVisibility(View.VISIBLE);
                            commitBtn.setText(context.getString(R.string.feedback));
                            voteTip.setVisibility(View.VISIBLE);
                            voteTip.setText(context.getString(R.string.bad_voting_description));
                        }
                    }
                });
                // animateRatingBar(view.findViewById(R.id.rating_bar));
                commitBtn.setOnClickListener(v -> {
                    if (rateBar.getRating() > 3) {
                        ReportUtils.getInstance().report(Contants.rating_dialog_gp_button_show, null);
                        DlgCtrlUtils.onRateUs(context);
                    } else {
                        ReportUtils.getInstance().report(Contants.rating_dialog_feedback_button_show, null);
                        DlgCtrlUtils.onFeedBack(context);
                    }
                    dialog.dismiss();
                });
                closeBtn.setOnClickListener(v -> dialog.dismiss());
                dialog.setCanceledOnTouchOutside(true);
            });
        } catch (Exception e) {
            //
        }
    }

    private static void animateRatingBar(final RatingBar ratingBar) {
        ObjectAnimator ofFloat = ObjectAnimator.ofFloat(ratingBar, "rating", new float[]{ratingBar.getRating(), 5.0f});
        ofFloat.setStartDelay(200);
        ofFloat.setDuration(2000);
        ofFloat.start();
        ofFloat.addListener(new Animator.AnimatorListener() {
            public void onAnimationCancel(Animator animator) {
            }

            public void onAnimationRepeat(Animator animator) {
            }

            public void onAnimationStart(Animator animator) {
            }

            public void onAnimationEnd(Animator animator) {
                ObjectAnimator ofPropertyValuesHolder
                        = ObjectAnimator.ofPropertyValuesHolder(ratingBar,
                        new PropertyValuesHolder[]{PropertyValuesHolder.ofFloat("scaleX",
                                new float[]{1.1f}), PropertyValuesHolder.ofFloat("scaleY", new float[]{1.1f})});
                ofPropertyValuesHolder.setDuration(200);
                ofPropertyValuesHolder.setRepeatCount(3);
                ofPropertyValuesHolder.setRepeatMode(ValueAnimator.REVERSE);
                ofPropertyValuesHolder.start();
            }
        });
    }

    public interface OnViewCallback {
        void callback(AlertDialog dialog, View view);
    }

    public static AlertDialog showMiddleDialog(Context context, int layoutResId,
                                                OnViewCallback callback) {
        View view = LayoutInflater.from(context).inflate(layoutResId, null);
        AlertDialog alertDialog = initMidDialog(context, view);
        if (callback != null) {
            callback.callback(alertDialog, view);
        }
        alertDialog.show();
        return alertDialog;
    }

    private static AlertDialog initMidDialog(Context context, View view) {
        AlertDialog alertDialog;
        alertDialog = new AlertDialog.Builder(context).create();
        Window wnd = alertDialog.getWindow();
        wnd.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        wnd.setGravity(Gravity.CENTER);
        wnd.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        WindowManager.LayoutParams lp = wnd.getAttributes();
        lp.dimAmount = 0.8f;
        wnd.setAttributes(lp);
        wnd.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        alertDialog.setCanceledOnTouchOutside(true);
        int defaultPadding = dp2px(16f);
        alertDialog.setView(view, defaultPadding, defaultPadding, defaultPadding, defaultPadding);
        return alertDialog;
    }

    private static int dp2px(Float value) {
        DisplayMetrics metrics = MainApp.getApp().getResources().getDisplayMetrics();
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, metrics);
    }

    private static void onRateUs(Context context) {
        String pkgName = "com.lj.aimlinepro";
        try {
            context.startActivity(
                    new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkgName)));
        } catch (Exception e) {
            context.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + pkgName)));
        }
    }

    private static void onFeedBack(Context context) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"campbellsara2664@gmail.com"});
        intent.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.mail_subject));
        intent.putExtra(Intent.EXTRA_TEXT, "");
        intent.setType("text/html");
        intent.setPackage("com.google.android.gm");
        try {
            context.startActivity(Intent.createChooser(intent, "Send mail"));
        } catch (Exception e) {
            //
        }
    }
}
