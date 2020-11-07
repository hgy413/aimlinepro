package com.hj.aimassist.process.ui;

import android.content.Context;
import android.graphics.PixelFormat;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.gy.aimassist.R;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAWindowManagerUtils;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AAMMKVUtils;

public class AABallIntroView extends AABaseFloatingView {

    public BallIntroViewListener mListener;
    private int mHeiPixels;

    public interface BallIntroViewListener {
        void ballBubbleClose();
        void ballBubbleClick();
    }

    public AABallIntroView(@NonNull Context context) {
        super(context);
        View inflate = FrameLayout.inflate(context, R.layout.aa_view_floating_ball_intro, this);
        mHeiPixels = AACustomUtils.getHeightPixels(getContext());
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
        mLayoutParams.x = AACustomUtils.getWidthPixels(context) - AACustomUtils.dip2px(context, 186f);
        mLayoutParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        // no limit适用于超出屏幕的情况，若添加此flag需要增加边界检测逻辑
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        mLayoutParams.type = AAWindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 0x800033;
    }

    @Override
    public void showOrHideView() {
        String saveLocation = AAMMKVUtils.getString(AAContant.saved_location, "");
        Context context = getContext();
        if (!TextUtils.isEmpty(saveLocation) && saveLocation.contains("_")) {
            mLayoutParams.y = ((int)(Float.parseFloat(saveLocation.split("_")[1]) * ((float) mHeiPixels) - ((float) AACustomUtils.dip2px(context, 66f))));
        } else {
            mLayoutParams.y = (mHeiPixels * 2 / 3) - AACustomUtils.dip2px(context, 66f);
        }
        super.showOrHideView();
    }
}
