package com.eballtool.aimexpert.bill;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.ReportUtils;

public class VerticalPremiumActivity extends BasePremiumActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setFullScreenMode(this);
        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        ReportUtils.getInstance().report(Contant.premium_page_show, bundle);
    }
}
