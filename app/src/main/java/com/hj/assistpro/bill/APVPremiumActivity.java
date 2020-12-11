package com.hj.assistpro.bill;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APReportUtils;

public class APVPremiumActivity extends APBasePremiumActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        APReportUtils.getInstance().report(APContant.premium_page_show, bundle);
    }
}
