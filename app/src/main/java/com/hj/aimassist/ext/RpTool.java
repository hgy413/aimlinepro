package com.hj.aimassist.ext;



import android.content.Context;
import android.content.Intent;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.TransactionDetails;
import com.gy.aimassist.R;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.bill.AARBillHelper;
import com.hj.aimassist.utils.AAContant;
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
            final TransactionDetails details = getVipInfo(activity);
            final String androidId = AACustomUtils.getAndroidId(activity);
            if (details == null || TextUtils.isEmpty(details.purchaseToken) || TextUtils.isEmpty(androidId)) {
                AADlgCtrlUtils.showToast("Only For VIP, please pay first!");
                return;
            }

            AADlgCtrlUtils.showMiddleDialog(activity, R.layout.aa_giftbox_confirm, (dialog, view) -> {
                AAHighlightRippleButton btnSendMail = view.findViewById(R.id.btnSendMail);
                EditText etKey = view.findViewById(R.id.etKey);
                Button buttonLeft = view.findViewById(R.id.buttonLeft);
                Button buttonRight = view.findViewById(R.id.buttonRight);
                buttonRight.setVisibility(View.GONE);
                btnSendMail.setOnClickListener(v -> sendKeyMail(activity, details, androidId));
                String matchKey = String.format("%08x", androidId.hashCode());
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
                    strParams.add(details.purchaseToken);
                    activity.rpStart(strParams);
                    dialog.dismiss();
                });
            });
        } catch (Exception e) {
            //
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

    private static TransactionDetails getVipInfo(Context context) {
        BillingProcessor bp = AARBillHelper.getBill().getBP();
        try {
            if (bp != null) {
                bp.loadOwnedPurchasesFromGoogle();
                String premium_onetime_id = AARemoteConfig.getInstance().getString(AAContant.premium_onetime_id);
                if (bp.isPurchased(premium_onetime_id)) {
                    return bp.getSubscriptionTransactionDetails(premium_onetime_id);
                }
                List<String> checkSubsList = AARemoteConfig.getInstance().getCheckSubsList();
                for (String subName: checkSubsList) {
                    if (bp.isSubscribed(subName)) {
                        return bp.getSubscriptionTransactionDetails(subName);
                    }
                }
            }
        } catch (Exception e) {
            AAMLog.e(TAG, e.toString());
        }
        return null;
    }
}
