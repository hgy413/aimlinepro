package com.eballtool.aimexpert.bill;

import android.app.Activity;
import android.content.Intent;

import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.utils.Contant;

public class RBillHelper {

    public static long paytype = -1;
    public static IBilling getBill() {
        if (paytype == -1) { // 只初始化一次，防止RemoteConfig后台变化了
            paytype = RemoteConfig.getInstance().getLong(Contant.premium_pay_type);
        }
        if (paytype == 0) {
            return RBilling.getInstance();
        } else {
            return R2Billing.getInstance();
        }
    }

    public interface IBillingListener {
        // 购买成功后的回调
        void onPurchaseSuccessed(String productId);

        // 检测是否已购买的回调
        void onVipCheck(boolean isVip);
    }

    public interface IBilling {
        void initBill();
        void setBillingListener(IBillingListener listener);
        void payVip(Activity activity, RBillHelper.IBillingListener listener);
        void payOneTime(Activity activity, RBillHelper.IBillingListener listener);
        void consumeOneTime(Activity activity, RBillHelper.IBillingListener listener); // 仅用于debug测试消耗永久VIP
        boolean handleActivityResult(int requestCode, int resultCode, Intent data);
    }
}
