package com.lj.aimlinelz.norecord;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.res.XmlResourceParser;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.RectF;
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

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.VirtualEngineCall;
import com.aimline.pro.norecord.BallDataNative;
import com.alibaba.fastjson.JSON;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.norecord.BallData.BallBean.LineBean;
import com.lj.aimlinelz.norecord.calcLineHelper.calcLineData;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;

public class LineFragment extends Fragment {
    private static final String TAG = "LineFragment";
    private LineView mLineView;
    private View mView;
    private int mScreenWidth;
    private int mScreenHeight;
    private float[] mPosArr = new float[16];
    private float[] mWhitePosArr = new float[4];

    private Handler mHandler;
    private boolean mIsFullMode = false; // 默认不开启
    private boolean mIsEnableTraceline = true;
    private boolean mIsSupportRefect = true;
    private boolean mIsSupportThreeLines = true;
    private boolean mIsSupportFourLines = true;
    private int miLineStyle; // 0为thin 1为normal 2为bold
    private String mEBallNoRecordJson; // 取得一次后就不再获取
    private int miEBallNoRecordRet = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        final XmlResourceParser parser = PCore.get().getContext().getResources().getLayout(R.layout.guide);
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
        Context context = PCore.get().getContext();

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

    // 返回的x1 y1是遇到边上的坐标，x2, y2为二次反射的终点坐标，和linB的x1,y1成对称关系
    private LineBean parsePt(RectF rcFrame, LineBean lineP, float radius) {
        LineBean lineRet = new LineBean();
        try {
            if (!rcFrame.isEmpty() && (lineP.getX1() != lineP.getX2() || lineP.getY1() != lineP.getY2())) {
                // 2.计算角度, 和NDK比较，发现sin值和NDK刚好相反，cos和NDK一样，所以sin都加个-号
                // 右上角 后面就是line到右上角的对角线长度
                float sin_b_rightTop = (float) ((lineP.getY1() - rcFrame.top) / Math.sqrt(Math.pow(rcFrame.top - lineP.getY1(), 2) + Math.pow(rcFrame.right - lineP.getX1(), 2)));
                float cos_b_rightTop = (float) ((rcFrame.right - lineP.getX1()) / Math.sqrt(Math.pow(rcFrame.top - lineP.getY1(), 2) + Math.pow(rcFrame.right - lineP.getX1(), 2)));

                // 右下角
                float sin_b_rightBottom = (float) ((lineP.getY1() - rcFrame.bottom) / Math.sqrt(Math.pow(rcFrame.bottom - lineP.getY1(), 2) + Math.pow(rcFrame.right - lineP.getX1(), 2)));
                float cos_b_rightBottom = (float) ((rcFrame.right - lineP.getX1()) / Math.sqrt(Math.pow(rcFrame.bottom - lineP.getY1(), 2) + Math.pow(rcFrame.right - lineP.getX1(), 2)));

                //左下角
                float sin_b_leftBottom = (float) ((lineP.getY1() - rcFrame.bottom) / Math.sqrt(Math.pow(rcFrame.left - lineP.getX1(), 2) + Math.pow(rcFrame.bottom - lineP.getY1(), 2)));
                float cos_b_leftBottom = (float) ((rcFrame.left - lineP.getX1()) / Math.sqrt(Math.pow(rcFrame.left - lineP.getX1(), 2) + Math.pow(rcFrame.bottom - lineP.getY1(), 2)));

                //左上角
                float sin_b_leftTop = (float) ((lineP.getY1() - rcFrame.top) / Math.sqrt(Math.pow(rcFrame.left - lineP.getX1(), 2) + Math.pow(rcFrame.top - lineP.getY1(), 2)));
                float cos_b_leftTop = (float) ((rcFrame.left - lineP.getX1()) / Math.sqrt(Math.pow(rcFrame.left - lineP.getX1(), 2) + Math.pow(rcFrame.top - lineP.getY1(), 2)));

                //            Log.e("hgy413",
                //                    "sin_b_rightTop:" + sin_b_rightTop + " cos_b_rightTop:" + cos_b_rightTop +
                //                            " sin_b_rightBottom:" + sin_b_rightBottom + " cos_b_rightBottom:" + cos_b_rightBottom +
                //                            " sin_b_leftBottom:" + sin_b_leftBottom + " cos_b_leftBottom:" + cos_b_leftBottom
                //                            + " sin_b_leftTop:" + sin_b_leftTop + " cos_b_leftTop:" + cos_b_leftTop);

                // 发现sin值和NDK刚好相反,同样tan和ctan也是和NDK相反，所以三者都都加个-号
                float cos_b = (float) ((lineP.getX2() - lineP.getX1()) / Math.sqrt(Math.pow(lineP.getX2() - lineP.getX1(), 2) + Math.pow(lineP.getY2() - lineP.getY1(), 2)));
                float sin_b = (float) ((lineP.getY1() - lineP.getY2()) / Math.sqrt(Math.pow(lineP.getX2() - lineP.getX1(), 2) + Math.pow(lineP.getY2() - lineP.getY1(), 2)));
                float tan_b = (float) ((lineP.getY1() - lineP.getY2()) / (lineP.getX2() - lineP.getX1()));
                float ctan_b = (float) ((lineP.getX1() - lineP.getX2()) / (lineP.getY2() - lineP.getY1()));

                // Log.e("hgy413", "cos_b:" + cos_b + " sin_b:" + sin_b + " tan_b:" + tan_b + " ctan_b:" + ctan_b);
                if (lineP.getY2() - lineP.getY1() < 0.0) { // 箭头向左边
                    if (cos_b > cos_b_leftTop && cos_b < cos_b_rightTop) { // 上边界
                        // Log.e("hgy413", "触碰上边界");
                        lineRet.setX1((float) (-ctan_b * (rcFrame.top - lineP.getY1()) + lineP.getX1()));
                        lineRet.setY1(rcFrame.top);
                        if (((lineRet.getX1() > rcFrame.left + 1.5*radius) && lineRet.getX1() < (rcFrame.left + rcFrame.width() / 2 - 1.5*radius))
                                || ((lineRet.getX1() > (rcFrame.left + rcFrame.width() / 2 + 1.5*radius)) && (lineRet.getX1() < rcFrame.right - 1.5*radius))
                        ) { // 在球框边上的，不设置二次反射
                            lineRet.setX2(lineRet.getX1() * 2 - lineP.getX1());
                            lineRet.setY2(lineP.getY1());
                        } else {
                            lineRet.setX2(lineRet.getX1());
                            lineRet.setY2(lineRet.getY1());
                        }
                    }
                } else { // 箭头向左边
                    if (cos_b > cos_b_leftBottom && cos_b < cos_b_rightBottom) { // 下边界
                        // Log.e("hgy413", "触碰下边界");
                        lineRet.setX1(-ctan_b * (rcFrame.bottom - lineP.getY1()) + lineP.getX1());
                        lineRet.setY1(rcFrame.bottom);
                        if (((lineRet.getX1() > rcFrame.left + 1.5*radius) && lineRet.getX1() < (rcFrame.left + rcFrame.width() / 2 - 1.5*radius))
                                || ((lineRet.getX1() > (rcFrame.left + rcFrame.width() / 2 + 1.5*radius)) && (lineRet.getX1() < rcFrame.right - 1.5*radius))
                        ) { // 在球框边上的，不设置二次反射
                            lineRet.setX2(lineRet.getX1() * 2 - lineP.getX1());
                            lineRet.setY2(lineP.getY1());
                        }else {
                            lineRet.setX2(lineRet.getX1());
                            lineRet.setY2(lineRet.getY1());
                        }
                    }
                }
                if (lineP.getX2() - lineP.getX1() > 0.0) { // 箭头向上方
                    if (sin_b > sin_b_rightBottom && sin_b < sin_b_rightTop) { // 右边界
                        // Log.e("hgy413", "触碰右边界");
                        lineRet.setX1(rcFrame.right);
                        lineRet.setY1((rcFrame.right - lineP.getX1()) * -tan_b + lineP.getY1());
                        if ((lineRet.getY1() < rcFrame.bottom - 1.5*radius) && (lineRet.getY1() > rcFrame.top + 1.5*radius)) { // 在球框边上的，不设置二次反射
                            lineRet.setX2(lineP.getX1());
                            lineRet.setY2(lineRet.getY1() * 2 - lineP.getY1());
                        } else {
                            lineRet.setX2(lineRet.getX1());
                            lineRet.setY2(lineRet.getY1());
                        }
                    }
                } else {// 箭头向下方
                    if (sin_b > sin_b_leftBottom && sin_b < sin_b_leftTop) { // 左边界
                        // Log.e("hgy413", "触碰左边界");
                        lineRet.setX1(rcFrame.left);
                        lineRet.setY1((rcFrame.left - lineP.getX1()) * -tan_b + lineP.getY1());
                        if ((lineRet.getY1() < rcFrame.bottom - 1.5*radius) && (lineRet.getY1() > rcFrame.top + 1.5*radius)) { // 在球框边上的，不设置二次反射
                            lineRet.setX2(lineP.getX1());
                            lineRet.setY2(lineRet.getY1() * 2 - lineP.getY1());
                        } else {
                            lineRet.setX2(lineRet.getX1());
                            lineRet.setY2(lineRet.getY1());
                        }
                    }
                }
            }
        } catch (Exception e) {
            //
        }
        return lineRet;
    }

