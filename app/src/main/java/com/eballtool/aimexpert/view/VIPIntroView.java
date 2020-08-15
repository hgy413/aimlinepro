package com.eballtool.aimexpert.view;

import android.content.Context;
import android.text.Html;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.utils.Contant;

import java.io.File;

import cn.jzvd.JzvdStd;

public class VIPIntroView extends FrameLayout {
    private HighlightRippleButton mSubBtn;
    private TextView mPayDesc;
    private HighlightRippleButton mOneTimeBtn;
    private TextView mOneTimePayDesc;
    private VIPCallback mListener;
    private JzvdStd mStd;

    public interface VIPCallback {
        void onPayViClick();
        void onPayOneTimeClick();

        void onCloseClick();
    }

    public VIPIntroView(@NonNull Context context) {
        super(context);
        init();
    }

    public VIPIntroView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public void setListener(VIPCallback listener) {
        this.mListener = listener;
    }

    public void onPause() {

    }

    private void init() {
        View inflate = LayoutInflater.from(getContext()).inflate(R.layout.ae_view_premium, null);
        addView(inflate);

        mStd = findViewById(R.id.video_player);
        if (mStd != null) {
            try {
                File file = new File(MainApp.getApp().getFilesDir(), "demo.mp4");
                mStd.setUp(file.getAbsolutePath(), "");
                mStd.posterImageView.setImageResource(R.drawable.ae_video_cover);
                mStd.fullscreenButton.setVisibility(View.INVISIBLE);
                mStd.startVideo();
            } catch (Exception e) {
                //
            }
        }

        mPayDesc = findViewById(R.id.payment_description);
        mPayDesc.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contant.premium_game_description)));
        mSubBtn = inflate.findViewById(R.id.try_btn);
        mSubBtn.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contant.premium_game_button_text)));
        mSubBtn.setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onPayViClick();
            }
        });
        inflate.findViewById(R.id.close).setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onCloseClick();
            }
        });

        mOneTimeBtn = findViewById(R.id.onetime_pay_btn);
        mOneTimePayDesc = findViewById(R.id.onetime_payment_description);
        if (mOneTimeBtn != null && mOneTimePayDesc != null) {// 游戏内横屏没有
            mOneTimeBtn.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contant.premium_onetime_text)));
            mOneTimePayDesc.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contant.premium_onetime_description)));
            mOneTimeBtn.setOnClickListener(v -> {
                if (mListener != null) {
                    mListener.onPayOneTimeClick();
                }
            });
        }
    }
}
