package com.hj.aimassist.norecord;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.res.XmlResourceParser;
import android.graphics.Point;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;

import com.aimassist.ae.R;
import com.aimassist.ae.client.core.AAEngine;
import com.aimassist.ae.norecord.EBallDataNative;
import com.alibaba.fastjson.JSON;
import com.hj.aimassist.utils.AAMLog;

public class LineFragment extends Fragment {

    private LineView mLineView;
    private View mView;
    private int mScreenWidth;
    private int mScreenHeight;
    private float[] mPosArr = new float[16];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        final XmlResourceParser parser = AAEngine.get().getContext().getResources().getLayout(R.layout.guide);
        try {
            return inflater.inflate(parser, container, false);
        } finally {
            parser.close();
        }
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mView = view;
        Context context = AAEngine.get().getContext();

        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Point point = new Point();
        wm.getDefaultDisplay().getRealSize(point);

        mScreenWidth = Math.max(point.x, point.y);
        mScreenHeight = Math.min(point.x, point.y);

        getActivityWidthAndHeight();

        refreshLine();
    }

    private void getActivityWidthAndHeight() {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        final View decorView = activity.getWindow().getDecorView();

        ViewTreeObserver observer = decorView.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                decorView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                final int width = decorView.getMeasuredWidth();
                final int height = decorView.getMeasuredHeight();

                //Log.e("MyTest", "activity width:" + width + ", height = " + height);

                if (width > 0 && height > 0) {
                    mScreenWidth = width;
                    mScreenHeight = height;
                }
            }
        });
    }

    private void refreshLine() {
        String json = EBallDataNative.getEBallPos((float) mScreenWidth, (float) mScreenHeight);
        try {
            if (!TextUtils.isEmpty(json)) {
                //Log.e("MyTest", "json:" + json);
                final int per = 100000;
                EBallData ballBean = JSON.parseObject(json, EBallData.class);

                double f1 = ballBean.getBall().getA().getX2() - ballBean.getBall().getA().getX1();
                double f2 = ballBean.getBall().getA().getY2() - ballBean.getBall().getA().getY1();

                double aEndX = ballBean.getBall().getA().getX1() + f1 * per;
                double aEndY = ballBean.getBall().getA().getY1() + f2 * per;

                // 击球后白球的方向线（不包括白球遇到边上）
                mPosArr[0] = (float) ballBean.getBall().getA().getX2();
                mPosArr[1] = (float) ballBean.getBall().getA().getY2();
                mPosArr[2] = (float) aEndX;
                mPosArr[3] = (float) aEndY;

                ////////////////////////////////////////////////////////////////////////////////

                f1 = ballBean.getBall().getB().getX2() - ballBean.getBall().getB().getX1();
                f2 = ballBean.getBall().getB().getY2() - ballBean.getBall().getB().getY1();

                double bEndX = ballBean.getBall().getB().getX1() + f1 * per;
                double bEndY = ballBean.getBall().getB().getY1() + f2 * per;

                // 击球后被击球的方向线
                mPosArr[4] = (float) ballBean.getBall().getB().getX2();
                mPosArr[5] = (float) ballBean.getBall().getB().getY2();
                mPosArr[6] = (float) bEndX;
                mPosArr[7] = (float) bEndY;
                if (mLineView == null) {
                    if (mPosArr[4] == mPosArr[6] && mPosArr[5] == mPosArr[7]) {
                    } else {
                        mLineView = new LineView(getActivity());
                        ViewGroup.LayoutParams layoutParams =
                                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT);
                        ((ViewGroup) mView).addView(mLineView, layoutParams);
                    }
                }

                ////////////////////////////////////////////////////////////////////////////////
                // 如果白球遇到边上，白球的反射线
                mPosArr[8] = (float) ballBean.getBall().getRebound().getX1();
                mPosArr[9] = (float) ballBean.getBall().getRebound().getY1();
                mPosArr[10] = (float) ballBean.getBall().getRebound().getX2();
                mPosArr[11] = (float) ballBean.getBall().getRebound().getY2();

                ////////////////////////////////////////////////////////////////////////////////

                f1 = ballBean.getBall().getBallBRebound().getX2() - ballBean.getBall().getBallBRebound().getX1();
                f2 = ballBean.getBall().getBallBRebound().getY2() - ballBean.getBall().getBallBRebound().getY1();

                double bREndX = ballBean.getBall().getBallBRebound().getX1() + f1 * per;
                double bREndY = ballBean.getBall().getBallBRebound().getY1() + f2 * per;

                // 击球后被击球的方向线的二次反射线
                mPosArr[12] = (float) ballBean.getBall().getBallBRebound().getX1();
                mPosArr[13] = (float) ballBean.getBall().getBallBRebound().getY1();

                mPosArr[14] = (float) bREndX;
                mPosArr[15] = (float) bREndY;

                ////////////////////////////////////////////////////////////////////////////////

                if (mLineView != null) {
                    mLineView.clearLinePts();
                    mLineView.setLinePts(mPosArr);
                    mLineView.invalidate();
                }
            } else {
                if (mLineView != null) {
                    mLineView.clearLinePts();
                    mLineView.invalidate();
                }
            }
        } catch (Throwable e) {
            AAMLog.e("", e.toString());
            if (mLineView != null) {
                mLineView.clearLinePts();
                mLineView.invalidate();
            }
        }

        getView().postDelayed(new Runnable() {
            @Override
            public void run() {
                refreshLine();
            }
        }, 20);
    }
}

