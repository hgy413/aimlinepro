package com.hj.assistpro.norecord;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.res.XmlResourceParser;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;

import com.aimassist.pro.R;
import com.aimassist.pro.client.core.AAEngine;
import com.aimassist.pro.client.ipc.VirtualEngineCall;
import com.aimassist.pro.norecord.EBallDataNative;
import com.alibaba.fastjson.JSON;
import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APMLog;

public class LineFragment extends Fragment {
    private static final String TAG = "LineFragment";
    private LineView mLineView;
    private View mView;
    private int mScreenWidth;
    private int mScreenHeight;
    private float[] mPosArr = new float[16];

    private Handler mHandler;
    private boolean mIsFullMode = false; // 默认不开启
    private boolean mIsEnableTraceline = true;
    private boolean mIsSupportRefect = true;
    private int miLineStyle; // 0为thin 1为normal 2为bold
    private String mEBallNoRecordJson; // 取得一次后就不再获取
    private int miEBallNoRecordRet = 0;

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
        mHandler = new Handler(Looper.myLooper());
        Context context = AAEngine.get().getContext();

        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Point point = new Point();
        wm.getDefaultDisplay().getRealSize(point);

        mScreenWidth = Math.max(point.x, point.y);
        mScreenHeight = Math.min(point.x, point.y);

        getActivityWidthAndHeight();

        refreshLine();
        reflashCtrl();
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
        if (mIsFullMode && mIsEnableTraceline) {
            for (int i=0; i<16; i++) {
                mPosArr[i] = 0;
            }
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

                    ////////////////////////////////////////////////////////////////////////////////
                    // 如果白球遇到边上，白球的反射线
                    if (mIsSupportRefect) {
                        mPosArr[8] = (float) ballBean.getBall().getRebound().getX1();
                        mPosArr[9] = (float) ballBean.getBall().getRebound().getY1();
                        mPosArr[10] = (float) ballBean.getBall().getRebound().getX2();
                        mPosArr[11] = (float) ballBean.getBall().getRebound().getY2();
                    }
                    if (mLineView == null) {
                        if ((mPosArr[4] == mPosArr[6] && mPosArr[5] == mPosArr[7]) // 击球后被击球的方向线不存在 并且
                                && (mPosArr[8] == mPosArr[9] && mPosArr[10] == mPosArr[11])) { // 白球遇到边上，白球的反射线也不存在
                        } else {
                            mLineView = new LineView(getActivity());
                            ViewGroup.LayoutParams layoutParams =
                                    new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT);
                            ((ViewGroup) mView).addView(mLineView, layoutParams);
                        }
                    }

                    ////////////////////////////////////////////////////////////////////////////////

                    f1 = ballBean.getBall().getBallBRebound().getX2() - ballBean.getBall().getBallBRebound().getX1();
                    f2 = ballBean.getBall().getBallBRebound().getY2() - ballBean.getBall().getBallBRebound().getY1();

                    double bREndX = ballBean.getBall().getBallBRebound().getX1() + f1 * per;
                    double bREndY = ballBean.getBall().getBallBRebound().getY1() + f2 * per;

                    // 击球后被击球的方向线的二次反射线
                    if (mIsSupportRefect) {
                        mPosArr[12] = (float) ballBean.getBall().getBallBRebound().getX1();
                        mPosArr[13] = (float) ballBean.getBall().getBallBRebound().getY1();

                        mPosArr[14] = (float) bREndX;
                        mPosArr[15] = (float) bREndY;
                    }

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
                APMLog.e("", e.toString());
            }
        }

        mHandler.postDelayed(() -> refreshLine(), 20);
    }

    private void reflashCtrl() {
        try {
            Bundle bundle = new Bundle();
            if (TextUtils.isEmpty(mEBallNoRecordJson)) {
                bundle.putBoolean("json", true); // 需要json
            } else {
                if (miEBallNoRecordRet != 1 // 在设置前已初始化
                        && miEBallNoRecordRet != 3 // 设置成功
                        && miEBallNoRecordRet != 4) { // 设置失败
                    miEBallNoRecordRet = EBallDataNative.setEBallData(mEBallNoRecordJson);
                    Log.e(TAG, "remote record ret:" + miEBallNoRecordRet);
                }
            }
            bundle.putString("method", "getNoRecordCtrl");
            Bundle ret = VirtualEngineCall.invoke(bundle);
            mIsFullMode = ret.getBoolean(APContant.vafullmode_lines);
            mIsEnableTraceline = ret.getBoolean(APContant.lengthen_trackline);
            mIsSupportRefect = ret.getBoolean(APContant.bank_shot);
            miLineStyle = ret.getInt(APContant.guideline_style);
            if (TextUtils.isEmpty(mEBallNoRecordJson)) {
                mEBallNoRecordJson = ret.getString("json"); // 尝试去取，对面也只尝试传一次过来
                Log.e(TAG, mEBallNoRecordJson);
            }
            if (mLineView != null) {
                mLineView.setLineWidth(miLineStyle);
                if (!mIsEnableTraceline || !mIsFullMode) { // 清一次
                    mLineView.postDelayed(() -> {
                        mLineView.clearLinePts();
                        mLineView.invalidate();
                    }, 100);
                }
            }
        } catch (Exception e) {
            //
        }
        mHandler.postDelayed(() -> reflashCtrl(), 2000);
    }
}

