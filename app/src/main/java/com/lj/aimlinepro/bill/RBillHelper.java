package com.lj.aimlinepro.bill;

import android.app.Activity;
import android.content.Intent;

import com.anjlab.android.iab.v3.TransactionDetails;
import com.lj.aimlinepro.cmd.proxy.RBillProxy;

public class RBillHelper {
    public static IBilling getBill() {
        return RBilling.getInstance();
    }

    public static IBilling getBill2() {
        return RBillProxy.getInstance();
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
        TransactionDetails getTransactionDetails();
    }
}
