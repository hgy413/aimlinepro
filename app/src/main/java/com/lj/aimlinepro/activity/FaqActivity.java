package com.lj.aimlinepro.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.lj.aimlinepro.R;
import com.lj.aimlinepro.utils.CustomUtils;
import com.jaeger.library.StatusBarUtil;

public class FaqActivity extends AppCompatActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, FaqActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.activity_faq);
        TextView textView = findViewById(R.id.tv_version);
        textView.setText("Version: " + CustomUtils.getVersionName(this));

        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }
}