    private void refreshLine() {
        if (mIsFullMode && mIsEnableTraceline) {
            for (int i=0; i<16; i++) {
                mPosArr[i] = 0;
            }
            for (int i=0; i<4; i++) {
                mWhitePosArr[i] = 0;
            }
            String json = BallDataNative.getEBallPos((float) mScreenWidth, (float) mScreenHeight);
            try {
                if (!TextUtils.isEmpty(json)) {
                    if (mLineView == null) {
                        mLineView = new LineView(getActivity());
                        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                        ((ViewGroup) mView).addView(mLineView, layoutParams);
                    }

                    // Log.e("MyTest", "json:" + json);
                    BallData ballBean = JSON.parseObject(json, BallData.class);
                    LineBean lineFrame = ballBean.getBall().getFrame();
                    RectF rcFrame = new RectF();
                    rcFrame.set(lineFrame.getX1(), lineFrame.getY2(), lineFrame.getX2(), lineFrame.getY1());
                    LineBean lineBase = ballBean.getBall().getG();
                    LineBean lineB = ballBean.getBall().getB();
                    LineBean lineH = ballBean.getBall().getH();
                    LineBean lineRebound = ballBean.getBall().getRebound();
                    if (!rcFrame.isEmpty() && (!lineB.isDot() || !lineRebound.isDot())) { // 四线反射
                        savePadFrameData(rcFrame);
                        PointF centerPoint = new PointF(lineBase.getX2(), lineBase.getY2()); // lineB的起点可能和lineFrame靠得太近，所以导致线走反向，所以取它的内部延长线的一个点做计算
                        PointF touchPoint = new PointF(lineB.getX2(), lineB.getY2());
                        if (!lineRebound.isDot()) {
                            centerPoint.set(lineRebound.getX1(), lineRebound.getY1());
                            touchPoint.set(lineRebound.getX2(), lineRebound.getY2());
                        }

                        // 1.第一个坐标延长到边框上
                        calcLineData oneLineData = calcLineHelper.calcTouchFramePoint(centerPoint, touchPoint, rcFrame);
                        mPosArr[0] = centerPoint.x;
                        mPosArr[1] = centerPoint.y;
                        mPosArr[2] = oneLineData.mPoint.x;
                        mPosArr[3] = oneLineData.mPoint.y;
                        if (mIsSupportRefect && calcLineHelper.isCanReflect(oneLineData, rcFrame, mLineView.getRadius())) { // 1次反射
                            try {
                                float oneAngle = calcLineHelper.calcAngle(centerPoint, touchPoint);
                                int local_type = lineB.isDot() ? 4 : 2;

                                float lineAngle = calcLineHelper.calcAngle(new PointF(lineBase.getX1(), lineBase.getY1()), new PointF(lineBase.getX2(), lineBase.getY2()));
                                float shortLneAngle = oneAngle;
                                float oneReflectAngle = calcLineHelper.calcReflectionAngle_Direct(oneAngle, oneLineData.mType, local_type, lineH.getX1(), lineH.getY1());
                                centerPoint.set(mPosArr[2], mPosArr[3]);
                                calcLineData twoLineData = calcLineHelper.calcTouchFramePoint(centerPoint, oneReflectAngle, rcFrame);
                                mPosArr[4] = mPosArr[2];
                                mPosArr[5] = mPosArr[3];
                                mPosArr[6] = twoLineData.mPoint.x;
                                mPosArr[7] = twoLineData.mPoint.y;

                                if (mIsSupportThreeLines && calcLineHelper.isCanReflect(twoLineData, rcFrame, mLineView.getRadius())) { // 2次反射
                                    try {
                                        float twoAngle = calcLineHelper.calcAngle(centerPoint, twoLineData.mPoint);
                                        float twoReflectAngle = calcLineHelper.calcReflectionAngle(twoAngle, twoLineData.mType, 3, lineAngle,shortLneAngle);
                                        centerPoint.set(mPosArr[6], mPosArr[7]);
                                        calcLineData threeLineData = calcLineHelper.calcTouchFramePoint(centerPoint, twoReflectAngle, rcFrame);
                                        mPosArr[8] = mPosArr[6];
                                        mPosArr[9] = mPosArr[7];
                                        mPosArr[10] = threeLineData.mPoint.x;
                                        mPosArr[11] = threeLineData.mPoint.y;

                                        try {
                                            if (mIsSupportFourLines && calcLineHelper.isCanReflect(threeLineData, rcFrame, mLineView.getRadius())) { // 3次反射
                                                float threeAngle = calcLineHelper.calcAngle(centerPoint, threeLineData.mPoint);
                                                float threeReflectAngle = calcLineHelper.calcReflectionAngle(threeAngle, threeLineData.mType, 5, lineAngle,shortLneAngle);
                                                centerPoint.set(mPosArr[10], mPosArr[11]);
                                                calcLineData fourLineData = calcLineHelper.calcTouchFramePoint(centerPoint, threeReflectAngle, rcFrame);
                                                mPosArr[12] = mPosArr[10];
                                                mPosArr[13] = mPosArr[11];
                                                mPosArr[14] = fourLineData.mPoint.x;
                                                mPosArr[15] = fourLineData.mPoint.y;
                                            }
                                        } catch (Throwable e) { // 第四次反射
                                            //
                                        }
                                    } catch (Throwable e) { // mIsSupportThreeLines
                                        //
                                    }
                                }
                            } catch (Throwable e) { // mIsSupportRefect
                                //
                            }
                        }
                    }

                    // 2.画白球的二次反射线
                    LineBean lineWhite = ballBean.getBall().getA();
                    if (!rcFrame.isEmpty() && !lineWhite.isDot()) {
                        PointF centerPoint = new PointF(lineWhite.getX1(), lineWhite.getY1());
                        PointF touchPoint = new PointF(lineWhite.getX2(), lineWhite.getY2());
                        calcLineData oneLineData = calcLineHelper.calcTouchFramePoint(centerPoint, touchPoint, rcFrame);
                        mWhitePosArr[0] = centerPoint.x;
                        mWhitePosArr[1] = centerPoint.y;
                        mWhitePosArr[2] = oneLineData.mPoint.x;
                        mWhitePosArr[3] = oneLineData.mPoint.y;
                    }

                    if (mLineView != null) {
                        mLineView.clearLinePts();
                        mLineView.setFrameRect(rcFrame);
                        mLineView.setLinePts(mPosArr, mWhitePosArr);
                        mLineView.invalidate();
                    }
                } else {
                    if (mLineView != null) {
                        mLineView.clearLinePts();
                        mLineView.invalidate();
                    }
                }
            } catch (Throwable e) {
                Log.e("MyTest", e.toString());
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
                    miEBallNoRecordRet = BallDataNative.setEBallData(PCore.get().getContext(),mEBallNoRecordJson);
                    Log.e(TAG, "remote record ret:" + miEBallNoRecordRet);
                }
            }
            bundle.putString("method", "getNoRecordCtrl");
            Bundle ret = VirtualEngineCall.invoke(bundle);
            mIsFullMode = ret.getBoolean(Contants.vafullmode_lines);
            mIsEnableTraceline = ret.getBoolean(Contants.lengthen_trackline);
            mIsSupportRefect = ret.getBoolean(Contants.bank_shot);
            mIsSupportThreeLines = ret.getBoolean(Contants.three_lines);
            mIsSupportFourLines = ret.getBoolean(Contants.four_lines);
            miLineStyle = ret.getInt(Contants.guideline_style);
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

    boolean mIsSaveFrameData = false;
    private void savePadFrameData(RectF rcFrame) {
        try {
            if (!rcFrame.isEmpty() && mIsSaveFrameData == false && CustomUtils.isTablet()) {
                mIsSaveFrameData = true;
                Bundle bundle = new Bundle();
                bundle.putString("rcFrame", JSON.toJSONString(rcFrame));
                bundle.putString("method", "savePadFrameData");
                VirtualEngineCall.invoke(bundle);
            }
        } catch (Exception e) {
            //
        }
    }
}

