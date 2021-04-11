package com.lj.aimlinepro.process;

import android.graphics.Point;

import com.lj.aimlinepro.utils.APCustomUtils;

public class APAnthorResult {
    public Point mLeftPoint;
    public Point mCenterPoint;
    public Point mRightPoint;
    public float mScale;
    public int mLeftOffset;
    public int mTopOffset;

    public APAnthorResult() {
        mScale = 1f;
        mLeftOffset = 0;
        mTopOffset = 0;
    }

    public APAnthorResult(Point leftPoint, Point centerPoint, Point rightPoint) {
        this.mScale = 1f;
        this.mLeftOffset = 0;
        this.mTopOffset = 0;
        this.mLeftPoint = leftPoint;
        this.mCenterPoint = centerPoint;
        this.mRightPoint = rightPoint;
    }

    @Override
    public String toString() {
        StringBuilder strInfo = APCustomUtils.append("APAnthorResult{leftPoint=");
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
