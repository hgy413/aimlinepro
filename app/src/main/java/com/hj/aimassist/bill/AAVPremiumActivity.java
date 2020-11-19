package com.hj.aimassist.bill;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AAReportUtils;

public class AAVPremiumActivity extends AABasePremiumActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        AAReportUtils.getInstance().report(AAContant.premium_page_show, bundle);
    }
}
