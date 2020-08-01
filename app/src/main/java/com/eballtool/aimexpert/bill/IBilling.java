package com.eballtool.aimexpert.bill;

import android.app.Activity;

public interface IBilling {
    void initBill();
    void setBillingListener(IBillingListener listener);
    void payVip(Activity activity, IBillingListener listener);
}
