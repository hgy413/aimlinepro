package com.lj.aimlinepro.view;

import android.content.Context;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.lj.aimlinepro.R;
import com.lj.aimlinepro.APRemoteConfig;
import com.lj.aimlinepro.utils.APContant;

public class APVIPIntroView extends FrameLayout {
    private APHighlightRippleButton mSubBtn;
    private TextView mPayDesc;
    private APHighlightRippleButton mOneTimeBtn;
    private TextView mOneTimePayDesc;
    private VIPCallback mListener;

    public interface VIPCallback {
        void onPayViClick();
        void onPayOneTimeClick();

        void onCloseClick();
    }

    public APVIPIntroView(@NonNull Context context) {
        super(context);
        init();
    }

    public APVIPIntroView(@NonNull Context context, @Nullable AttributeSet attrs) {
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

        mPayDesc = findViewById(R.id.payment_description);
        mPayDesc.setLinksClickable(true);
        mPayDesc.setMovementMethod(LinkMovementMethod.getInstance());
        mPayDesc.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.premium_game_description)));
        mSubBtn = inflate.findViewById(R.id.try_btn);
        mSubBtn.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.premium_game_button_text)));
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
            mOneTimeBtn.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.premium_onetime_text)));
            mOneTimePayDesc.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.premium_onetime_description)));
            mOneTimeBtn.setOnClickListener(v -> {
                if (mListener != null) {
                    mListener.onPayOneTimeClick();
                }
            });
        }

        try {
            ((TextView)findViewById(R.id.tv_premium_safe)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.remote_premium_safe)));
            ((TextView)findViewById(R.id.tv_premium_auto_lengthen)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.remote_premium_auto_lengthen)));
            ((TextView)findViewById(R.id.tv_premium_bank_shot)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.remote_premium_bank_shot)));
        } catch (Exception e) {
            //
        }
    }
}
