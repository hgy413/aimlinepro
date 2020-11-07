package com.hj.aimassist.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.gy.aimassist.R;
import com.hj.aimassist.utils.AACustomUtils;
import com.jaeger.library.StatusBarUtil;

public class AAFaqActivity extends AppCompatActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, AAFaqActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.aa_activity_faq);
        TextView textView = findViewById(R.id.tv_version);
        textView.setText("Version: " + AACustomUtils.getVersionName(this));

        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }
}
