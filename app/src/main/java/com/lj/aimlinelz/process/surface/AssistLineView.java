package com.lj.aimlinelz.process.surface;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowManager;

import com.aimline.pro.helper.compat.BuildCompat;
import com.google.gson.Gson;
import com.lj.aimlinelz.AppState;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.pad.PadManager;
import com.lj.aimlinelz.process.AnthorResult;
import com.lj.aimlinelz.process.BaseObservable;
import com.lj.aimlinelz.process.ScreenLocationManager;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;
import com.lj.aimlinelz.utils.WindowManagerUtils;
import com.lj.aimlinelz.process.ui.MyWindowManager;
import com.lj.aimlinely.alinely.kernel.myinfo.ALineBallsInfo;
import com.lj.aimlinely.alinely.kernel.myinfo.ALineBlackFrame;

public class AssistLineView extends SurfaceView implements SurfaceHolder.Callback, BaseObservable.BaseObservableCallback {
    public SurfaceHolder mSurfaceHolder;
    public ALineBallsInfo mBallsInfoEvent;
    public ALineBlackFrame mBlackFrameEvent;
    public WindowManager.LayoutParams mLayoutParams;
    public Paint mLinePaint;
    public Paint mLinePaint2;
    public Paint mLinePaint3;
    public Location mLocation;
    public int mWidthPixels;
    public int mHeighPixels;
    public int mBallSize;
    public AppState mAppState;
    public Rect mRect;
    public Rect mRect1;

    public Rect mRect2;
    public Location mLocationSecond;
    public int iUnknown1;
    public int iUnknown2;
    public int iUnKnown3;
    public int iUnknown4;
    public int iUnknown5;
    public int iUnknown6;
    public int iUnknown7;
    public int iUnknown8;
    public int iUnknown9;

    public boolean mIsDraw3;

    public enum enumRebound {
        HorizontalRebound,
        VerticalRebound,
        InvalidReboundDirection;
    }

    public enumRebound mEnumRebound;
    public double dUnknown10 = 0.0D;
    public int iUnknown11;

    public AssistLineView(Context context) {
        super(context);
        mAppState = MainApp.getApp().getAppState();
        mAppState.registerCallBack(this);

        //
        mSurfaceHolder = getHolder();
        mSurfaceHolder.addCallback(this);
        setZOrderOnTop(true);
        mSurfaceHolder.setFormat(PixelFormat.TRANSLUCENT);

        //
        mLinePaint = new Paint();
        mLinePaint.setAntiAlias(true);
        mLinePaint.setColor(Color.parseColor("#80FFFFFF"));
        mLinePaint.setStyle(Paint.Style.STROKE);
        if (mAppState.miLineStyle == 2) {
            setLineWidth(Contants.thick);
        } else if (mAppState.miLineStyle == 1) {
            setLineWidth(Contants.normal);
        } else {
            setLineWidth(Contants.thin);
        }
        if (mAppState.mIsSupportThreeLines) {
            setDraw3lines(true);
        }
        mLinePaint2 = new Paint();
        mLinePaint2.setAntiAlias(true);
        mLinePaint2.setColor(Color.parseColor("#A0FFFFFF"));
        mLinePaint2.setStyle(Paint.Style.FILL);
        mLinePaint3 = new Paint();
        mLinePaint3.setAntiAlias(true);
        mLinePaint3.setStrokeWidth(1f);
        mLinePaint3.setColor(Color.parseColor("#80000000"));
        mLinePaint3.setStyle(Paint.Style.STROKE);

        //
        mWidthPixels = CustomUtils.getWidthPixels(getContext());
        mHeighPixels = CustomUtils.getHeightPixels(getContext());
        mBallSize = CustomUtils.dip2px(getContext(), 60f);

        //
        mLayoutParams = new WindowManager.LayoutParams();
        mLayoutParams.packageName = getContext().getPackageName();
        mLayoutParams.flags = 0x538;
        mLayoutParams.type = WindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 0x800033;
        if (BuildCompat.isS()) {
            mLayoutParams.alpha = 0.55f;
        }
        mLayoutParams.width = mWidthPixels - mBallSize * 2;
        mLayoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;

        //
        mLocation = new Location();
        mLocation.x = mBallSize;
        mLocation.y = 0;
        ScreenLocationManager slm = ScreenLocationManager.getInstance();
        if (slm.mIsLocationDetectOk) {
            AnthorResult anthorResult = slm.mAnthorResult;
            if (anthorResult != null && (slm.mIsNotNomal)) {
                float scale = anthorResult.mScale;
                mLocation.width = (int) (((float) mLocation.width) * scale);
                mLocation.height = (int) (((float) mLocation.height) * scale);
                mLocation.x = (int) (((float) (mLocation.x - anthorResult.mLeftOffset)) * scale);
                mLocation.y = (int) (scale * ((float) (mLocation.y - anthorResult.mTopOffset)));
            }
        }
        mLayoutParams.x = mLocation.x;
        mLayoutParams.y = mLocation.y;

        //
        mRect = new Rect();
        mRect1 = new Rect();

        //
        mEnumRebound = enumRebound.InvalidReboundDirection;
    }

    @Override
    public String getKey() {
        return "AssistLineView";
    }

    public void drawGuideLine_old2line(Canvas canvas) {
        if (!mAppState.mIsDrawGuideLine) {
            mAppState.mIsDrawGuideLine = true;
        }

        mLinePaint.setColor(-1);
        mLinePaint.setAlpha(0x80);
        if (!mAppState.mIsScreenshotState) {
            return;
        }

        if (mBallsInfoEvent.getWhiteCircleCloseEdge() && mAppState.mIsSupportRefect) {
            mLocation.x = mBallsInfoEvent.getWhiteBall().x + mBlackFrameEvent.getCoordinate().left - mBallSize;
            mLocation.y = mBallsInfoEvent.getWhiteBall().y + mBlackFrameEvent.getCoordinate().top;
            adjustLocation(mLocation, mRect);
            drawGuideLineInine_old2line(canvas, mLocation, -1f, mBallsInfoEvent.getLineAngle(), mRect, 4);
            return;
        }

        mLocation.x = mBallsInfoEvent.getWhiteCircle().x + mBlackFrameEvent.getCoordinate().left - mBallSize;
        mLocation.y = mBallsInfoEvent.getWhiteCircle().y + mBlackFrameEvent.getCoordinate().top;
        adjustLocation(mLocation, mRect);
        if (mBallsInfoEvent.getShortlineLen2() > 0f) {
            drawGuideLineInine_old2line(canvas, mLocation, mBallsInfoEvent.getShortlineLen2() + ((float) CustomUtils.dip2px(getContext(), 4f)), mBallsInfoEvent.getShortlineAngle2(), mRect1, 1);
        }

        if (mBallsInfoEvent.getShortlineLen1() > 0f) {
            if (mAppState.mIsSupportRefect) {
                drawGuideLineInine_old2line(canvas, mLocation, mBallsInfoEvent.getShortlineLen1() + ((float) CustomUtils.dip2px(getContext(), 4f)), mBallsInfoEvent.getShortlineAngle1(), mRect, 2);
                return;
            }

            drawGuideLineInine_old2line(canvas, mLocation, mBallsInfoEvent.getShortlineLen1() + ((float) CustomUtils.dip2px(getContext(), 4f)), mBallsInfoEvent.getShortlineAngle1(), mRect1, 1);
        }
    }

