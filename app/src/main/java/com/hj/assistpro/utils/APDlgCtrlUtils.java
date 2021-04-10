package com.hj.assistpro.utils;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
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

import com.hj.assistpro.APMainApp;
import com.gy.assistpro.R;
import com.hj.assistpro.APRemoteConfig;
import com.hj.assistpro.activity.APMainActivity;
import com.hj.assistpro.bill.APVPremiumActivity;

import java.util.regex.Matcher;

public class APDlgCtrlUtils {

    public static void showToast(String text) {
        showToast(text, 80, 1);
    }

    public static void tryShowInstallProxyPkg(APMainActivity activity) {
        if (!APCustomUtils.isPay()) {
            String proxyPkgName = APRemoteConfig.getInstance().getString(APContant.proxy_pkgname);
            try {
                if (!APCustomUtils.isAppInstalled(APMainApp.getApp(), proxyPkgName)) {
                    APDlgCtrlUtils.showMiddleDialog(APMainApp.getApp().mMainActivity, R.layout.aa_dialog_proxy, (dialog, view) -> {
                        dialog.setCancelable(false);
                        TextView msg = view.findViewById(R.id.message);
                        msg.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.proxy_install_tips)));
                        Button buttonLeft = view.findViewById(R.id.buttonLeft);
                        Button buttonRight = view.findViewById(R.id.buttonRight);
                        buttonLeft.setOnClickListener(view12 -> {
                            dialog.dismiss();
                            System.exit(0);
                        });
                        buttonRight.setOnClickListener(view1 -> {
                            dialog.dismiss();
                            APCustomUtils.launchAppMarketAction(
                                    APMainApp.getApp(),
                                    proxyPkgName,
                                    "",
                                    "");
                        });
                    });
                }
            } catch (Exception e) {
                //
            }
        }
    }

    public static boolean tryShowTip(APMainActivity activity) {
        if (!APMainApp.getApp().isMainApp()) {
            return rp_tryShowTip(activity);
        }
        boolean bRet = false;
        String strText = APMMKVUtils.getString(APContant.tip_content, "");
        String strRemoteTitle = APRemoteConfig.getInstance().getString(APContant.tip_title);
        String strRemoteText = APRemoteConfig.getInstance().getString(APContant.tip_content);
        String strRemoteBtnText = APRemoteConfig.getInstance().getString(APContant.tip_btn_text);
        long minVerCode = APRemoteConfig.getInstance().getLong(APContant.tip_min_vcode);
        long maxVerCode = APRemoteConfig.getInstance().getLong(APContant.tip_max_vcode);
        long curVerCode = APCustomUtils.getVerCode();
        if (curVerCode < minVerCode || curVerCode > maxVerCode) {
            return bRet;
        }
        if (!TextUtils.isEmpty(strRemoteText) && !TextUtils.isEmpty(strRemoteTitle) && !TextUtils.isEmpty(strRemoteBtnText)) {
            if (!strText.equals(strRemoteText)) {
                bRet = true;
                APMainApp.getApp().postDelayed(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed() && activity.mIsFront) {
                        APMMKVUtils.putString(APContant.tip_content, strRemoteText);
                        APReportUtils.getInstance().report(APContant.tip_show, null);

                        try {
                            showMiddleDialog(activity, R.layout.aa_dialog_tips, (dialog, view) -> {
                                dialog.setCancelable(APRemoteConfig.getInstance().getBoolean(APContant.tip_iscancel));
                                TextView titleView = view.findViewById(R.id.titleView);
                                TextView contentView = view.findViewById(R.id.contentView);
                                Button okButton = view.findViewById(R.id.okButton);
                                String strRemoteUrl = APRemoteConfig.getInstance().getString(APContant.tip_url);
                                titleView.setText(Html.fromHtml(strRemoteTitle));
                                contentView.setText(Html.fromHtml(strRemoteText));
                                contentView.setMovementMethod(LinkMovementMethod.getInstance());
                                okButton.setText(strRemoteBtnText);
                                okButton.setOnClickListener(v -> {
                                    dialog.dismiss();
                                    if (!TextUtils.isEmpty(strRemoteUrl)) {
                                        Matcher matcher = Patterns.WEB_URL.matcher(strRemoteUrl);
                                        if (matcher.find()) {
                                            Uri uri = Uri.parse(matcher.group());
                                            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                                            activity.startActivity(intent);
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

    public static boolean rp_tryShowTip(APMainActivity activity) {
        boolean bRet = false;
        String strText = APMMKVUtils.getString(APContant.rp_tip_content, "");
        String strRemoteTitle = APRemoteConfig.getInstance().getString(APContant.rp_tip_title);
        String strRemoteText = APRemoteConfig.getInstance().getString(APContant.rp_tip_content);
        String strRemoteBtnText = APRemoteConfig.getInstance().getString(APContant.rp_tip_btn_text);
        long minVerCode = APRemoteConfig.getInstance().getLong(APContant.rp_tip_min_vcode);
        long maxVerCode = APRemoteConfig.getInstance().getLong(APContant.rp_tip_max_vcode);
        long curVerCode = APCustomUtils.getVerCode();
        if (curVerCode < minVerCode || curVerCode > maxVerCode) {
            return bRet;
        }
        if (!TextUtils.isEmpty(strRemoteText) && !TextUtils.isEmpty(strRemoteTitle) && !TextUtils.isEmpty(strRemoteBtnText)) {
            if (!strText.equals(strRemoteText)) {
                bRet = true;
                APMainApp.getApp().postDelayed(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed() && activity.mIsFront) {
                        APMMKVUtils.putString(APContant.rp_tip_content, strRemoteText);
                        APReportUtils.getInstance().report(APContant.rp_tip_show, null);

                        try {
                            showMiddleDialog(activity, R.layout.aa_dialog_tips, (dialog, view) -> {
                                dialog.setCancelable(APRemoteConfig.getInstance().getBoolean(APContant.rp_tip_iscancel));
                                TextView titleView = view.findViewById(R.id.titleView);
                                TextView contentView = view.findViewById(R.id.contentView);
                                Button okButton = view.findViewById(R.id.okButton);
                                String strRemoteUrl = APRemoteConfig.getInstance().getString(APContant.rp_tip_url);
                                titleView.setText(Html.fromHtml(strRemoteTitle));
                                contentView.setText(Html.fromHtml(strRemoteText));
                                contentView.setMovementMethod(LinkMovementMethod.getInstance());
                                okButton.setText(strRemoteBtnText);
                                okButton.setOnClickListener(v -> {
                                    dialog.dismiss();
                                    if (!TextUtils.isEmpty(strRemoteUrl)) {
                                        Matcher matcher = Patterns.WEB_URL.matcher(strRemoteUrl);
                                        if (matcher.find()) {
                                            Uri uri = Uri.parse(matcher.group());
                                            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                                            activity.startActivity(intent);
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
            View inflate = LayoutInflater.from(APMainApp.getApp()).inflate(R.layout.aa_toast_layout, null);
            ((TextView) inflate.findViewById(R.id.toast_tv)).setText(Html.fromHtml(text));
            Toast toast = new Toast(APMainApp.getApp());
            toast.setGravity(gravity, 0, 0);
            toast.setDuration(duration);
            toast.setView(inflate);
            toast.show();
        } catch (Throwable e) {
        }
    }

    public static void showGameExitDlg(APMainActivity activity) {
        try {
            String strRemoteTitle = APRemoteConfig.getInstance().getString(APContant.gamestart_exit_title);
            String strRemoteText = APRemoteConfig.getInstance().getString(APContant.gamestart_exit_content);
            String strRemoteBtnText = APRemoteConfig.getInstance().getString(APContant.gamestart_exit_btn_text);

            showMiddleDialog(activity, R.layout.aa_dialog_tips, (dialog, view) -> {
                dialog.setCancelable(false);
                TextView titleView = view.findViewById(R.id.titleView);
                TextView contentView = view.findViewById(R.id.contentView);
                Button okButton = view.findViewById(R.id.okButton);
                String strRemoteUrl = APRemoteConfig.getInstance().getString(APContant.gamestart_exit_url);
                titleView.setText(Html.fromHtml(strRemoteTitle));
                contentView.setText(Html.fromHtml(strRemoteText));
                contentView.setMovementMethod(LinkMovementMethod.getInstance());
                okButton.setText(strRemoteBtnText);
                okButton.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (!TextUtils.isEmpty(strRemoteUrl)) {
                        Matcher matcher = Patterns.WEB_URL.matcher(strRemoteUrl);
                        if (matcher.find()) {
                            Uri uri = Uri.parse(matcher.group());
                            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                            activity.startActivity(intent);
                        }
                    }
                    APReportUtils.getInstance().report(APContant.gamestart_exit, null);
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

    public static void showStartChooseDlg(APMainActivity activity) {
        try {
            showMiddleDialog(activity, R.layout.aa_dialog_startchoose, (dialog, view) -> {
                dialog.setCancelable(true);
                TextView titleView = view.findViewById(R.id.titleView);
                TextView contentView = view.findViewById(R.id.contentView);
                Button outButton = view.findViewById(R.id.outButton);
                Button inButton = view.findViewById(R.id.inButton);
                CheckBox checkBox = view.findViewById(R.id.checkbox);
                titleView.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.startchoose_title)));
                contentView.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.startchoose_content)));
                outButton.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.startchoose_outbtn)));
                inButton.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.startchoose_inbtn)));
                checkBox.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.startchoose_cbx)));

                outButton.setOnClickListener(v -> {
                    dialog.dismiss();
                    APMMKVUtils.putLong(APContant.startchoose_gametype, 0);
                    activity.startGameByType(0);
                });
                inButton.setOnClickListener(v -> {
                    if (APCustomUtils.isPay() || APRemoteConfig.getInstance().isTryVip()) {
                        dialog.dismiss(); // 仅在VIP时消失
                        APMMKVUtils.putLong(APContant.startchoose_gametype, 1);
                        activity.startGameByType(1);
                    } else {
                        Intent intent = new Intent(activity, APVPremiumActivity.class);
                        intent.putExtra("source", APContant.main_page_launch_game);
                        activity.startActivity(intent);
                        APReportUtils.getInstance().report(APContant.launch_continue_dialog_try_premium, null);
                    }
                });
                checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    APMMKVUtils.putBoolean(APContant.startchoose_noprompt, isChecked);
                });
            });
        } catch (Exception e) {
            //
        }
    }

    public static void showRateDlg(Context context) {
        try {
            APMMKVUtils.putBoolean(APContant.recommend_rating, true);
            APReportUtils.getInstance().report(APContant.rating_dialog_star_click, null);
            showMiddleDialog(context, R.layout.aa_dialog_ratting, (dialog, view) -> {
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
                        APReportUtils.getInstance().report(APContant.rating_dialog_gp_button_show, null);
                        APDlgCtrlUtils.onRateUs(context);
                    } else {
                        APReportUtils.getInstance().report(APContant.rating_dialog_feedback_button_show, null);
                        APDlgCtrlUtils.onFeedBack(context);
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
        DisplayMetrics metrics = APMainApp.getApp().getResources().getDisplayMetrics();
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, metrics);
    }

    private static void onRateUs(Context context) {
        String pkgName = "com.gy.assistpro";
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
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"guoyun198705@gmail.com"});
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
