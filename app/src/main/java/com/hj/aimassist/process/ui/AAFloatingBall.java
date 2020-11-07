package com.hj.aimassist.process.ui;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAWindowManagerUtils;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AAMMKVUtils;

import static android.view.MotionEvent.ACTION_DOWN;
import static android.view.MotionEvent.ACTION_MOVE;
import static android.view.MotionEvent.ACTION_UP;

public class AAFloatingBall extends AABaseFloatingView {
    private ImageView mImgFloatball;
    private boolean mIsEnableMove;
    private boolean mIsBeginDrag;
    private float mTouchSlop;
    private float mStartRawY;
    private float mEndRawY;
    private float mDeltaRawY;
    private int mHeiPixels;

    public AAFloatingBall(@NonNull Context context) {
        super(context);
        mIsEnableMove = true;
        mImgFloatball = FrameLayout.inflate(context, R.layout.aa_view_floating_ball, this).findViewById(R.id.floating_ball_iv);
        mTouchSlop = (float) ViewConfiguration.get(getContext()).getScaledTouchSlop();
        mHeiPixels = AACustomUtils.getHeightPixels(getContext());
        setFloatballDrawable();
    }

    public boolean isBeginDrag() {
        return this.mIsBeginDrag;
    }

    public void setMoveEnable(boolean isEnableMove) {
        mIsEnableMove = isEnableMove;
    }

    @Override
    public void initLayoutParams() {
        mLayoutParams = new WindowManager.LayoutParams();
        mLayoutParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        // no limit适用于超出屏幕的情况，若添加此flag需要增加边界检测逻辑
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        mLayoutParams.type = AAWindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 53;
        mHeiPixels = AACustomUtils.getHeightPixels(getContext());
        String saveLocation = AAMMKVUtils.getString(AAContant.saved_location, "");
        if (!TextUtils.isEmpty(saveLocation) && saveLocation.contains("_")) {
            mLayoutParams.y = (int)(Float.parseFloat(saveLocation.split("_")[1]) * (float) mHeiPixels);
        } else {
            mLayoutParams.y = mHeiPixels * 2 / 3;
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (!mIsEnableMove) {
            return super.dispatchTouchEvent(ev);
        }
        int action = ev.getAction();
        if (action == ACTION_DOWN) {
            mIsBeginDrag = false;
            mStartRawY = ev.getRawY();
            mEndRawY = mStartRawY;
        } else if (action == ACTION_UP) {
            new Handler().postDelayed(() -> mIsBeginDrag = false, 1000L);
            AAMMKVUtils.putString(AAContant.saved_location,
                    ((float) mLayoutParams.x) / ((float) AACustomUtils.getWidthPixels(getContext())) + "_" + ((float) mLayoutParams.y) / ((float) mHeiPixels));
        } else if (action == ACTION_MOVE) {
            mDeltaRawY = ev.getRawY() - mEndRawY;
            mEndRawY = ev.getRawY();
            if (!mIsBeginDrag) {
                if (Math.abs(ev.getRawY() - mStartRawY) > mTouchSlop) {
                    mIsBeginDrag = true;
                }
            }

            if (mIsBeginDrag) {
                mLayoutParams.y = mLayoutParams.y + (int) mDeltaRawY;
                if (mLayoutParams.y < 0) {
                    mLayoutParams.y = 0;
                }
                if (mLayoutParams.y > mHeiPixels - getHeight()) {
                    mLayoutParams.y = mHeiPixels - getHeight();
                }
                updateView();
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    public void setFloatballDrawable() {
        AAMainApp.getApp().post(() -> {
            if (!AAMainApp.getApp().getAppState().mIsScreenshotState) {
                mImgFloatball.setImageResource(R.drawable.aa_floatingball_warning);
            } else if (AACustomUtils.isEnableTrackLine()) {
                mImgFloatball.setImageResource(R.drawable.aa_floating_ball_on);
            } else {
                mImgFloatball.setImageResource(R.drawable.aa_floatingball_off);
            }
        });
    }
}