    boolean mIsUpdatePadFrameData = false;
    public void updatePadFrameData() {
        try {
            if (mRect != null && mRect.width() > 0 && CustomUtils.isTablet() && !mIsUpdatePadFrameData) {
                String strFrame = MMKVUtils.getString(Contants.pad_rcframe_localdata, "");
                if (TextUtils.isEmpty(strFrame)) {
                    strFrame = PadManager.get().mPadJson;
                }
                if (!TextUtils.isEmpty(strFrame)) {
                    RectF rcFrame = new Gson().fromJson(strFrame, RectF.class);
                    rcFrame.offset(-mLocation.x, -mLocation.y);
                    Log.e("pad", "from save mRect:" + mRect + " saveFrame:" + rcFrame);
                    mRect.set((int) rcFrame.left, (int) rcFrame.top, (int) rcFrame.right, (int) rcFrame.bottom);
                    PadManager.get().tryUpdatePadJson(strFrame); // 尝试保存
                    mIsUpdatePadFrameData = true;
                }
            }
        } catch (Throwable e) {
            //
        }
    }

    public void drawGuideLine(Canvas canvas) {
        if (!mAppState.mIsDrawGuideLine) {
            mAppState.mIsDrawGuideLine = true;
        }

        mLinePaint.setColor(-1);
        mLinePaint.setAlpha(0x80);
        if (!mAppState.mIsScreenshotState) {
            return;
        }

        updatePadFrameData();

        if (mBallsInfoEvent.getWhiteCircleCloseEdge() && mAppState.mIsSupportRefect) {
            mLocation.x = mBallsInfoEvent.getWhiteBall().x + mBlackFrameEvent.getCoordinate().left - mBallSize;
            mLocation.y = mBallsInfoEvent.getWhiteBall().y + mBlackFrameEvent.getCoordinate().top;
            adjustLocation(mLocation, mRect);
            drawGuideLineInine(canvas, mLocation, -1f, mBallsInfoEvent.getLineAngle(), mRect, 4);
            return;
        }

        mLocation.x = mBallsInfoEvent.getWhiteCircle().x + mBlackFrameEvent.getCoordinate().left - mBallSize;
        mLocation.y = mBallsInfoEvent.getWhiteCircle().y + mBlackFrameEvent.getCoordinate().top;
        adjustLocation(mLocation, mRect);
        if (mBallsInfoEvent.getShortlineLen2() > 0f) {
            drawGuideLineInine(canvas, mLocation, mBallsInfoEvent.getShortlineLen2() + ((float) CustomUtils.dip2px(getContext(), 4f)), mBallsInfoEvent.getShortlineAngle2(), mRect1, 1);
        }

        if (mBallsInfoEvent.getShortlineLen1() > 0f) {
            if (mAppState.mIsSupportRefect) {
                drawGuideLineInine(canvas, mLocation, mBallsInfoEvent.getShortlineLen1() + ((float) CustomUtils.dip2px(getContext(), 4f)), mBallsInfoEvent.getShortlineAngle1(), mRect, 2);
                return;
            }

            drawGuideLineInine(canvas, mLocation, mBallsInfoEvent.getShortlineLen1() + ((float) CustomUtils.dip2px(getContext(), 4f)), mBallsInfoEvent.getShortlineAngle1(), mRect1, 1);
        }
    }

    private void drawLine(Canvas canvas, float startX, float startY, float stopX, float stopY, Paint paint) {
        if (!mAppState.mIsDrawGuideLineOk) {
            mAppState.mIsDrawGuideLineOk = true;
        }
        canvas.drawLine(startX, startY, stopX, stopY, paint);
    }

    private void drawCompaLine_old2line(Canvas canvas, Location location, float lineLen, float angle) {
        double anglePI = ((double) angle) * Math.PI / 180.0D;
        float sinLen = (float) (Math.abs(Math.sin(anglePI)) * lineLen);
        float cosLen = (float) (Math.abs(Math.cos(anglePI)) * lineLen);
        float extendLen = 200.0f;
        if (angle >= 0f && angle < 90f) {
            drawLine(canvas, ((float) location.x) + cosLen, ((float) location.y) + sinLen, cosLen * extendLen + ((float) location.x), extendLen * sinLen + ((float) location.y), mLinePaint);
            return;
        }

        if (angle >= 90f && angle < 180f) {
            drawLine(canvas, ((float) location.x) - cosLen, ((float) location.y) + sinLen, ((float) location.x) - cosLen * extendLen, extendLen * sinLen + ((float) location.y), mLinePaint);
            return;
        }

        if (angle >= 180f && angle < 270f) {
            drawLine(canvas, ((float) location.x) - cosLen, ((float) location.y) - sinLen, ((float) location.x) - cosLen * extendLen, ((float) location.y) - extendLen * sinLen, mLinePaint);
            return;
        }

        if (angle >= 270f && angle < 360f) {
            drawLine(canvas, ((float) location.x) + cosLen, ((float) location.y) - sinLen, cosLen * extendLen + ((float) location.x), ((float) location.y) - extendLen * sinLen, mLinePaint);
        }
    }


    private void drawCompaLine(Canvas canvas, Location location, float lineLen, float angle) {
        double anglePI = ((double) angle) * Math.PI / 180.0D;
        float sinLen;
        float cosLen;
        float cosLen_w;
        float sinLen_w;

        if (lineLen > 0.0f) {
            sinLen = (float) (Math.abs(Math.sin(anglePI)) * lineLen);
            cosLen = (float) (Math.abs(Math.cos(anglePI)) * lineLen);
            sinLen_w = sinLen * 200.0f;
            cosLen_w = 200.0f * cosLen;
        } else {
            sinLen_w = ((float) (Math.abs(Math.sin(anglePI)) * 50.0d)) * 200.0f;
            cosLen_w = 200.0f * ((float) (Math.abs(Math.cos(anglePI)) * 50.0d));
            sinLen = 0.0f;
            cosLen = 0.0f;
        }

        if (angle >= 0f && angle < 90f) {
            float x = (float) location.x;
            float y = (float) location.y;
            drawLine(canvas, cosLen + x, y + sinLen, x + cosLen_w, y + sinLen_w, mLinePaint);
        } else if (angle >= 90.0f && angle < 180.0f) {
            float x = (float) location.x;
            float y = (float) location.y;
            drawLine(canvas, x - cosLen, y + sinLen, x - cosLen_w, y + sinLen_w, mLinePaint);
        } else if (angle >= 180.0f && angle < 270.0f) {
            float x = (float) location.x;
            float y = (float) location.y;
            drawLine(canvas, x - cosLen, y - sinLen, x - cosLen_w, y - sinLen_w, mLinePaint);
        } else if (angle >= 270.0f && angle < 360.0f) {
            float x = (float) location.x;
            float y = (float) location.y;
            drawLine(canvas, cosLen + x, y - sinLen, x + cosLen_w, y - sinLen_w, mLinePaint);
        }
    }

    public void addView() {
        MyWindowManager.getInstance(MainApp.getApp()).addView(this, mLayoutParams);
    }

    public void removeView() {
        MyWindowManager.getInstance(MainApp.getApp()).removeView(this);
    }

