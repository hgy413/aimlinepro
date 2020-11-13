package com.hj.aimassist.ext;



import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.TransactionDetails;
import com.gy.aimassist.R;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.bill.AARBillHelper;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.view.AAHighlightRippleButton;

import java.util.List;
import java.util.Locale;

public class RpTool {
    private static final String TAG = "RpTool";
    public static void start(IRpListener listener) {
        repack(listener);
    }

    public static void repack(IRpListener listener) {
        new Thread() {
            RpSigner repackSigner = new RpSigner(listener);
        }.start();
    }

    public static void showGiftBox(AAMainActivity activity) {
        try {
            AADlgCtrlUtils.showMiddleDialog(activity, R.layout.aa_giftbox_confirm, (dialog, view) -> {
                AAHighlightRippleButton btnSendMail = view.findViewById(R.id.btnSendMail);
                btnSendMail.setOnClickListener(v ->
                                sendKeyMail(activity)
                        );
            });
        } catch (Exception e) {
            //
        }
    }

    private static void sendKeyMail(Context context) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"kguo99469@gmail.com"});
        intent.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.giftmail_subject) + getAndroidId(context));
        intent.putExtra(Intent.EXTRA_TEXT, getMailContent(context));
        intent.setType("text/html");
        intent.setPackage("com.google.android.gm");
        try {
            context.startActivity(Intent.createChooser(intent, "Send mail"));
        } catch (Exception e) {
            //
        }
    }

    public static String getAndroidId(Context context) {
        String ANDROID_ID = Settings.System.getString(context.getContentResolver(), Settings.System.ANDROID_ID);
        Log.e(TAG, "ANDROID_ID:" + ANDROID_ID);
        return ANDROID_ID;
    }

    public static String getMailContent(Context context) {
        TransactionDetails details = getPayInfo(context);
        if (details != null) {
            return String.format(Locale.US, "productId:\n%s\npurchased at:\n%s\norderId:\n%s\nToken:\n%s",
                    details.productId,
                    details.purchaseTime,
                    details.orderId,
                    details.purchaseToken);
        }
        return "";
    }

    public static TransactionDetails getPayInfo(Context context) {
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
