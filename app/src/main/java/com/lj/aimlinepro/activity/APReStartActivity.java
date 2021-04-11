package com.lj.aimlinepro.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;

public class APReStartActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = new Intent(this, APMainActivity.class);
        intent.putExtra("action", "reStart");
        startActivity(intent);
        finish();
        overridePendingTransition(0, 0);
    }
}