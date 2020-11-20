package com.hj.aimassist.utils;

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

import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.bill.AAVPremiumActivity;

import java.util.regex.Matcher;

public class AADlgCtrlUtils {

    public static void showToast(String text) {
        showToast(text, 80, 1);
    }

    public static boolean tryShowTip(AAMainActivity activity) {
        if (!AAMainApp.getApp().isMainApp()) {
            return rp_tryShowTip(activity);
        }
        boolean bRet = false;
        String strText = AAMMKVUtils.getString(AAContant.tip_content, "");
        String strRemoteTitle = AARemoteConfig.getInstance().getString(AAContant.tip_title);
        String strRemoteText = AARemoteConfig.getInstance().getString(AAContant.tip_content);
        String strRemoteBtnText = AARemoteConfig.getInstance().getString(AAContant.tip_btn_text);
        long minVerCode = AARemoteConfig.getInstance().getLong(AAContant.tip_min_vcode);
        long maxVerCode = AARemoteConfig.getInstance().getLong(AAContant.tip_max_vcode);
        long curVerCode = AACustomUtils.getVerCode();
        if (curVerCode < minVerCode || curVerCode > maxVerCode) {
            return bRet;
        }
        if (!TextUtils.isEmpty(strRemoteText) && !TextUtils.isEmpty(strRemoteTitle) && !TextUtils.isEmpty(strRemoteBtnText)) {
            if (!strText.equals(strRemoteText)) {
                bRet = true;
                AAMainApp.getApp().postDelayed(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed() && activity.mIsFront) {
                        AAMMKVUtils.putString(AAContant.tip_content, strRemoteText);
                        AAReportUtils.getInstance().report(AAContant.tip_show, null);

                        try {
                            showMiddleDialog(activity, R.layout.aa_dialog_tips, (dialog, view) -> {
                                dialog.setCancelable(AARemoteConfig.getInstance().getBoolean(AAContant.tip_iscancel));
                                TextView titleView = view.findViewById(R.id.titleView);
                                TextView contentView = view.findViewById(R.id.contentView);
                                Button okButton = view.findViewById(R.id.okButton);
                                String strRemoteUrl = AARemoteConfig.getInstance().getString(AAContant.tip_url);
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

    public static boolean rp_tryShowTip(AAMainActivity activity) {
        boolean bRet = false;
        String strText = AAMMKVUtils.getString(AAContant.rp_tip_content, "");
        String strRemoteTitle = AARemoteConfig.getInstance().getString(AAContant.rp_tip_title);
        String strRemoteText = AARemoteConfig.getInstance().getString(AAContant.rp_tip_content);
        String strRemoteBtnText = AARemoteConfig.getInstance().getString(AAContant.rp_tip_btn_text);
        long minVerCode = AARemoteConfig.getInstance().getLong(AAContant.rp_tip_min_vcode);
        long maxVerCode = AARemoteConfig.getInstance().getLong(AAContant.rp_tip_max_vcode);
        long curVerCode = AACustomUtils.getVerCode();
        if (curVerCode < minVerCode || curVerCode > maxVerCode) {
            return bRet;
        }
        if (!TextUtils.isEmpty(strRemoteText) && !TextUtils.isEmpty(strRemoteTitle) && !TextUtils.isEmpty(strRemoteBtnText)) {
            if (!strText.equals(strRemoteText)) {
                bRet = true;
                AAMainApp.getApp().postDelayed(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed() && activity.mIsFront) {
                        AAMMKVUtils.putString(AAContant.rp_tip_content, strRemoteText);
                        AAReportUtils.getInstance().report(AAContant.rp_tip_show, null);

                        try {
                            showMiddleDialog(activity, R.layout.aa_dialog_tips, (dialog, view) -> {
                                dialog.setCancelable(AARemoteConfig.getInstance().getBoolean(AAContant.rp_tip_iscancel));
                                TextView titleView = view.findViewById(R.id.titleView);
                                TextView contentView = view.findViewById(R.id.contentView);
                                Button okButton = view.findViewById(R.id.okButton);
                                String strRemoteUrl = AARemoteConfig.getInstance().getString(AAContant.rp_tip_url);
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
            View inflate = LayoutInflater.from(AAMainApp.getApp()).inflate(R.layout.aa_toast_layout, null);
            ((TextView) inflate.findViewById(R.id.toast_tv)).setText(Html.fromHtml(text));
            Toast toast = new Toast(AAMainApp.getApp());
            toast.setGravity(gravity, 0, 0);
            toast.setDuration(duration);
            toast.setView(inflate);
            toast.show();
        } catch (Throwable e) {
        }
    }

    public static void showGameExitDlg(AAMainActivity activity) {
        try {
            String strRemoteTitle = AARemoteConfig.getInstance().getString(AAContant.gamestart_exit_title);
            String strRemoteText = AARemoteConfig.getInstance().getString(AAContant.gamestart_exit_content);
            String strRemoteBtnText = AARemoteConfig.getInstance().getString(AAContant.gamestart_exit_btn_text);

            showMiddleDialog(activity, R.layout.aa_dialog_tips, (dialog, view) -> {
                dialog.setCancelable(false);
                TextView titleView = view.findViewById(R.id.titleView);
                TextView contentView = view.findViewById(R.id.contentView);
                Button okButton = view.findViewById(R.id.okButton);
                String strRemoteUrl = AARemoteConfig.getInstance().getString(AAContant.gamestart_exit_url);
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
                    AAReportUtils.getInstance().report(AAContant.gamestart_exit, null);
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

    public static void showStartChooseDlg(AAMainActivity activity) {
        try {
            showMiddleDialog(activity, R.layout.aa_dialog_startchoose, (dialog, view) -> {
                dialog.setCancelable(true);
                TextView titleView = view.findViewById(R.id.titleView);
                TextView contentView = view.findViewById(R.id.contentView);
                Button outButton = view.findViewById(R.id.outButton);
                Button inButton = view.findViewById(R.id.inButton);
                CheckBox checkBox = view.findViewById(R.id.checkbox);
                titleView.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.startchoose_title)));
                contentView.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.startchoose_content)));
                outButton.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.startchoose_outbtn)));
                inButton.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.startchoose_inbtn)));
                checkBox.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.startchoose_cbx)));

                outButton.setOnClickListener(v -> {
                    dialog.dismiss();
                    AAMMKVUtils.putLong(AAContant.startchoose_gametype, 0);
                    activity.startGameByType(0);
                });
                inButton.setOnClickListener(v -> {
                    if (AACustomUtils.isPay() || AARemoteConfig.getInstance().isTryVip()) {
                        dialog.dismiss(); // 仅在VIP时消失
                        AAMMKVUtils.putLong(AAContant.startchoose_gametype, 1);
                        activity.startGameByType(1);
                    } else {
                        Intent intent = new Intent(activity, AAVPremiumActivity.class);
                        intent.putExtra("source", AAContant.main_page_launch_game);
                        activity.startActivity(intent);
                        AAReportUtils.getInstance().report(AAContant.launch_continue_dialog_try_premium, null);
                    }
                });
                checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    AAMMKVUtils.putBoolean(AAContant.startchoose_noprompt, isChecked);
                });
            });
        } catch (Exception e) {
            //
        }
    }

    public static void showRateDlg(Context context) {
        try {
            AAMMKVUtils.putBoolean(AAContant.recommend_rating, true);
            AAReportUtils.getInstance().report(AAContant.rating_dialog_star_click, null);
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
                        AAReportUtils.getInstance().report(AAContant.rating_dialog_gp_button_show, null);
                        AADlgCtrlUtils.onRateUs(context);
                    } else {
                        AAReportUtils.getInstance().report(AAContant.rating_dialog_feedback_button_show, null);
                        AADlgCtrlUtils.onFeedBack(context);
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
        DisplayMetrics metrics = AAMainApp.getApp().getResources().getDisplayMetrics();
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, metrics);
    }

    private static void onRateUs(Context context) {
        String pkgName = context.getPackageName();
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
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"kguo99469@gmail.com"});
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
