package com.eballtool.aimexpert.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.jaeger.library.StatusBarUtil;

public class SettingActivity extends AppCompatActivity {

    public static void start(Context context) {
        Intent intent = new Intent(context, SettingActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.ae_activity_setting);

        TextView textView = findViewById(R.id.tv_version);
        textView.setText(CustomUtils.getVersionName(this));

        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }
}