package com.lj.aimlinelz.norecord;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.res.XmlResourceParser;
import android.graphics.Point;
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
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.MLog;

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
    private BallData.BallBean.LineBean parsePt(RectF rcFrame, BallData.BallBean.LineBean lineP, float radius, int lineIndx) {
        BallData.BallBean.LineBean lineRet = new BallData.BallBean.LineBean();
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
                if (lineP.getY2() - lineP.getY1() < 0.0) {
                    if (cos_b > cos_b_leftTop && cos_b < cos_b_rightTop) { // lineRet的x1,x2落在上边界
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
                } else {
                    if (cos_b > cos_b_leftBottom && cos_b < cos_b_rightBottom) { // lineRet的x1,x2落在下边界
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
                if (lineP.getX2() - lineP.getX1() > 0.0) {
                    if (sin_b > sin_b_rightBottom && sin_b < sin_b_rightTop) {  // lineRet的x1,x2落在右边界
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
                    if (sin_b > sin_b_leftBottom && sin_b < sin_b_leftTop) { // lineRet的x1,x2落在左边界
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

                    //Log.e("MyTest", "json:" + json);
                    final int per = 100000;
                    BallData ballBean = JSON.parseObject(json, BallData.class);
                    BallData.BallBean.LineBean lineFrame = ballBean.getBall().getFrame();
                    RectF rcFrame = new RectF();
                    rcFrame.set((float) lineFrame.getX1(), (float) lineFrame.getY2(), (float) lineFrame.getX2(), (float) lineFrame.getY1());
                    BallData.BallBean.LineBean lineB = ballBean.getBall().getB();
                    BallData.BallBean.LineBean lineRebound = ballBean.getBall().getRebound();

                    // 1.画被击球的四次反射线 以及 画白球遇到边，白球的四次反射线
                    if (!rcFrame.isEmpty() && (!lineB.isDot() || !lineRebound.isDot())) { // 四线反射
                        if (!lineB.isDot()) {
                            mPosArr[0] = (float) lineB.getX2();
                            mPosArr[1] = (float) lineB.getY2();
                        } else {
                            mPosArr[0] = (float) lineRebound.getX1();
                            mPosArr[1] = (float) lineRebound.getY1();
                            lineB = lineRebound; // 直接使用lineB来统一代替 lineB 或 lineRebound
                        }

                        BallData.BallBean.LineBean lineRet = parsePt(rcFrame, lineB, mLineView.getRadius(), 1);
                        mPosArr[2] = (float) lineRet.getX1();
                        mPosArr[3] = (float) lineRet.getY1();

                        if (!lineRet.isDot() && mIsSupportRefect) {
                            BallData.BallBean.LineBean lineP = new BallData.BallBean.LineBean();
                            lineP.setX1(mPosArr[2]);
                            lineP.setY1(mPosArr[3]);
                            lineP.setX2(lineRet.getX2());
                            lineP.setY2(lineRet.getY2());
                            lineRet = parsePt(rcFrame, lineP, mLineView.getRadius(), 2);

                            mPosArr[4] = mPosArr[2];
                            mPosArr[5] = mPosArr[3];
                            mPosArr[6] = (float) lineRet.getX1();
                            mPosArr[7] = (float) lineRet.getY1();

                            if (!lineRet.isDot() && mIsSupportThreeLines) {
                                lineP.setX1(mPosArr[6]);
                                lineP.setY1(mPosArr[7]);
                                lineP.setX2(lineRet.getX2());
                                lineP.setY2(lineRet.getY2());
                                lineRet = parsePt(rcFrame, lineP, mLineView.getRadius(), 3);

                                mPosArr[8] = mPosArr[6];
                                mPosArr[9] = mPosArr[7];
                                mPosArr[10] = (float) lineRet.getX1();
                                mPosArr[11] = (float) lineRet.getY1();

                                if (!lineRet.isDot()) {
                                    lineP.setX1(mPosArr[10]);
                                    lineP.setY1(mPosArr[11]);
                                    lineP.setX2(lineRet.getX2());
                                    lineP.setY2(lineRet.getY2());
                                    lineRet = parsePt(rcFrame, lineP, mLineView.getRadius(), 4);

                                    mPosArr[12] = mPosArr[10];
                                    mPosArr[13] = mPosArr[11];
                                    mPosArr[14] = (float) lineRet.getX1();
                                    mPosArr[15] = (float) lineRet.getY1();
                                }
                            }
                        }
                    }

                    // 2.画白球的二次反射线
                    BallData.BallBean.LineBean lineWhite = ballBean.getBall().getA();
                    if (!rcFrame.isEmpty() && !lineWhite.isDot()) {
                        mWhitePosArr[0] = (float) lineWhite.getX2();
                        mWhitePosArr[1] = (float) lineWhite.getY2();
                        BallData.BallBean.LineBean lineRet = parsePt(rcFrame, lineWhite, mLineView.getRadius(), 1);
                        mWhitePosArr[2] = (float) lineRet.getX1();
                        mWhitePosArr[3] = (float) lineRet.getY1();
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
                MLog.e("", e.toString());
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
                    miEBallNoRecordRet = BallDataNative.setEBallData(mEBallNoRecordJson);
                    Log.e(TAG, "remote record ret:" + miEBallNoRecordRet);
                }
            }
            bundle.putString("method", "getNoRecordCtrl");
            Bundle ret = VirtualEngineCall.invoke(bundle);
            mIsFullMode = ret.getBoolean(Contants.vafullmode_lines);
            mIsEnableTraceline = ret.getBoolean(Contants.lengthen_trackline);
            mIsSupportRefect = ret.getBoolean(Contants.bank_shot);
            mIsSupportThreeLines = ret.getBoolean(Contants.three_lines);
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
}

