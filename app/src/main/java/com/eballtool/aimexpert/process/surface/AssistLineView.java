package com.eballtool.aimexpert.process.surface;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowManager;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.process.AnthorResult;
import com.eballtool.aimexpert.AppState;
import com.eballtool.aimexpert.process.BaseObservable;
import com.eballtool.aimexpert.process.ScreenLocationManager;
import com.eballtool.aimexpert.process.ui.MyWindowManager;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.eballtool.aimexpert.utils.WindowManagerUtils;
import com.eballtool.aimexpert.aexpert.mycore.ACoreBallsInfo;
import com.eballtool.aimexpert.aexpert.mycore.ACoreBlackFrame;

public class AssistLineView extends SurfaceView implements SurfaceHolder.Callback, BaseObservable.BaseObservableCallback {
    public SurfaceHolder mSurfaceHolder;
    public ACoreBallsInfo mBallsInfoEvent;
    public ACoreBlackFrame mBlackFrameEvent;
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

    public AssistLineView(Context context) {
        super(context);
        mAppState = MainApp.getApp().getAppState();
        mAppState.registerCallBack(this);

        //
        mSurfaceHolder = getHolder();
        mSurfaceHolder = getHolder();
        mSurfaceHolder.addCallback(this);
        setZOrderOnTop(true);
        mSurfaceHolder.setFormat(PixelFormat.TRANSLUCENT);

        //
        mLinePaint = new Paint();
        mLinePaint.setAntiAlias(true);
        mLinePaint.setColor(Color.parseColor("#80FFFFFF"));
        mLinePaint.setStyle(Paint.Style.STROKE);
        if (mAppState.miLineStyle == 1) {
            setLineWidth("thick");
        } else {
            setLineWidth("thin");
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
    }

    @Override
    public String getKey() {
        return "AssistLineView";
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

    public final void drawGuideLineInine(Canvas canvas, Location location, float shortLineLen, float shortLineAngle, Rect rect, int lineIndex) {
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
                boolean v16 = v8.adjust(((float) v9.x) + v10_2, ((float) v9.y) + v19, v2);
                if (v16) {
                    int v7 = lineIndex;
                    if (v7 != 2) {
                        v15 = v7;
                        if (v15 == 1) {
                            drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                        }
                    } else if (v14) {
                        drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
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
                    drawGuideLineInine(canvas, v3_2, shortLineLen, v13_1, v8.mRect1, 3);
                }

                if (v15 == 4) {
                    if (v8.mLocationSecond == null) {
                        v8.mLocationSecond = new Location();
                    }

                    Location v1_1 = v8.mLocationSecond;
                    v1_1.x = v11_3;
                    v1_1.y = v12;
                    v8.adjust1(v1_1, v13_1, v8.iUnknown9);
                    drawGuideLineInine(canvas, v8.mLocationSecond, shortLineLen, v13_1, v8.mRect1, 3);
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
                boolean v16_1 = v13_2.adjust(((float) v9.x) - v10_2, ((float) v9.y) + v19_1, v2);
                if (v16_1) {
                    if (v15_1 == 2) {
                        if (v14_1) {
                            drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            drawLine(canvas, ((float) v9.x) - v10_2, ((float) v9.y) + v19_1, ((float) v8_1), ((float) v11_4), v13_2.mLinePaint);
                        }
                    } else if (v15_1 == 1) {
                        drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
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
                    drawGuideLineInine(canvas, v3_3, shortLineLen, v12_1, v13_2.mRect1, 3);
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
                drawGuideLineInine(canvas, v13_2.mLocationSecond, shortLineLen, v12_1, v13_2.mRect1, 3);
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
                boolean v16_2 = v13_3.adjust(((float) v9.x) - v10_2, ((float) v9.y) - v19_1, v2);
                if (v16_2) {
                    if (v15_1 == 2) {
                        if (v14_2) {
                            drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            drawLine(canvas, ((float) v9.x) - v10_2, ((float) v9.y) - v19_1, ((float) v8_3), ((float) v11_5), v13_3.mLinePaint);
                        }
                    } else if (v15_1 == 1) {
                        drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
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
                    drawGuideLineInine(canvas, v3_4, shortLineLen, v12_2, v13_3.mRect1, 3);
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
                drawGuideLineInine(canvas, v13_3.mLocationSecond, shortLineLen, v12_2, v13_3.mRect1, 3);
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
                boolean v16_3 = v13_4.adjust(((float) v9.x) + v10_2, ((float) v9.y) - v19_1, v2);
                if (v16_3) {
                    if (v15_1 == 2) {
                        if (v14_3) {
                            drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
                        } else {
                            drawLine(canvas, ((float) v9.x) + v10_2, ((float) v9.y) - v19_1, ((float) v8_4), ((float) v11_6), v13_4.mLinePaint);
                        }
                    } else if (v15_1 == 1) {
                        drawCompaLine(canvas, location, shortLineLen, shortLineAngle);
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
                    drawGuideLineInine(canvas, v3_5, shortLineLen, v12_3, v13_4.mRect1, 3);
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
                        v1_5.drawGuideLineInine(v2_1, v3_6, v4_4, v5_3, v6_7, 3);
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

    @Override
    public void run(BaseObservable observable, String key, Object value) {
        if (key.hashCode() == 680769185 && (key.equals("guidelineStyle"))) {
            if (mAppState.miLineStyle == 1) {
                setLineWidth("thick");
            } else {
                setLineWidth("thin");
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

    public boolean adjust(float arg2, float arg3, Rect rect) {
        return arg2 < ((float) rect.left) || arg2 > ((float) rect.right) || arg3 < ((float) rect.top) || arg3 > ((float) rect.bottom) ? false : true;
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
        if (lineType.equalsIgnoreCase("thick")) {
            mLinePaint.setStrokeWidth(getResources().getDisplayMetrics().density * (float) RemoteConfig.getInstance().getLong(Contant.line_width));
            return;
        }

        mLinePaint.setStrokeWidth(1f);
    }

    public void setDraw3lines(boolean isDraw3) {
        if (isDraw3) {
            mIsDraw3 = true;
        } else {
            mIsDraw3 = false;
        }
    }

    public void startSufaceDraw(ACoreBallsInfo ballsInfoEvent, ACoreBlackFrame blackFrameEvent) {
        mBallsInfoEvent = ballsInfoEvent;
        if (blackFrameEvent != null) {
            mBlackFrameEvent = blackFrameEvent;
        }

        if (mRect2 == null && ballsInfoEvent != null && blackFrameEvent != null && blackFrameEvent.getCoordinate() != null) {
            mRect2 = new Rect();
            mRect2.top = Math.round(((float) mHeighPixels) * 0.237037f);
            mRect2.bottom = Math.round(((float) mHeighPixels) * 0.912963f);
            Rect v0 = mRect2;
            int v1 = (v0.bottom - v0.top) * 2;
            int v2 = blackFrameEvent.getCoordinate().left;
            v0.left = (mWidthPixels - blackFrameEvent.getCoordinate().left - v1) / 2 + v2;
            mRect2.right = mWidthPixels - (mWidthPixels - blackFrameEvent.getCoordinate().left - v1) / 2;
            ballsInfoEvent.getRoi();
            iUnknown9 = Math.round(((float) mRect2.height()) * 0.03f);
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
                    drawGuideLine(canvas);
                    mSurfaceHolder.unlockCanvasAndPost(canvas);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
