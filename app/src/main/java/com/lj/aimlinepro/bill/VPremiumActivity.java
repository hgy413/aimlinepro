package com.lj.aimlinepro.bill;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.ReportUtils;

public class VPremiumActivity extends BasePremiumActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        ReportUtils.getInstance().report(Contants.premium_page_show, bundle);
    }
}
