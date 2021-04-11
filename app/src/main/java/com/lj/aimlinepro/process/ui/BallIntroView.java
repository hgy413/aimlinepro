package com.lj.aimlinepro.process.ui;

import android.content.Context;
import android.graphics.PixelFormat;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.lj.aimlinepro.R;
import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.CustomUtils;
import com.lj.aimlinepro.utils.MMKVUtils;
import com.lj.aimlinepro.utils.WindowManagerUtils;

public class BallIntroView extends BaseFloatingView {

    public BallIntroViewListener mListener;
    private int mHeiPixels;

    public interface BallIntroViewListener {
        void ballBubbleClose();
        void ballBubbleClick();
    }

    public BallIntroView(@NonNull Context context) {
        super(context);
        View inflate = inflate(context, R.layout.view_floating_ball_intro, this);
        mHeiPixels = CustomUtils.getHeightPixels(getContext());
        inflate.findViewById(R.id.close).setOnClickListener(v -> {
            removeView();
            if (mListener != null) {
                mListener.ballBubbleClose();
            }
        });

        inflate.setOnClickListener(v -> {
            removeView();
            if (mListener != null) {
                mListener.ballBubbleClick();
            }
        });
    }

    public void setBallIntroListener(BallIntroViewListener lister) {
        mListener = lister;
    }

    @Override
    public void initLayoutParams() {
        Context context = getContext();
        mLayoutParams = new WindowManager.LayoutParams();
        mLayoutParams.x = CustomUtils.getWidthPixels(context) - CustomUtils.dip2px(context, 186f);
        mLayoutParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        // no limit适用于超出屏幕的情况，若添加此flag需要增加边界检测逻辑
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        mLayoutParams.type = WindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 0x800033;
    }

    @Override
    public void showOrHideView() {
        String saveLocation = MMKVUtils.getString(Contants.saved_location, "");
        Context context = getContext();
        if (!TextUtils.isEmpty(saveLocation) && saveLocation.contains("_")) {
            mLayoutParams.y = ((int)(Float.parseFloat(saveLocation.split("_")[1]) * ((float) mHeiPixels) - ((float) CustomUtils.dip2px(context, 66f))));
        } else {
            mLayoutParams.y = (mHeiPixels * 2 / 3) - CustomUtils.dip2px(context, 66f);
        }
        super.showOrHideView();
    }
}
