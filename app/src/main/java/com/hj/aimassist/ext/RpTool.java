package com.hj.aimassist.ext;



import com.gy.aimassist.R;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.utils.AADlgCtrlUtils;

public class RpTool {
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

            });
        } catch (Exception e) {
            //
        }
    }
}
