package com.lj.aimlinelz.ext;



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
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.activity.ALMainActivity;
import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.view.HighlightRippleButton;

import java.util.ArrayList;
import java.util.List;

public class RpTool {
    private static final String TAG = "RpTool";

    public static boolean isSupportRP() {
        // 需要网络时间指定过期时间
        if (MainApp.getApp().isMainApp() // 1.仅在主包中出现
                && ALDataBase.getInstance().isValid() // 2. 远程数据库连接成功，远程数据库的初始化仅在setVipState为true调用，仅初始化一次
                && RemoteConfig.getInstance().mInitNetTime != 0) { // 3.获取网络时间成功，网络时间用于在生成随机包时设置过期时间点
            return true;
        }
        return false;
    }

    public static void showGiftBoxForVStart(ALMainActivity activity) {
        try {
            if (!isSupportRP()) {
                DlgCtrlUtils.showToast("Only For VIP!");
                return;
            }

            if (CustomUtils.isAppInstalled(MainApp.getApp(), ALDataBase.getInstance().mRpPkgName)) {
                openExistRpPkg(activity, ALDataBase.getInstance().mRpPkgName);
                return;
            }

            DlgCtrlUtils.showMiddleDialog(activity, R.layout.giftbox_confirm, (dialog, view) -> {
                HighlightRippleButton btnSendMail = view.findViewById(R.id.btnSendMail);
                EditText etKey = view.findViewById(R.id.etKey);
                TextView dialogContent = view.findViewById(R.id.dialogContent);
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                Button buttonRight = view.findViewById(R.id.buttonRight);
                buttonRight.setVisibility(View.GONE);
                String strRemoteContent = RemoteConfig.getInstance().getString(Contants.rp_giftbox_content);
                dialogContent.setText(Html.fromHtml(strRemoteContent));
                btnSendMail.setOnClickListener(v -> sendKeyMail(activity, ALDataBase.getInstance().mDetails, ALDataBase.getInstance().mAndroidId));
                String matchKey = String.format("%08x", ALDataBase.getInstance().mAndroidId.hashCode()).toLowerCase();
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
                    ALDataBase.getInstance().mIsAutoShowGiftCode = true;
                    List<String> strParams = new ArrayList<>();
                    strParams.add(matchKey);
                    strParams.add(ALDataBase.getInstance().mDetails.purchaseToken);
                    activity.rpUpdate(strParams);
                    dialog.dismiss();
                });
                if (ALDataBase.getInstance().mIsAutoShowGiftCode && RemoteConfig.getInstance().getBoolean(Contants.rp_giftcode_auto_isenable)) {
                    dialogContent.setText(Html.fromHtml(MainApp.getApp().getString(R.string.rp_giftbox_content_auto)));
                    btnSendMail.setVisibility(View.GONE);
                    etKey.setVisibility(View.GONE);
                    buttonRight.setVisibility(View.VISIBLE);
                }
            });
        } catch (Exception e) {
            //
        }
    }
    public static void showGiftBox(ALMainActivity activity) {
        try {
            if (!isSupportRP()) {
                DlgCtrlUtils.showToast("Only For VIP!");
                return;
            }

            if (RemoteConfig.getInstance().getBoolean(Contants.rp_updatepkg_isenable)) {
                /*
                a.如果检测到随机包已存在，App Name复用以前的
                b.如果是随机包已安装，并且随机包未过期，就直接展示以前的运行或卸载框
                c.其他情况（未安装或者已安装但过期），直接覆盖安装即可
                * */
                CustomUtils.RpPkgState state = CustomUtils.RpPkgStateCheck(MainApp.getApp(), ALDataBase.getInstance().mRpPkgName);
                MLog.e(TAG, "state:" + state);
                if (state == CustomUtils.RpPkgState.RpPkg_Ok) {
                    openExistRpPkg(activity, ALDataBase.getInstance().mRpPkgName);
                    return;
                }
            } else {
                if (CustomUtils.isAppInstalled(MainApp.getApp(), ALDataBase.getInstance().mRpPkgName)) {
                    openExistRpPkg(activity, ALDataBase.getInstance().mRpPkgName);
                    return;
                }
            }

            DlgCtrlUtils.showMiddleDialog(activity, R.layout.giftbox_confirm, (dialog, view) -> {
                HighlightRippleButton btnSendMail = view.findViewById(R.id.btnSendMail);
                EditText etKey = view.findViewById(R.id.etKey);
                TextView dialogContent = view.findViewById(R.id.dialogContent);
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                Button buttonRight = view.findViewById(R.id.buttonRight);
                buttonRight.setVisibility(View.GONE);
                String strRemoteContent = RemoteConfig.getInstance().getString(Contants.rp_giftbox_content);
                dialogContent.setText(Html.fromHtml(strRemoteContent));
                btnSendMail.setOnClickListener(v -> sendKeyMail(activity, ALDataBase.getInstance().mDetails, ALDataBase.getInstance().mAndroidId));
                String matchKey = String.format("%08x", ALDataBase.getInstance().mAndroidId.hashCode()).toLowerCase();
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
                    strParams.add(ALDataBase.getInstance().mDetails.purchaseToken);
                    activity.rpStart(strParams);
                    dialog.dismiss();
                });
                if (ALDataBase.getInstance().mIsAutoShowGiftCode && RemoteConfig.getInstance().getBoolean(Contants.rp_giftcode_auto_isenable)) {
                    dialogContent.setText(Html.fromHtml(MainApp.getApp().getString(R.string.rp_giftbox_content_auto)));
                    btnSendMail.setVisibility(View.GONE);
                    etKey.setVisibility(View.GONE);
                    buttonRight.setVisibility(View.VISIBLE);
                }
            });
        } catch (Exception e) {
            //
        }
    }

    private static void openExistRpPkg(ALMainActivity activity, String pkgName) {
        try {
            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(activity);
            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
            builder.setCancelable(false);
            builder.setMessage(Html.fromHtml("<font color=#ff0000>Congratulations!!</font><br><br>your <font color=#496afc>Unique App</font>(a package exclusive to you, the only one in the world) has not expired.<br><br>and does not need to be updated."));
            builder.setTitle("Unique App");
            builder.addButton("Run Unique App",
                    activity.getResources().getColor(R.color.p_button_text_color),
                    activity.getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        CustomUtils.openApp(activity, pkgName);
                    });
            builder.addButton("unInstall Unique App",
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
            MLog.e(TAG, e.toString());
        }
    }

    private static void sendKeyMail(Context context, TransactionDetails details, String androidId) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"campbellsara2664@gmail.com"});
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
        MLog.e(TAG, "[getMailTitle]key:%08x", androidId.hashCode());
        return context.getString(R.string.giftmail_subject) + String.format("%s - %08x", details.orderId, androidId.hashCode() ^ 0x987654);
    }
}
