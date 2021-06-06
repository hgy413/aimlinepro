package com.lj.test;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.lj.aimlinelz.R;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.view.HighlightRippleButton;


public class TestActivity extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = "MainActivity";
    private HighlightRippleButton mStartGameBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);
        initView();
        reflashUI();
    }

    private void initView() {
        mStartGameBtn = findViewById(R.id.start_game_btn);
        mStartGameBtn.setOnClickListener(this);
    }

    private void reflashUI() {
        boolean isGameInstall = CustomUtils.isAppInstalled(this, Contants.EBALL_PKGNAME);
        if (isGameInstall) {
            mStartGameBtn.setText(getString(R.string.start_game));
        } else {
            mStartGameBtn.setText(getString(R.string.install_game));
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.start_game_btn: {
                startGame();
            }
            break;
        }
    }

    private void startGame() {
        if (!checkGameEnv()) {
            return;
        }

        realStartGame();
    }

    private void realStartGame() {
        VBoxManager.getInstance().startGameInVbest(this);
    }

    private boolean checkGameEnv() {
        boolean isGameInstall = CustomUtils.isAppInstalled(this, Contants.EBALL_PKGNAME);
        if (!isGameInstall) {
            AlertDialog alertDialog = new AlertDialog.Builder(this)
                    .setMessage(getString(R.string.app_not_found))
                    .setPositiveButton(getString(R.string.download), (dialog, which) -> {
                        // 跳转到安装
                        CustomUtils.launchAppMarketAction(this, Contants.EBALL_PKGNAME, "", "");
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .create();
            alertDialog.show();
            return false;
        }
        return true;
    }
}