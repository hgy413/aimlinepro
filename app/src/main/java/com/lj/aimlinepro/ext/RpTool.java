package com.lj.aimlinepro.ext;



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
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.APRemoteConfig;
import com.lj.aimlinepro.activity.APMainActivity;
import com.lj.aimlinepro.data.APDataBase;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APDlgCtrlUtils;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.view.APHighlightRippleButton;

import java.util.ArrayList;
import java.util.List;

public class RpTool {
    private static final String TAG = "RpTool";

    public static boolean isSupportRP() {
        // 需要网络时间指定过期时间
        if (APMainApp.getApp().isMainApp() // 1.仅在主包中出现
                && APDataBase.getInstance().isValid() // 2. 远程数据库连接成功，远程数据库的初始化仅在setVipState为true调用，仅初始化一次
                && APRemoteConfig.getInstance().mInitNetTime != 0) { // 3.获取网络时间成功，网络时间用于在生成随机包时设置过期时间点
            return true;
        }
        return false;
    }

    public static void showGiftBox(APMainActivity activity) {
        try {
            if (!isSupportRP()) {
                APDlgCtrlUtils.showToast("Only For VIP!");
                return;
            }

            if (APCustomUtils.isAppInstalled(APMainApp.getApp(), APDataBase.getInstance().mRpPkgName)) {
                openExistRpPkg(activity, APDataBase.getInstance().mRpPkgName);
                return;
            }

            APDlgCtrlUtils.showMiddleDialog(activity, R.layout.aa_giftbox_confirm, (dialog, view) -> {
                APHighlightRippleButton btnSendMail = view.findViewById(R.id.btnSendMail);
                EditText etKey = view.findViewById(R.id.etKey);
                TextView dialogContent = view.findViewById(R.id.dialogContent);
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                Button buttonRight = view.findViewById(R.id.buttonRight);
                buttonRight.setVisibility(View.GONE);
                String strRemoteContent = APRemoteConfig.getInstance().getString(APContant.rp_giftbox_content);
                dialogContent.setText(Html.fromHtml(strRemoteContent));
                btnSendMail.setOnClickListener(v -> sendKeyMail(activity, APDataBase.getInstance().mDetails, APDataBase.getInstance().mAndroidId));
                String matchKey = String.format("%08x", APDataBase.getInstance().mAndroidId.hashCode()).toLowerCase();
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
                    strParams.add(APDataBase.getInstance().mDetails.purchaseToken);
                    activity.rpStart(strParams);
                    dialog.dismiss();
                });
            });
        } catch (Exception e) {
            //
        }
    }

    private static void openExistRpPkg(APMainActivity activity, String pkgName) {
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
                        APCustomUtils.openApp(activity, pkgName);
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
            APMLog.e(TAG, e.toString());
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
        APMLog.e(TAG, "[getMailTitle]key:%08x", androidId.hashCode());
        return context.getString(R.string.giftmail_subject) + String.format("%s - %08x", details.orderId, androidId.hashCode() ^ 0x987654);
    }
}
