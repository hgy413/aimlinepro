package com.lj.aimlinepro.bill;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APReportUtils;

public class APVPremiumActivity extends APBasePremiumActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        APReportUtils.getInstance().report(APContant.premium_page_show, bundle);
    }
}
