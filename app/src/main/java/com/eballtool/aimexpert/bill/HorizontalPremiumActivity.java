package com.eballtool.aimexpert.bill;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.ReportUtils;
import com.jaeger.library.StatusBarUtil;

public class HorizontalPremiumActivity extends BasePremiumActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, HorizontalPremiumActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        intent.putExtra("source", "in_game");
        try {
            context.startActivity(intent);
        } catch (Throwable ignore) {
            //
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        ReportUtils.getInstance().report(Contant.premium_page_show, bundle);
    }
}
