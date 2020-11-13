package com.hj.aimassist.ext;



import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;

import com.gy.aimassist.R;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.view.AAHighlightRippleButton;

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
        intent.putExtra(Intent.EXTRA_TEXT, "important: not change mail's title");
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
}
