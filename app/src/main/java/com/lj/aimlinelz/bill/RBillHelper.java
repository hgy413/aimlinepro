package com.lj.aimlinelz.bill;

import android.app.Activity;
import android.content.Intent;

import com.anjlab.android.iab.v3.TransactionDetails;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.cmd.proxy.RBillProxy;
import com.lj.aimlinelz.utils.Contants;

public class RBillHelper {
    public static IBilling getBill() {
        return RBilling.getInstance();
    }


    static IBilling sBill2 = null;
    public static IBilling getBill2() {
        if (sBill2 == null) {
            if (RemoteConfig.getInstance().getBoolean(Contants.proxy_isenable)) {
                sBill2 = RBillProxy.getInstance();
            } else {
                sBill2 = RBilling.getInstance();
            }
        }
        return sBill2;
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
