package com.hj.assistpro.bill;

import android.app.Activity;
import android.content.Intent;

import com.anjlab.android.iab.v3.TransactionDetails;
import com.hj.assistpro.cmd.proxy.RBillProxy;
import com.hj.assistpro.utils.APCustomUtils;

public class APRBillHelper {

    public static IBilling getBill() {
        if (APCustomUtils.getVerCode() <= 130) { // 让已付费用户可以查到原来的记录
            return APRBilling.getInstance();
        } else {
            return RBillProxy.getInstance();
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
        void payVip(Activity activity, APRBillHelper.IBillingListener listener);
        void payOneTime(Activity activity, APRBillHelper.IBillingListener listener);
        void consumeOneTime(Activity activity, APRBillHelper.IBillingListener listener); // 仅用于debug测试消耗永久VIP
        boolean handleActivityResult(int requestCode, int resultCode, Intent data);
        TransactionDetails getTransactionDetails();
    }
}
