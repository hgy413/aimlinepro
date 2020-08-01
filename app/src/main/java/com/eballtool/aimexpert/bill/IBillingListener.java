package com.eballtool.aimexpert.bill;

public interface IBillingListener {
    // 购买成功后的回调
    void onPurchaseSuccessed(String productId);

    // 检测是否已购买的回调
    void onVipCheck(boolean isVip);
}