    public final void drawGuideLineInine_old2line(Canvas canvas, Location location, float shortLineLen, float shortLineAngle, Rect rect, int lineIndex) {
        int v8_4;
        int v11_6;
        float v12_3;
        int v8_3;
        int v11_5;
        float v12_2;
        int v8_1;
        int v11_4;
        float v12_1;
        int v15;
        int v11_3;
        int v12;
        float v13_1;
        float v11_1;
        float v10_2;
        AssistLineView v8 = this;
        Canvas v0 = canvas;
        Location v9 = location;
        float v10 = shortLineLen;
        float v1 = shortLineAngle;
        Rect v2 = rect;
        int v11 = lineIndex;
        if (v11 == 3 && Math.abs(v8.mBallsInfoEvent.getLineAngle() - v1 - 180f) % 360f <= 1f && v8.mBallsInfoEvent.getLineAngle() <= 1f && v8.mBallsInfoEvent.getLineAngle() >= 359f) {
            return;
        }

        double v6 = 180;
        double v13 = Math.PI;
        if (v11 != 3 && v10 >= 0f) {
            double v3 = (double) v10;
            double v10_1 = ((double) v1) * v13 / v6;
            float v6_1 = (float) (Math.abs(Math.sin(v10_1)) * v3);
            v10_2 = (float) (Math.abs(Math.cos(v10_1)) * v3);
            v11_1 = v6_1;
        } else {
            v10_2 = 0f;
            v11_1 = 0f;
        }

        if (v1 >= 0f && v1 < 90f) {
            int v3_1 = v2.right;
            float v19 = v11_1;
            double v11_2 = ((double) v1) * v13 / 180;
            int v4 = (int) (Math.abs(Math.tan(v11_2)) * ((double) (v3_1 - v9.x)) + ((double) v9.y));
            int v5 = v2.bottom;
            if (v4 > v5) {
                int v6_2 = (int) (((double) (v5 - v9.y)) / Math.abs(Math.tan(v11_2)) + ((double) v9.x));
                if (v6_2 > v2.right) {
                    v13_1 = v1;
                    v12 = v5;
                    v11_3 = -1;
                } else {
                    v13_1 = 360f - v1;
                    v12 = v5;
                    v11_3 = v6_2;
                }
            } else {
                v11_3 = v3_1;
                v12 = v4;
                v13_1 = 180f - v1;
            }

            if (v11_3 > 0 && v12 > 0) {
                boolean v14 = v8.isUnknown(v11_3, v12, v2);
                boolean v16 = v8.adjust_old2line(((float) v9.x) + v10_2, ((float) v9.y) + v19, v2);
                if (v16) {
                    int v7 = lineIndex;
                    if (v7 != 2) {
                        v15 = v7;
                        if (v15 == 1) {
                            drawCompaLine_old2line(canvas, location, shortLineLen, shortLineAngle);
                        }
                    } else if (v14) {
                        drawCompaLine_old2line(canvas, location, shortLineLen, shortLineAngle);
                        v15 = v7;
                    } else {
                        v15 = v7;
                        drawLine(canvas, ((float) v9.x) + v10_2, ((float) v9.y) + v19, ((float) v11_3), ((float) v12), v8.mLinePaint);
                    }
                } else {
                    v15 = lineIndex;
                }

                if (v15 == 3) {
                    drawLine(canvas, ((float) v9.x) + v10_2, ((float) v9.y) + v19, ((float) v11_3), ((float) v12), v8.mLinePaint);
                }

                if (v15 == 2 && !v14) {
                    if (v16) {
                        v0.drawCircle(((float) v11_3), ((float) v12), ((float) v8.iUnknown9), v8.mLinePaint);
                    }

                    if (v8.mLocationSecond == null) {
                        v8.mLocationSecond = new Location();
                    }

                    Location v3_2 = v8.mLocationSecond;
                    v3_2.x = v11_3;
                    v3_2.y = v12;
                    drawGuideLineInine_old2line(canvas, v3_2, shortLineLen, v13_1, v8.mRect1, 3);
                }

                if (v15 == 4) {
                    if (v8.mLocationSecond == null) {
                        v8.mLocationSecond = new Location();
                    }

                    Location v1_1 = v8.mLocationSecond;
                    v1_1.x = v11_3;
                    v1_1.y = v12;
                    v8.adjust1(v1_1, v13_1, v8.iUnknown9);
                    drawGuideLineInine_old2line(canvas, v8.mLocationSecond, shortLineLen, v13_1, v8.mRect1, 3);
                    return;
                }
            }
        } else {
            int v15_1 = lineIndex;
            float v19_1 = v11_1;
            if (v1 >= 90f && v1 < 180f) {
                int v6_3 = v2.left;
                double v7_1 = ((double) v1) * v13 / 180;
                int v4_1 = (int) (Math.abs(Math.tan(v7_1)) * ((double) (v9.x - v6_3)) + ((double) v9.y));
                int v5_1 = v2.bottom;
                if (v4_1 > v5_1) {
                    v6_3 = (int) (((double) v9.x) - ((double) (v5_1 - v9.y)) / Math.abs(Math.tan(v7_1)));
                    if (v6_3 < v2.left) {
                        v12_1 = v1;
                        v11_4 = v5_1;
                        v8_1 = -1;
                    } else {
                        v12_1 = 360f - v1;
                        v11_4 = v5_1;
                        v8_1 = v6_3;
                    }
                } else {
                    v12_1 = 180f - v1;
                    v11_4 = v4_1;
                    v8_1 = v6_3;
                }

                if (v8_1 <= 0 || v11_4 <= 0) {
                    return;
                }

                AssistLineView v13_2 = this;
                boolean v14_1 = v13_2.isUnknown(v8_1, v11_4, v2);
                boolean v16_1 = v13_2.adjust_old2line(((float) v9.x) - v10_2, ((float) v9.y) + v19_1, v2);
                if (v16_1) {
                    if (v15_1 == 2) {
                        if (v14_1) {
                            drawCompaLine_old2line(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            drawLine(canvas, ((float) v9.x) - v10_2, ((float) v9.y) + v19_1, ((float) v8_1), ((float) v11_4), v13_2.mLinePaint);
                        }
                    } else if (v15_1 == 1) {
                        drawCompaLine_old2line(canvas, location, shortLineLen, shortLineAngle);
                    }
                }

                if (v15_1 == 3) {
                    drawLine(canvas, ((float) v9.x) + v10_2, ((float) v9.y) + v19_1, ((float) v8_1), ((float) v11_4), v13_2.mLinePaint);
                }

                if (v15_1 == 2 && !v14_1) {
                    if (v16_1) {
                        v0.drawCircle(((float) v8_1), ((float) v11_4), ((float) v13_2.iUnknown9), v13_2.mLinePaint);
                    }

                    if (v13_2.mLocationSecond == null) {
                        v13_2.mLocationSecond = new Location();
                    }

                    Location v3_3 = v13_2.mLocationSecond;
                    v3_3.x = v8_1;
                    v3_3.y = v11_4;
                    drawGuideLineInine_old2line(canvas, v3_3, shortLineLen, v12_1, v13_2.mRect1, 3);
                }

                if (v15_1 != 4) {
                    return;
                }

                if (v13_2.mLocationSecond == null) {
                    v13_2.mLocationSecond = new Location();
                }

                Location v1_2 = v13_2.mLocationSecond;
                v1_2.x = v8_1;
                v1_2.y = v11_4;
                v13_2.adjust1(v1_2, v12_1, v13_2.iUnknown9);
                drawGuideLineInine_old2line(canvas, v13_2.mLocationSecond, shortLineLen, v12_1, v13_2.mRect1, 3);
                return;
            }

            if (v1 >= 180f && v1 < 270f) {
                int v6_4 = v2.left;
                double v4_2 = ((double) v1) * v13 / 180;
                int v7_2 = (int) (((double) v9.y) - Math.abs(Math.tan(v4_2)) * ((double) (v9.x - v6_4)));
                int v8_2 = v2.top;
                if (v7_2 < v8_2) {
                    int v6_5 = (int) (((double) v9.x) - ((double) (v9.y - v8_2)) / Math.abs(Math.tan(v4_2)));
                    if (v6_5 < v2.left) {
                        v12_2 = v1;
                        v11_5 = v8_2;
                        v8_3 = -1;
                    } else {
                        v12_2 = 360f - v1;
                        v11_5 = v8_2;
                        v8_3 = v6_5;
                    }
                } else {
                    v12_2 = 540f - v1;
                    v8_3 = v6_4;
                    v11_5 = v7_2;
                }

                if (v8_3 <= 0 || v11_5 <= 0) {
                    return;
                }

                AssistLineView v13_3 = this;
                boolean v14_2 = v13_3.isUnknown(v8_3, v11_5, v2);
                boolean v16_2 = v13_3.adjust_old2line(((float) v9.x) - v10_2, ((float) v9.y) - v19_1, v2);
                if (v16_2) {
                    if (v15_1 == 2) {
                        if (v14_2) {
                            drawCompaLine_old2line(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            drawLine(canvas, ((float) v9.x) - v10_2, ((float) v9.y) - v19_1, ((float) v8_3), ((float) v11_5), v13_3.mLinePaint);
                        }
                    } else if (v15_1 == 1) {
                        drawCompaLine_old2line(canvas, location, shortLineLen, shortLineAngle);
                    }
                }

                if (v15_1 == 3) {
                    drawLine(canvas, ((float) v9.x) + v10_2, ((float) v9.y) + v19_1, ((float) v8_3), ((float) v11_5), v13_3.mLinePaint);
                }

                if (v15_1 == 2 && !v14_2) {
                    if (v16_2) {
                        v0.drawCircle(((float) v8_3), ((float) v11_5), ((float) v13_3.iUnknown9), v13_3.mLinePaint);
                    }

                    if (v13_3.mLocationSecond == null) {
                        v13_3.mLocationSecond = new Location();
                    }

                    Location v3_4 = v13_3.mLocationSecond;
                    v3_4.x = v8_3;
                    v3_4.y = v11_5;
                    drawGuideLineInine_old2line(canvas, v3_4, shortLineLen, v12_2, v13_3.mRect1, 3);
                }

                if (v15_1 != 4) {
                    return;
                }

                if (v13_3.mLocationSecond == null) {
                    v13_3.mLocationSecond = new Location();
                }

                Location v1_3 = v13_3.mLocationSecond;
                v1_3.x = v8_3;
                v1_3.y = v11_5;
                v13_3.adjust1(v1_3, v12_2, v13_3.iUnknown9);
                drawGuideLineInine_old2line(canvas, v13_3.mLocationSecond, shortLineLen, v12_2, v13_3.mRect1, 3);
                return;
            }

            if (v1 < 270f || v1 >= 360f) {
                return;
            }

            int v6_6 = v2.right;
            double v7_3 = ((double) v1) * v13 / 180;
            int v4_3 = (int) (((double) v9.y) - Math.abs(Math.tan(v7_3)) * ((double) (v6_6 - v9.x)));
            int v5_2 = v2.top;
            if (v4_3 < v5_2) {
                v6_6 = (int) (((double) (v9.y - v5_2)) / Math.abs(Math.tan(v7_3)) + ((double) v9.x));
                if (v6_6 > v2.right) {
                    v12_3 = v1;
                    v11_6 = v5_2;
                    v8_4 = -1;
                } else {
                    v12_3 = 360f - v1;
                    v11_6 = v5_2;
                    v8_4 = v6_6;
                }
            } else {
                v12_3 = 540f - v1;
                v11_6 = v4_3;
                v8_4 = v6_6;
            }

            if (v8_4 > 0 && v11_6 > 0) {
                AssistLineView v13_4 = this;
                boolean v14_3 = v13_4.isUnknown(v8_4, v11_6, v2);
                boolean v16_3 = v13_4.adjust_old2line(((float) v9.x) + v10_2, ((float) v9.y) - v19_1, v2);
                if (v16_3) {
                    if (v15_1 == 2) {
                        if (v14_3) {
                            drawCompaLine_old2line(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            drawLine(canvas, ((float) v9.x) + v10_2, ((float) v9.y) - v19_1, ((float) v8_4), ((float) v11_6), v13_4.mLinePaint);
                        }
                    } else if (v15_1 == 1) {
                        drawCompaLine_old2line(canvas, location, shortLineLen, shortLineAngle);
                    }
                }

                if (v15_1 == 3) {
                    drawLine(canvas, ((float) v9.x) + v10_2, ((float) v9.y) + v19_1, ((float) v8_4), ((float) v11_6), v13_4.mLinePaint);
                }

                if (v15_1 == 2 && !v14_3) {
                    if (v16_3) {
                        v0.drawCircle(((float) v8_4), ((float) v11_6), ((float) v13_4.iUnknown9), v13_4.mLinePaint);
                    }

                    if (v13_4.mLocationSecond == null) {
                        v13_4.mLocationSecond = new Location();
                    }

                    Location v3_5 = v13_4.mLocationSecond;
                    v3_5.x = v8_4;
                    v3_5.y = v11_6;
                    drawGuideLineInine_old2line(canvas, v3_5, shortLineLen, v12_3, v13_4.mRect1, 3);
                }

                if (v15_1 == 4) {
                    if (v13_4.mLocationSecond == null) {
                        v13_4.mLocationSecond = new Location();
                    }

                    Location v1_4 = v13_4.mLocationSecond;
                    v1_4.x = v8_4;
                    v1_4.y = v11_6;
                    v13_4.adjust1(v1_4, v12_3, v13_4.iUnknown9);
                    Location v3_6 = v13_4.mLocationSecond;
                    Rect v6_7 = v13_4.mRect1;
                    AssistLineView v1_5 = this;
                    Canvas v2_1 = canvas;
                    float v4_4 = shortLineLen;
                    float v5_3 = v12_3;
                    try {
                        v1_5.drawGuideLineInine_old2line(v2_1, v3_6, v4_4, v5_3, v6_7, 3);
                        return;
                    } catch (Throwable v0_1) {
                        throw v0_1;
                    }
                }

                return;
            }

            return;
        }
    }

    public final void drawGuideLineInine(Canvas canvas, Location location, float shortLineLen, float shortLineAngle, Rect rect, int lineIndex) {
        int v0_8;
        float v14_6;
        int v13_3;
        float v14_5;
        int v14_4;
        float v18_1;
        float v14_3;
        int v13_1;
        AssistLineView v8_2;
        int v0_5;
        int v14_2;
        float v18;
        int v13;
        float v14_1;
        AssistLineView v8_1;
        int v0_2;
        float v11;
        float v12_1;
        AssistLineView v8 = this;
        Canvas v0 = canvas;
        Location v9 = location;
        float v1 = shortLineLen;
        float v2 = shortLineAngle;
        Rect v3 = rect;
        int v10 = lineIndex;
        if (v10 == 3 && Math.abs(mBallsInfoEvent.getLineAngle() - v2 - 180f) % 360f <= 1f && (mBallsInfoEvent.getLineAngle() <= 1f || mBallsInfoEvent.getLineAngle() >= 359f)) {
            return;
        }

        double v12 = 180;
        double v14 = Math.PI;
        if (v10 != 5 && v10 != 3 && v1 >= 0f) {
            double v4 = (double) v1;
            double v6 = ((double) v2) * v14 / v12;
            v12_1 = (float) (Math.abs(Math.sin(v6)) * v4);
            v11 = (float) (Math.abs(Math.cos(v6)) * v4);
        } else {
            v11 = 0f;
            v12_1 = 0f;
        }

        if (v2 >= 0f && v2 < 90f) {
            int v4_1 = v3.right;
            double v0_1 = ((double) v2) * v14 / 180;
            int v5 = (int) (Math.abs(Math.tan(v0_1)) * ((double) (v4_1 - v9.x)) + ((double) v9.y));
            int v6_1 = v3.bottom;
            if (v5 > v6_1) {
                v0_2 = (int) (((double) (v6_1 - v9.y)) / Math.abs(Math.tan(v0_1)) + ((double) v9.x));
                if (v0_2 > v3.right) {
                    v0_2 = -1;
                    v8_1 = this;
                    v14_1 = v2;
                } else {
                    v8_1 = this;
                    v14_1 = v8_1.reflectionAngle(1f, v2, enumRebound.HorizontalRebound, v10);
                }

                v13 = v6_1;
            } else {
                v8_1 = this;
                v14_1 = v8_1.reflectionAngle(1f, v2, enumRebound.VerticalRebound, v10);
                v0_2 = v4_1;
                v13 = v5;
            }

            if (v0_2 > 0 && v13 > 0) {
                boolean v15 = v8_1.isUnknown(v0_2, v13, v3);
                boolean v16 = v8_1.adjust(((float) v9.x) + v11, ((float) v9.y) + v12_1, v3);
                if (v16) {
                    if (v10 == 2 || (v8_1.mIsDraw3) && v10 == 3) {
                        //goto label_125;
                        if (v15) {
                            this.drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            v18 = v14_1;
                            v14_2 = 5;
                            this.drawLine(canvas, ((float) v9.x) + v11, ((float) v9.y) + v12_1, ((float) v0_2), ((float) v13), v8_1.mLinePaint);
                            //goto label_147;
                            if (!v8_1.mIsDraw3 && v10 == 3 || (v8_1.mIsDraw3) && v10 == v14_2) {
                                this.drawLine(canvas, ((float) v9.x) + v11, ((float) v9.y) + v12_1, ((float) v0_2), ((float) v13), v8_1.mLinePaint);
                            }

                            if ((v10 == 2 || (v8_1.mIsDraw3) && v10 == 3) && !v15) {
                                if (v16) {
                                    canvas.drawCircle(((float) v0_2), ((float) v13), ((float) v8_1.iUnknown9), v8_1.mLinePaint);
                                }

                                if (v8_1.mLocationSecond == null) {
                                    v8_1.mLocationSecond = new Location();
                                }

                                Location v3_1 = v8_1.mLocationSecond;
                                v3_1.x = v0_2;
                                v3_1.y = v13;
                                if (v10 != 2) {
                                    this.drawGuideLineInine(canvas, v3_1, -1f, v18, v8_1.mRect1, 5);
                                } else if (v8_1.mIsDraw3) {
                                    this.drawGuideLineInine(canvas, v3_1, -1f, v18, v8_1.mRect, 3);
                                } else {
                                    this.drawGuideLineInine(canvas, v3_1, -1f, v18, v8_1.mRect1, 3);
                                }
                            }

                            if (v10 == 4) {
                                if (v8_1.mLocationSecond == null) {
                                    v8_1.mLocationSecond = new Location();
                                }

                                Location v1_1 = v8_1.mLocationSecond;
                                v1_1.x = v0_2;
                                v1_1.y = v13;
                                float v5_1 = v18;
                                v8_1.adjust1(v1_1, v5_1, v8_1.iUnknown11);
                                if (v8_1.mIsDraw3) {
                                    this.drawGuideLineInine(canvas, v8_1.mLocationSecond, -1f, v5_1, v8_1.mRect, 3);
                                    return;
                                }

                                this.drawGuideLineInine(canvas, v8_1.mLocationSecond, -1f, v5_1, v8_1.mRect1, 3);
                                return;
                            }
                        }
                    }

                    if (v10 == 1) {
                        this.drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                    }
                }

                // label_145:
                v18 = v14_1;
                v14_2 = 5;

                label_147:
                if (!v8_1.mIsDraw3 && v10 == 3 || (v8_1.mIsDraw3) && v10 == v14_2) {
                    this.drawLine(canvas, ((float) v9.x) + v11, ((float) v9.y) + v12_1, ((float) v0_2), ((float) v13), v8_1.mLinePaint);
                }

                if ((v10 == 2 || (v8_1.mIsDraw3) && v10 == 3) && !v15) {
                    if (v16) {
                        canvas.drawCircle(((float) v0_2), ((float) v13), ((float) v8_1.iUnknown9), v8_1.mLinePaint);
                    }

                    if (v8_1.mLocationSecond == null) {
                        v8_1.mLocationSecond = new Location();
                    }

                    Location v3_1 = v8_1.mLocationSecond;
                    v3_1.x = v0_2;
                    v3_1.y = v13;
                    if (v10 != 2) {
                        this.drawGuideLineInine(canvas, v3_1, -1f, v18, v8_1.mRect1, 5);
                    } else if (v8_1.mIsDraw3) {
                        this.drawGuideLineInine(canvas, v3_1, -1f, v18, v8_1.mRect, 3);
                    } else {
                        this.drawGuideLineInine(canvas, v3_1, -1f, v18, v8_1.mRect1, 3);
                    }
                }

                if (v10 == 4) {
                    if (v8_1.mLocationSecond == null) {
                        v8_1.mLocationSecond = new Location();
                    }

                    Location v1_1 = v8_1.mLocationSecond;
                    v1_1.x = v0_2;
                    v1_1.y = v13;
                    float v5_1 = v18;
                    v8_1.adjust1(v1_1, v5_1, v8_1.iUnknown11);
                    if (v8_1.mIsDraw3) {
                        this.drawGuideLineInine(canvas, v8_1.mLocationSecond, -1f, v5_1, v8_1.mRect, 3);
                        return;
                    }

                    this.drawGuideLineInine(canvas, v8_1.mLocationSecond, -1f, v5_1, v8_1.mRect1, 3);
                    return;
                }
            }
        } else {
            Canvas v15_1 = v0;
            double v0_3 = v14;
            if (v2 >= 90f && v2 < 180f) {
                int v6_2 = v3.left;
                double v7 = ((double) v2) * v0_3 / 180;
                int v0_4 = (int) (Math.abs(Math.tan(v7)) * ((double) (v9.x - v6_2)) + ((double) v9.y));
                int v1_2 = v3.bottom;
                if (v0_4 > v1_2) {
                    v6_2 = (int) (((double) v9.x) - ((double) (v1_2 - v9.y)) / Math.abs(Math.tan(v7)));
                    if (v6_2 < v3.left) {
                        v0_5 = -1;
                        v8_2 = this;
                        v13_1 = v1_2;
                        v14_3 = v2;
                    } else {
                        v8_2 = this;
                        v14_3 = v8_2.reflectionAngle(1f, v2, enumRebound.HorizontalRebound, v10);
                        v13_1 = v1_2;
                        v0_5 = v6_2;
                    }
                } else {
                    v8_2 = this;
                    v13_1 = v0_4;
                    v14_3 = v8_2.reflectionAngle(1f, v2, enumRebound.VerticalRebound, v10);
                    v0_5 = v6_2;
                }

                if (v0_5 > 0 && v13_1 > 0) {
                    boolean v15_2 = v8_2.isUnknown(v0_5, v13_1, v3);
                    boolean v16_1 = v8_2.adjust(((float) v9.x) - v11, ((float) v9.y) + v12_1, v3);
                    if (v16_1) {
                        if (v10 == 2 || (v8_2.mIsDraw3) && v10 == 3) {
                            // goto label_330;
                            if (v15_2) {
                                this.drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                            } else {
                                v18_1 = v14_3;
                                v14_4 = 2;
                                this.drawLine(canvas, ((float) v9.x) - v11, ((float) v9.y) + v12_1, ((float) v0_5), ((float) v13_1), v8_2.mLinePaint);
                                //goto label_352;
                                if (!v8_2.mIsDraw3 && v10 == 3 || (v8_2.mIsDraw3) && v10 == 5) {
                                    this.drawLine(canvas, ((float) v9.x) + v11, ((float) v9.y) + v12_1, ((float) v0_5), ((float) v13_1), v8_2.mLinePaint);
                                }

                                if ((v10 == v14_4 || (v8_2.mIsDraw3) && v10 == 3) && !v15_2) {
                                    if (v16_1) {
                                        canvas.drawCircle(((float) v0_5), ((float) v13_1), ((float) v8_2.iUnknown9), v8_2.mLinePaint);
                                    }

                                    if (v8_2.mLocationSecond == null) {
                                        v8_2.mLocationSecond = new Location();
                                    }

                                    Location v3_2 = v8_2.mLocationSecond;
                                    v3_2.x = v0_5;
                                    v3_2.y = v13_1;
                                    if (v10 != v14_4) {
                                        this.drawGuideLineInine(canvas, v3_2, -1f, v18_1, v8_2.mRect1, 5);
                                    } else if (v8_2.mIsDraw3) {
                                        this.drawGuideLineInine(canvas, v3_2, -1f, v18_1, v8_2.mRect, 3);
                                    } else {
                                        this.drawGuideLineInine(canvas, v3_2, -1f, v18_1, v8_2.mRect1, 3);
                                    }
                                }

                                if (v10 == 4) {
                                    if (v8_2.mLocationSecond == null) {
                                        v8_2.mLocationSecond = new Location();
                                    }

                                    Location v1_3 = v8_2.mLocationSecond;
                                    v1_3.x = v0_5;
                                    v1_3.y = v13_1;
                                    float v5_2 = v18_1;
                                    v8_2.adjust1(v1_3, v5_2, v8_2.iUnknown11);
                                    if (v8_2.mIsDraw3) {
                                        this.drawGuideLineInine(canvas, v8_2.mLocationSecond, -1f, v5_2, v8_2.mRect, 3);
                                        return;
                                    }

                                    this.drawGuideLineInine(canvas, v8_2.mLocationSecond, -1f, v5_2, v8_2.mRect1, 3);
                                    return;
                                }
                            }
                        }

                        if (v10 == 1) {
                            this.drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                        }
                    }

                    //goto label_350;
                    v18_1 = v14_3;
                    v14_4 = 2;

                    label_352:
                    if (!v8_2.mIsDraw3 && v10 == 3 || (v8_2.mIsDraw3) && v10 == 5) {
                        this.drawLine(canvas, ((float) v9.x) + v11, ((float) v9.y) + v12_1, ((float) v0_5), ((float) v13_1), v8_2.mLinePaint);
                    }

                    if ((v10 == v14_4 || (v8_2.mIsDraw3) && v10 == 3) && !v15_2) {
                        if (v16_1) {
                            canvas.drawCircle(((float) v0_5), ((float) v13_1), ((float) v8_2.iUnknown9), v8_2.mLinePaint);
                        }

                        if (v8_2.mLocationSecond == null) {
                            v8_2.mLocationSecond = new Location();
                        }

                        Location v3_2 = v8_2.mLocationSecond;
                        v3_2.x = v0_5;
                        v3_2.y = v13_1;
                        if (v10 != v14_4) {
                            this.drawGuideLineInine(canvas, v3_2, -1f, v18_1, v8_2.mRect1, 5);
                        } else if (v8_2.mIsDraw3) {
                            this.drawGuideLineInine(canvas, v3_2, -1f, v18_1, v8_2.mRect, 3);
                        } else {
                            this.drawGuideLineInine(canvas, v3_2, -1f, v18_1, v8_2.mRect1, 3);
                        }
                    }

                    if (v10 == 4) {
                        if (v8_2.mLocationSecond == null) {
                            v8_2.mLocationSecond = new Location();
                        }

                        Location v1_3 = v8_2.mLocationSecond;
                        v1_3.x = v0_5;
                        v1_3.y = v13_1;
                        float v5_2 = v18_1;
                        v8_2.adjust1(v1_3, v5_2, v8_2.iUnknown11);
                        if (v8_2.mIsDraw3) {
                            this.drawGuideLineInine(canvas, v8_2.mLocationSecond, -1f, v5_2, v8_2.mRect, 3);
                            return;
                        }

                        this.drawGuideLineInine(canvas, v8_2.mLocationSecond, -1f, v5_2, v8_2.mRect1, 3);
                        return;
                    }
                }
            } else if (v2 >= 180f && v2 < 270f) {
                int v13_2 = v3.left;
                double v6_3 = ((double) v2) * v0_3 / 180;
                int v0_6 = (int) (((double) v9.y) - Math.abs(Math.tan(v6_3)) * ((double) (v9.x - v3.left)));
                int v1_4 = v3.top;
                if (v0_6 < v1_4) {
                    int v6_4 = (int) (((double) v9.x) - ((double) (v9.y - v1_4)) / Math.abs(Math.tan(v6_3)));
                    if (v6_4 < v3.left) {
                        v0_6 = v1_4;
                        v14_5 = v2;
                        v13_2 = -1;
                    } else {
                        v14_5 = reflectionAngle(1f, v2, enumRebound.HorizontalRebound, v10);
                        v0_6 = v1_4;
                        v13_2 = v6_4;
                    }
                } else {
                    v14_5 = reflectionAngle(1f, v2, enumRebound.VerticalRebound, v10);
                }

                if (v13_2 > 0 && v0_6 > 0) {
                    boolean v15_3 = isUnknown(v13_2, v0_6, v3);
                    boolean v16_2 = adjust(((float) v9.x) - v11, ((float) v9.y) - v12_1, v3);
                    if (v16_2) {
                        if (v10 != 2 && (!mIsDraw3 || v10 != 3)) {
                            if (v10 == 1) {
                                this.drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                            }
                        } else if (v15_3) {
                            this.drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            this.drawLine(canvas, ((float) v9.x) - v11, ((float) v9.y) - v12_1, ((float) v13_2), ((float) v0_6), mLinePaint);
                        }
                    }

                    if (!mIsDraw3 && v10 == 3 || (mIsDraw3) && v10 == 5) {
                        this.drawLine(canvas, ((float) v9.x) + v11, ((float) v9.y) + v12_1, ((float) v13_2), ((float) v0_6), mLinePaint);
                    }

                    if ((v10 == 2 || (mIsDraw3) && v10 == 3) && !v15_3) {
                        if (v16_2) {
                            canvas.drawCircle(((float) v13_2), ((float) v0_6), ((float) iUnknown9), mLinePaint);
                        }

                        if (mLocationSecond == null) {
                            mLocationSecond = new Location();
                        }

                        Location v3_3 = mLocationSecond;
                        v3_3.x = v13_2;
                        v3_3.y = v0_6;
                        if (v10 != 2) {
                            this.drawGuideLineInine(canvas, v3_3, -1f, v14_5, mRect1, 5);
                        } else if (mIsDraw3) {
                            this.drawGuideLineInine(canvas, v3_3, -1f, v14_5, mRect, 3);
                        } else {
                            this.drawGuideLineInine(canvas, v3_3, -1f, v14_5, mRect1, 3);
                        }
                    }

                    if (v10 == 4) {
                        if (mLocationSecond == null) {
                            mLocationSecond = new Location();
                        }

                        Location v1_5 = mLocationSecond;
                        v1_5.x = v13_2;
                        v1_5.y = v0_6;
                        adjust1(v1_5, v14_5, iUnknown11);
                        if (mIsDraw3) {
                            this.drawGuideLineInine(canvas, mLocationSecond, -1f, v14_5, mRect, 3);
                            return;
                        }

                        this.drawGuideLineInine(canvas, mLocationSecond, -1f, v14_5, mRect1, 3);
                        return;
                    }
                }
            } else if (v2 >= 270f && v2 < 360f) {
                int v17 = v3.right;
                double v6_5 = ((double) v2) * v0_3 / 180;
                int v0_7 = (int) (((double) v9.y) - Math.abs(Math.tan(v6_5)) * ((double) (v3.right - v9.x)));
                int v1_6 = v3.top;
                if (v0_7 < v1_6) {
                    int v6_6 = (int) (((double) (v9.y - v1_6)) / Math.abs(Math.tan(v6_5)) + ((double) v9.x));
                    if (v6_6 > v3.right) {
                        v13_3 = v1_6;
                        v14_6 = v2;
                        v0_8 = -1;
                    } else {
                        v14_6 = reflectionAngle(1f, v2, enumRebound.HorizontalRebound, v10);
                        v13_3 = v1_6;
                        v0_8 = v6_6;
                    }
                } else {
                    v13_3 = v0_7;
                    v14_6 = reflectionAngle(1f, v2, enumRebound.VerticalRebound, v10);
                    v0_8 = v17;
                }

                if (v0_8 > 0 && v13_3 > 0) {
                    boolean v16_3 = isUnknown(v0_8, v13_3, v3);
                    boolean v17_1 = adjust(((float) v9.x) + v11, ((float) v9.y) - v12_1, v3);
                    if (v17_1) {
                        if (v10 != 2 && (!mIsDraw3 || v10 != 3)) {
                            if (v10 == 1) {
                                this.drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                            }
                        } else if (v16_3) {
                            this.drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            this.drawLine(canvas, ((float) v9.x) + v11, ((float) v9.y) - v12_1, ((float) v0_8), ((float) v13_3), mLinePaint);
                        }
                    }

                    if (!mIsDraw3 && v10 == 3 || (mIsDraw3) && v10 == 5) {
                        this.drawLine(canvas, ((float) v9.x) + v11, ((float) v9.y) + v12_1, ((float) v0_8), ((float) v13_3), mLinePaint);
                    }

                    if ((v10 == 2 || (mIsDraw3) && v10 == 3) && !v16_3) {
                        if (v17_1) {
                            v15_1.drawCircle(((float) v0_8), ((float) v13_3), ((float) iUnknown9), mLinePaint);
                        }

                        if (mLocationSecond == null) {
                            mLocationSecond = new Location();
                        }

                        Location v3_4 = mLocationSecond;
                        v3_4.x = v0_8;
                        v3_4.y = v13_3;
                        if (v10 != 2) {
                            this.drawGuideLineInine(canvas, v3_4, -1f, v14_6, mRect1, 5);
                        } else if (mIsDraw3) {
                            this.drawGuideLineInine(canvas, v3_4, -1f, v14_6, mRect, 3);
                        } else {
                            this.drawGuideLineInine(canvas, v3_4, -1f, v14_6, mRect1, 3);
                        }
                    }

                    if (v10 == 4) {
                        if (mLocationSecond == null) {
                            mLocationSecond = new Location();
                        }

                        Location v1_7 = mLocationSecond;
                        v1_7.x = v0_8;
                        v1_7.y = v13_3;
                        adjust1(v1_7, v14_6, iUnknown11);
                        if (mIsDraw3) {
                            this.drawGuideLineInine(canvas, mLocationSecond, -1f, v14_6, mRect, 3);
                            return;
                        }

                        Location v3_5 = mLocationSecond;
                        Rect v6_7 = mRect1;
                        AssistLineView v1_8 = this;
                        Canvas v2_1 = canvas;
                        float v5_3 = v14_6;
                        try {
                            v1_8.drawGuideLineInine(v2_1, v3_5, -1f, v5_3, v6_7, 3);
                            return;
                        } catch (Throwable v0_9) {
                            throw v0_9;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void run(BaseObservable observable, String key, Object value) {
        if (key.hashCode() == 680769185 && (key.equals("guidelineStyle"))) {
            if (mAppState.miLineStyle == 2) {
                setLineWidth(Contants.thick);
            } else if (mAppState.miLineStyle == 1) {
                setLineWidth(Contants.normal);
            } else {
                setLineWidth(Contants.thin);
            }
        }
    }

    public void adjust1(Location location, float angle, int lineLen) {
        double len = ((float) lineLen);
        double anglePI = ((double) angle) * Math.PI / 180.0D;
        int sinLen = (int) (Math.sin(anglePI) * len);
        int cosLen = (int) (Math.cos(anglePI) * len);
        location.x = location.x + cosLen;
        location.y = location.y + sinLen;
    }

    public boolean adjust_old2line(float arg2, float arg3, Rect rect) {
        return arg2 < ((float) rect.left) || arg2 > ((float) rect.right) || arg3 < ((float) rect.top) || arg3 > ((float) rect.bottom) ? false : true;
    }

    public boolean adjust(float arg2, float arg3, Rect rect) {
        // return arg2 < ((float) rect.left) || arg2 > ((float) rect.right) || arg3 < ((float) rect.top) || arg3 > ((float) rect.bottom) ? false : true;
        return arg2 < ((float) (rect.left - iUnknown9)) || arg2 > ((float) (rect.right + iUnknown9)) || arg3 < ((float) (rect.top - iUnknown9)) || arg3 > ((float) (rect.bottom + iUnknown9)) ? false : true;
    }

    private void adjustLocation(Location location, Rect rect) {
        int v0 = location.x;
        int v1 = location.y;
        int v2 = rect.left;
        if (v0 < v2 && v2 - v0 < 4) {
            location.x = v2;
        } else {
            int v2_1 = rect.right;
            if (v0 > v2_1 && v0 - v2_1 < 4) {
                location.x = v2_1;
            }
        }

        int v0_1 = rect.top;
        if (v1 < v0_1 && v0_1 - v1 < 4) {
            location.y = v0_1;
            return;
        }

        int v7 = rect.bottom;
        if (v1 > v7 && v1 - v7 < 4) {
            location.y = v7;
        }
    }

    public boolean isUnknown(int arg3, int arg4, Rect rect) {
        if (arg3 != rect.right && arg3 != rect.left) {
            return arg4 != rect.top && arg4 != rect.bottom || arg3 >= iUnKnown3 && arg3 <= iUnknown4 && (arg3 <= iUnknown5 || arg3 >= iUnknown6) ? false : true;
        }

        return arg4 < iUnknown7 || arg4 > iUnknown8 ? true : false;
    }

    private void setLineWidth(String lineType) {
        if (lineType.equalsIgnoreCase(Contants.thick)) {
            mLinePaint.setStrokeWidth(getResources().getDisplayMetrics().density * (float) RemoteConfig.getInstance().getLong(Contants.line_width) * (BuildCompat.isS() ? 1.5f : 1.0f));
        } else if (lineType.equalsIgnoreCase(Contants.normal)) {
            mLinePaint.setStrokeWidth(getResources().getDisplayMetrics().density * 1.0f * (BuildCompat.isS() ? 1.5f : 1.0f));
        } else {
            mLinePaint.setStrokeWidth(1f * (BuildCompat.isS() ? 1.5f : 1.0f));
        }
    }

    public void setDraw3lines(boolean isDraw3) {
        if (isDraw3) {
            mIsDraw3 = true;
        } else {
            mIsDraw3 = false;
        }
    }

    public void startSufaceDraw(ALineBallsInfo ballsInfoEvent, ALineBlackFrame blackFrameEvent) {
        mBallsInfoEvent = ballsInfoEvent;
        if (blackFrameEvent != null) {
            mBlackFrameEvent = blackFrameEvent;
        }

        if (mRect2 == null && ballsInfoEvent != null && blackFrameEvent != null && blackFrameEvent.getCoordinate() != null) {
            mRect2 = new Rect();
            mRect2.top = Math.round(((float)mHeighPixels) * 0.237037f);
            mRect2.bottom = Math.round(((float)mHeighPixels) * 0.912963f);
            Rect v0 = mRect2;
            int v1 = (v0.bottom - v0.top) * 2;
            int v2 = blackFrameEvent.getCoordinate().left;
            v0.left = (mWidthPixels - blackFrameEvent.getCoordinate().left - v1) / 2 + v2;
            mRect2.right = mWidthPixels - (mWidthPixels - blackFrameEvent.getCoordinate().left - v1) / 2;
            ballsInfoEvent.getRoi();
            iUnknown9 = Math.round(((float) mRect2.height()) * 0.03f);
            iUnknown11 = iUnknown9 * 12 / 11;
            Rect v6 = mRect1;
            Rect v7 = mRect2;
            int v0_1 = v7.left;
            int v1_1 = mBallSize;
            v6.left = v0_1 - v1_1;
            v6.top = v7.top;
            v6.bottom = v7.bottom;
            v6.right = v7.right - v1_1;
            Rect v0_2 = mRect;
            int v2_1 = v7.left - v1_1;
            int v3 = iUnknown9;
            v0_2.left = v2_1 + v3;
            v0_2.top = v7.top + v3;
            v0_2.bottom = v7.bottom - v3;
            v0_2.right = v7.right - v1_1 - v3;
            iUnknown1 = Math.round(((float) v6.height()) * 0.073973f);
            iUnknown2 = Math.round(((float) mRect1.height()) * 0.063f);
            Rect v6_1 = mRect1;
            int v7_1 = v6_1.left;
            int v0_3 = iUnknown1;
            iUnKnown3 = v7_1 + v0_3;
            iUnknown4 = v6_1.right - v0_3;
            iUnknown5 = v6_1.width() / 2 + v7_1 - iUnknown2;
            iUnknown6 = mRect1.width() / 2 + mRect1.left + iUnknown2;
            Rect v6_2 = mRect1;
            int v7_2 = v6_2.top;
            int v0_4 = iUnknown1;
            iUnknown7 = v7_2 + v0_4;
            iUnknown8 = v6_2.bottom - v0_4;
        }

        sufaceDraw();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        sufaceDraw();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {

    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
    }

    public void sufaceDraw() {
        if (mBallsInfoEvent == null) {
            try {
                Canvas canvas = mSurfaceHolder.lockCanvas();
                if (canvas != null) {
                    canvas.drawColor(0, PorterDuff.Mode.CLEAR);
                    mSurfaceHolder.unlockCanvasAndPost(canvas);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                Canvas canvas = mSurfaceHolder.lockCanvas();
                if (canvas != null) {
                    canvas.drawColor(0, PorterDuff.Mode.CLEAR);
                    if (!RemoteConfig.getInstance().isSupport3Line()) {
                        MLog.e("", "useOld2Line");
                        drawGuideLine_old2line(canvas);
                    } else {
                        MLog.e("", "useNew3Line");
                        drawGuideLine(canvas);
                    }
                    mSurfaceHolder.unlockCanvasAndPost(canvas);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public final float reflectionAngle(float arg16, float arg17, enumRebound arg18, int arg19) {
        float v0_1;
        float v4;
        if (arg19 != 1 && arg19 != 2) {
            v4 = 90f;
        } else {
            float v3 = mBallsInfoEvent.getLineAngle() - mBallsInfoEvent.getShortlineAngle1();
            v4 = ((float) Math.cos(((double) v3) * 3.141593 / 180)) * 90f;
            MLog.e("ReflectionAngle", String.format("line_angle: %f, theta: %f, velocity: %f, new_velocity: %f", ((float) mBallsInfoEvent.getShortlineAngle1()), ((float) v3), ((float) 90f), ((float) v4)));
        }

        if (arg17 >= 0f && arg17 < 90f) {
            float v0 = reviseAngle(((double) v4), (arg18 == enumRebound.HorizontalRebound ? 180f - arg17 * 2f : arg17 * 2f), arg19, arg18);
            v0_1 = arg18 == enumRebound.HorizontalRebound ? (180f - v0) / 2f : v0 / 2f;
        } else if (arg17 >= 90f && arg17 < 180f) {
            float v0_2 = reviseAngle(((double) v4), (arg18 == enumRebound.HorizontalRebound ? arg17 * 2f - 180f : 360f - arg17 * 2f), arg19, arg18);
            v0_1 = arg18 == enumRebound.HorizontalRebound ? (v0_2 + 180f) / 2f : (360f - v0_2) / 2f;
        } else if (arg17 > 180f && arg17 < 270f) {
            float v0_3 = reviseAngle(((double) v4), (arg18 == enumRebound.HorizontalRebound ? 540f - arg17 * 2f : arg17 * 2f - 360f), arg19, arg18);
            v0_1 = arg18 == enumRebound.HorizontalRebound ? (540f - v0_3) / 2f : (v0_3 + 360f) / 2f;
        } else if (arg17 >= 270f && arg17 < 360f) {
            float v0_4 = reviseAngle(((double) v4), (arg18 == enumRebound.HorizontalRebound ? arg17 * 2f - 540f : 720f - arg17 * 2f), arg19, arg18);
            v0_1 = arg18 == enumRebound.HorizontalRebound ? (v0_4 + 540f) / 2f : (720f - v0_4) / 2f;
        } else {
            v0_1 = arg17;
        }

        float v0_5 = arg18 == enumRebound.HorizontalRebound ? 360f - v0_1 : 180f - v0_1;
        return v0_5 >= 0f ? v0_5 : v0_5 + 360f;
    }

    public final float reviseAngle(double arg1, double arg2, int arg3, enumRebound iRebound) {
        double v10;
        double v1;
        if (arg3 == 4) {
            v1 = (3.0E-4d * arg2 * arg2) + (1.0005d * arg2);
            mEnumRebound = iRebound;
            dUnknown10 = arg2;
        } else if (arg3 == 2) {
            if (iRebound == enumRebound.HorizontalRebound) {
                v10 = ((((Math.pow(arg1, 2.0d) * 0.0020056917d) + ((Math.pow(arg1, 4.0d) * 6.36E-8d) - (Math.pow(arg1, 3.0d) * 1.83873E-5d))) - (arg1 * 0.0974962959d)) + 2.7922389487d) * arg2;
            } else {
                v10 = ((((9.2393E-6d * arg1) * arg1) - (arg1 * 6.002806E-4d)) + 0.9999949915d) * arg2;
            }

            mEnumRebound = iRebound;
            dUnknown10 = arg2;
            v1 = v10;
        } else if (arg3 != 3) {
            v1 = arg2;
        } else if (mEnumRebound == enumRebound.HorizontalRebound && iRebound == enumRebound.HorizontalRebound) {
            v1 = (dUnknown10 * 0.8822089285d) + (((Math.pow(dUnknown10, 3.0d) * 2.811864E-4d) + (Math.pow(dUnknown10, 4.0d) * -1.5698E-6d)) - (Math.pow(dUnknown10, 2.0d) * 0.0107807312d));
        } else if (mEnumRebound == enumRebound.VerticalRebound && iRebound == enumRebound.VerticalRebound) {
            v1 = -0.0071650614d * dUnknown10 * dUnknown10 + dUnknown10 * 0.9359630168d;
        } else if (mEnumRebound == enumRebound.VerticalRebound && iRebound == enumRebound.HorizontalRebound) {
            double v3_1 = Math.pow(dUnknown10, 4) * -7.948E-7d;
            v1 = 179.8054699962d + (Math.pow(dUnknown10, 3) * 1.8661E-4d + v3_1 - Math.pow(dUnknown10, 2.0d) * 0.0135976114d - dUnknown10 * 0.5269061041d);
        } else if (mEnumRebound == enumRebound.HorizontalRebound && iRebound == enumRebound.VerticalRebound) {
            double v3_2 = Math.pow(dUnknown10, 3.0d) * -7.48091E-5d;
            v1 = 378.1665339508d + (Math.pow(dUnknown10, 2) * 0.0307228063d + v3_2 - dUnknown10 * 5.2072128783d);
        } else {
            v1 = arg2;
        }

        double v0 = 0;
        if (v1 >= v0) {
            v0 = v1 <= 180 ? v1 : arg2;
        }

        if (arg3 == 3) {
            MLog.e("reviseAngle", String.format("%f", ((double) v0)));
        }

        return (float) v0;
    }
}
