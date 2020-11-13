package com.hj.aimassist.bill;

import android.app.Activity;
import android.content.Intent;

import com.anjlab.android.iab.v3.BillingProcessor;

public class AARBillHelper {

    public static IBilling getBill() {
        return AARBilling.getInstance();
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
        void payVip(Activity activity, AARBillHelper.IBillingListener listener);
        void payOneTime(Activity activity, AARBillHelper.IBillingListener listener);
        void consumeOneTime(Activity activity, AARBillHelper.IBillingListener listener); // 仅用于debug测试消耗永久VIP
        boolean handleActivityResult(int requestCode, int resultCode, Intent data);
        BillingProcessor getBP();
    }
}
