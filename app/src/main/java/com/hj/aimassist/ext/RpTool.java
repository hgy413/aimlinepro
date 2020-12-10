package com.hj.aimassist.ext;



import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.text.Editable;
import android.text.Html;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.anjlab.android.iab.v3.TransactionDetails;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.gy.aimassist.R;
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.data.AADataBase;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.view.AAHighlightRippleButton;

import java.util.ArrayList;
import java.util.List;

public class RpTool {
    private static final String TAG = "RpTool";

    public static boolean isSupportRP() {
        // 需要网络时间指定过期时间
        if (AAMainApp.getApp().isMainApp() // 1.仅在主包中出现
                && AADataBase.getInstance().isValid() // 2. 远程数据库连接成功，远程数据库的初始化仅在setVipState为true调用，仅初始化一次
                && AARemoteConfig.getInstance().mInitNetTime != 0) { // 3.获取网络时间成功，网络时间用于在生成随机包时设置过期时间点
            return true;
        }
        return false;
    }

    public static void showGiftBox(AAMainActivity activity) {
        try {
            if (!isSupportRP()) {
                AADlgCtrlUtils.showToast("Only For VIP!");
                return;
            }

            if (AACustomUtils.isAppInstalled(AAMainApp.getApp(), AADataBase.getInstance().mRpPkgName)) {
                openExistRpPkg(activity, AADataBase.getInstance().mRpPkgName);
                return;
            }

            AADlgCtrlUtils.showMiddleDialog(activity, R.layout.aa_giftbox_confirm, (dialog, view) -> {
                AAHighlightRippleButton btnSendMail = view.findViewById(R.id.btnSendMail);
                EditText etKey = view.findViewById(R.id.etKey);
                TextView dialogContent = view.findViewById(R.id.dialogContent);
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                Button buttonRight = view.findViewById(R.id.buttonRight);
                buttonRight.setVisibility(View.GONE);
                String strRemoteContent = AARemoteConfig.getInstance().getString(AAContant.rp_giftbox_content);
                dialogContent.setText(Html.fromHtml(strRemoteContent));
                btnSendMail.setOnClickListener(v -> sendKeyMail(activity, AADataBase.getInstance().mDetails, AADataBase.getInstance().mAndroidId));
                String matchKey = String.format("%08x", AADataBase.getInstance().mAndroidId.hashCode()).toLowerCase();
                etKey.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) { }

                    @Override
                    public void afterTextChanged(Editable editable) {
                        String strText = editable.toString();
                        boolean isKeyOk = false;
                        if (!TextUtils.isEmpty(strText)) {
                            try {
                                strText = strText.toLowerCase();
                                if (strText.contains(matchKey)) {
                                    isKeyOk = true;
                                }
                            } catch (NumberFormatException e) {
                                //
                            }
                        }
                        if (isKeyOk) {
                            buttonRight.setVisibility(View.VISIBLE);
                        } else {
                            buttonRight.setVisibility(View.GONE);
                        }
                    }
                });
                buttonLeft.setOnClickListener(v -> {
                    dialog.dismiss();
                });
                buttonRight.setOnClickListener(v -> {
                    List<String> strParams = new ArrayList<>();
                    strParams.add(matchKey);
                    strParams.add(AADataBase.getInstance().mDetails.purchaseToken);
                    activity.rpStart(strParams);
                    dialog.dismiss();
                });
            });
        } catch (Exception e) {
            //
        }
    }

    private static void openExistRpPkg(AAMainActivity activity, String pkgName) {
        try {
            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(activity);
            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
            builder.setCancelable(false);
            builder.setTitle("");
            builder.setMessage("open?");
            builder.addButton("Run",
                    activity.getResources().getColor(R.color.p_button_text_color),
                    activity.getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        AACustomUtils.openApp(activity, pkgName);
                    });
            builder.addButton("unInstall",
                    activity.getResources().getColor(R.color.s_button_text_color),
                    activity.getResources().getColor(R.color.s_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        RpHelper.uninstallPackage(activity, pkgName);
                    });
            builder.addButton("Cancel",
                    activity.getResources().getColor(R.color.s_button_text_color),
                    activity.getResources().getColor(R.color.s_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                    });
            builder.show();
        } catch (Resources.NotFoundException e) {
            AAMLog.e(TAG, e.toString());
        }
    }

    private static void sendKeyMail(Context context, TransactionDetails details, String androidId) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"guoyun198705@gmail.com"});
        intent.putExtra(Intent.EXTRA_SUBJECT, getMailTitle(context, details, androidId));
        intent.putExtra(Intent.EXTRA_TEXT, "");
        intent.setType("text/html");
        intent.setPackage("com.google.android.gm");
        try {
            context.startActivity(Intent.createChooser(intent, "Send mail"));
        } catch (Exception e) {
            //
        }
    }

    private static String getMailTitle(Context context, TransactionDetails details, String androidId) {
        AAMLog.e(TAG, "[getMailTitle]key:%08x", androidId.hashCode());
        return context.getString(R.string.giftmail_subject) + String.format("%s - %08x", details.orderId, androidId.hashCode() ^ 0x654321);
    }
}
