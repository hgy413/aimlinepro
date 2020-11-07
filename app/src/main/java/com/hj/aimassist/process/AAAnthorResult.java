package com.hj.aimassist.process;

import android.graphics.Point;

import com.hj.aimassist.utils.AACustomUtils;

public class AAAnthorResult {
    public Point mLeftPoint;
    public Point mCenterPoint;
    public Point mRightPoint;
    public float mScale;
    public int mLeftOffset;
    public int mTopOffset;

    public AAAnthorResult() {
        mScale = 1f;
        mLeftOffset = 0;
        mTopOffset = 0;
    }

    public AAAnthorResult(Point leftPoint, Point centerPoint, Point rightPoint) {
        this.mScale = 1f;
        this.mLeftOffset = 0;
        this.mTopOffset = 0;
        this.mLeftPoint = leftPoint;
        this.mCenterPoint = centerPoint;
        this.mRightPoint = rightPoint;
    }

    @Override
    public String toString() {
        StringBuilder strInfo = AACustomUtils.append("AAAnthorResult{leftPoint=");
        strInfo.append(this.mLeftPoint);
        strInfo.append(", centerPoint=");
        strInfo.append(this.mCenterPoint);
        strInfo.append(", rightPoint=");
        strInfo.append(this.mRightPoint);
        strInfo.append(", scale=");
        strInfo.append(this.mScale);
        strInfo.append(", leftOffset=");
        strInfo.append(this.mLeftOffset);
        strInfo.append(", topOffset=");
        strInfo.append(this.mTopOffset);
        strInfo.append('}');
        return strInfo.toString();
    }
}
