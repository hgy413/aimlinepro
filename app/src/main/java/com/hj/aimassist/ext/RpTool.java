package com.hj.aimassist.ext;



import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.anjlab.android.iab.v3.TransactionDetails;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.gy.aimassist.R;
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.data.AADataBase;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.view.AAHighlightRippleButton;

import java.util.ArrayList;
import java.util.List;

public class RpTool {
    private static final String TAG = "RpTool";

    public static void showGiftBox(AAMainActivity activity) {
        try {
            if (!AADataBase.getInstance().isValid()) {
                AADlgCtrlUtils.showToast("Only For VIP, please pay first!");
                return;
            }

            if (AACustomUtils.isAppInstalled(AAMainApp.getApp(), AADataBase.getInstance().mRpPkgName)) {
                openExistRpPkg(activity, AADataBase.getInstance().mRpPkgName);
                return;
            }

            AADlgCtrlUtils.showMiddleDialog(activity, R.layout.aa_giftbox_confirm, (dialog, view) -> {
                AAHighlightRippleButton btnSendMail = view.findViewById(R.id.btnSendMail);
                EditText etKey = view.findViewById(R.id.etKey);
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                Button buttonRight = view.findViewById(R.id.buttonRight);
                buttonRight.setVisibility(View.GONE);
                btnSendMail.setOnClickListener(v -> sendKeyMail(activity, AADataBase.getInstance().mDetails, AADataBase.getInstance().mAndroidId));
                String matchKey = String.format("%08x", AADataBase.getInstance().mAndroidId.hashCode());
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
            builder.setMessage("open rp?");
            builder.addButton("Open",
                    activity.getResources().getColor(R.color.p_button_text_color),
                    activity.getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        ResolveInfo resoveInfo = AACustomUtils.getResoveInfo(pkgName);
                        String name = resoveInfo.activityInfo.name;
                        Intent intent = new Intent(Intent.ACTION_MAIN);
                        intent.addCategory(Intent.CATEGORY_LAUNCHER);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                        intent.setComponent(new ComponentName(pkgName, name));
                        try {
                            activity.startActivity(intent);
                        } catch (Throwable e) {
                            AAMLog.e(TAG, e.toString());
                        }
                    });
            builder.addButton("Uninstall",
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
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"kguo99469@gmail.com"});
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
