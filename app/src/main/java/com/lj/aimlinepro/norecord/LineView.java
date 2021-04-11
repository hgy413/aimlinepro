package com.lj.aimlinepro.norecord;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

import com.lj.aimlinepro.utils.APCustomUtils;

public class LineView extends View {
    private Paint mLinePaint = new Paint();
    private float[] mLinePts;
    private float[] mWhiteLinePts;
    private boolean mIsClear = true;

    private Rect mRadiusRect;
    private float mRadius;
    private RectF mFrameRect;
    public void clearLinePts() {
        mIsClear = true;
    }

    public void setFrameRect(RectF rcFrame) {
        mIsClear = false;
        mFrameRect = rcFrame;

        initRadius();
    }

    public void setLinePts(float[] linePts, float[] whiteLinePts) {
        mIsClear = false;
        mLinePts = linePts;
        mWhiteLinePts = whiteLinePts;

        initRadius();
    }

    public void setLineWidth(int lineType) {
        switch (lineType) {
            case 0:
                mLinePaint.setStrokeWidth(1f);
                break;
            case 1:
                mLinePaint.setStrokeWidth(getResources().getDisplayMetrics().density * 1.0f);
                break;
            default:
                mLinePaint.setStrokeWidth(getResources().getDisplayMetrics().density * 2.0f);
                break;
        }
    }

    public float getRadius() {
        initRadius();
        return mRadius;
    }

    private void initRadius() {
        if (mRadius == 0) {
            int widthPixels = APCustomUtils.getWidthPixels(getContext());
            int heighPixels = APCustomUtils.getHeightPixels(getContext());
            mRadiusRect = new Rect();
            mRadiusRect.top = Math.round(((float) heighPixels) * 0.237037f);
            mRadiusRect.bottom = Math.round(((float) heighPixels) * 0.912963f);
            int v1 = (mRadiusRect.bottom - mRadiusRect.top) * 2;
            mRadiusRect.right = widthPixels - (widthPixels - v1) / 2;
            mRadius = ((float) mRadiusRect.height()) * 0.03f;
        }
    }

    private void initPaint() {
        mLinePaint.setAntiAlias(true);
        mLinePaint.setColor(Color.parseColor("#ffd822"));
        mLinePaint.setStyle(Paint.Style.STROKE);
    }

    public LineView(Context context) {
        super(context);
        initPaint();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
        if (!mIsClear) {
//            if (mFrameRect != null && !mFrameRect.isEmpty()) {
//                canvas.drawRect(mFrameRect, mLinePaint);
//            }

            if (mLinePts[2] != 0 && mLinePts[3] != 0) {
                canvas.drawCircle(mLinePts[2],mLinePts[3], mRadius, mLinePaint);
            }
            if (mLinePts[6] != 0 && mLinePts[7] != 0) {
                canvas.drawCircle(mLinePts[6],mLinePts[7], mRadius, mLinePaint);
            }
            if (mLinePts[10] != 0 && mLinePts[11] != 0) {
                canvas.drawCircle(mLinePts[10],mLinePts[11], mRadius, mLinePaint);
            }
            if (mLinePts[14] != 0 && mLinePts[15] != 0) {
                canvas.drawCircle(mLinePts[14],mLinePts[15], mRadius, mLinePaint);
            }

            canvas.drawLines(mLinePts, mLinePaint);

            canvas.drawLines(mWhiteLinePts, mLinePaint);
        }
    }
}
