package com.hj.aimassist.view;

import android.content.Context;
import android.text.Html;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.utils.AAContant;

import java.io.File;

import cn.jzvd.JzvdStd;

public class AAVIPIntroView extends FrameLayout {
    private AAHighlightRippleButton mSubBtn;
    private TextView mPayDesc;
    private AAHighlightRippleButton mOneTimeBtn;
    private TextView mOneTimePayDesc;
    private VIPCallback mListener;
    private JzvdStd mStd;

    public interface VIPCallback {
        void onPayViClick();
        void onPayOneTimeClick();

        void onCloseClick();
    }

    public AAVIPIntroView(@NonNull Context context) {
        super(context);
        init();
    }

    public AAVIPIntroView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public void setListener(VIPCallback listener) {
        this.mListener = listener;
    }

    public void onPause() {

    }

    private void init() {
        View inflate = LayoutInflater.from(getContext()).inflate(R.layout.aa_view_premium, null);
        addView(inflate);

        mStd = findViewById(R.id.video_player);
        if (mStd != null) {
            try {
                File file = new File(AAMainApp.getApp().getFilesDir(), "show.mp4");
                mStd.setUp(file.getAbsolutePath(), "");
                mStd.posterImageView.setImageResource(R.drawable.aa_video_cover);
                mStd.fullscreenButton.setVisibility(View.INVISIBLE);
                mStd.startVideo();
            } catch (Exception e) {
                //
            }
        }

        mPayDesc = findViewById(R.id.payment_description);
        mPayDesc.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.premium_game_description)));
        mSubBtn = inflate.findViewById(R.id.try_btn);
        mSubBtn.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.premium_game_button_text)));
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
            mOneTimeBtn.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.premium_onetime_text)));
            mOneTimePayDesc.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.premium_onetime_description)));
            mOneTimeBtn.setOnClickListener(v -> {
                if (mListener != null) {
                    mListener.onPayOneTimeClick();
                }
            });
        }

        try {
            ((TextView)findViewById(R.id.tv_premium_safe)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.remote_premium_safe)));
            ((TextView)findViewById(R.id.tv_premium_auto_lengthen)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.remote_premium_auto_lengthen)));
            ((TextView)findViewById(R.id.tv_premium_bank_shot)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.remote_premium_bank_shot)));
        } catch (Exception e) {
            //
        }
    }
}
