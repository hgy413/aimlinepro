package com.hj.aimassist.norecord;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.view.View;

import com.hj.aimassist.utils.AACustomUtils;

public class LineView extends View {
    private Paint mPaint = new Paint();
    private float[] mLinePts;
    private boolean mIsClear = true;

    private Rect mRadiusRect;
    private int mRadius;
    private Paint mCirclePaint = new Paint();

    public void clearLinePts() {
        mIsClear = true;
    }

    public void setLinePts(float[] linePts) {
        mIsClear = false;
        mLinePts = linePts;

        initRadius();
    }

    private void initRadius() {
        if (mRadius == 0) {
            int widthPixels = AACustomUtils.getWidthPixels(getContext());
            int heighPixels = AACustomUtils.getHeightPixels(getContext());
            mRadiusRect = new Rect();
            mRadiusRect.top = Math.round(((float) heighPixels) * 0.237037f);
            mRadiusRect.bottom = Math.round(((float) heighPixels) * 0.912963f);
            int v1 = (mRadiusRect.bottom - mRadiusRect.top) * 2;
            mRadiusRect.right = widthPixels - (widthPixels - v1) / 2;
            mRadius = Math.round(((float) mRadiusRect.height()) * 0.03f);
        }
    }

    private void initPaint() {
        mPaint.setColor(Color.WHITE);
        mPaint.setAntiAlias(true);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setStrokeWidth(6f);

        mCirclePaint.setColor(Color.WHITE);
        mCirclePaint.setAntiAlias(true);
        mCirclePaint.setStyle(Paint.Style.STROKE);
        mCirclePaint.setStrokeWidth(6f);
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
            if (mLinePts[12] !=0 && mLinePts[13] != 0) {
                canvas.drawCircle(mLinePts[12],mLinePts[13], mRadius, mCirclePaint);
                mLinePts[6] = mLinePts[12];
                mLinePts[7] = mLinePts[13];
            }
            canvas.drawLines(mLinePts, mPaint);
        }
    }
}
