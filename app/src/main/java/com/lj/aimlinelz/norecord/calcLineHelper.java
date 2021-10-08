package com.lj.aimlinelz.norecord;

import android.graphics.PointF;
import android.graphics.RectF;

import com.lj.aimlinelz.utils.MLog;

import np.annotation.NPVMP;

@NPVMP
public class calcLineHelper {
    public static double dUnknown10 = 0.0D;

    public enum typeRebound {
        HorizontalRebound,
        VerticalRebound,
        InvalidReboundDirection;
    }

    public static typeRebound mframeRebound;

    // https://www.jianshu.com/p/1247d8ff32fa
    public static float calcAngle(PointF centerPoint, PointF touchPoint) {
        float lenX = touchPoint.x - centerPoint.x;  // 两点在X轴的距离
        float lenY = touchPoint.y - centerPoint.y; // 两点在Y轴距离
        float lenXY = (float) Math.sqrt(lenX * lenX + lenY * lenY); // 两点距离
        double radian = Math.acos(lenX / lenXY) * (touchPoint.y < centerPoint.y ? -1 : 1); // 计算弧度
        float tmp = Math.round(radian / Math.PI * 180); // 计算角度
        float angle = tmp >= 0 ? tmp : 360 + tmp;
        return angle;
    }

    public static typeRebound calcTypeRebound(PointF centerPoint, PointF touchPoint, RectF rcFrame) {
        float angle = calcAngle(centerPoint, touchPoint);
        float angleBtmRight = calcAngle(centerPoint, new PointF(rcFrame.right, rcFrame.bottom));
        float angleBtmLeft = calcAngle(centerPoint, new PointF(rcFrame.left, rcFrame.bottom));
        float angleTopLeft = calcAngle(centerPoint, new PointF(rcFrame.left, rcFrame.top));
        float angleTopRight = calcAngle(centerPoint, new PointF(rcFrame.right, rcFrame.top));
//        Log.e("hgy414", "" + angle + " br:" + angleBtmRight + " bl:"
//                + angleBtmLeft + " tl:" + angleTopLeft + " tr:" + angleTopRight);
        if (angle >= angleBtmRight && angle < angleBtmLeft) {
            //Log.e("hgy414", "触碰下边界");
            return typeRebound.HorizontalRebound;
        } else if (angle >= angleBtmLeft && angle < angleTopLeft) {
            //Log.e("hgy414", "触碰左边界");
            return typeRebound.VerticalRebound;
        } else if (angle >= angleTopLeft && angle < angleTopRight) {
            //Log.e("hgy414", "触碰上边界");
            return typeRebound.HorizontalRebound;
        } else {
            //Log.e("hgy414", "触碰右边界");
            return typeRebound.VerticalRebound;
        }
    }

    // 计算公式 https://zhidao.baidu.com/question/156772729.html?qbl=relate_question_3
    public static calcLineData calcTouchFramePoint(PointF centerPoint, PointF touchPoint, RectF rcFrame) {
        float angle = calcAngle(centerPoint, touchPoint);
        return calcTouchFramePoint(centerPoint, angle, rcFrame);
    }

    public static calcLineData calcTouchFramePoint(PointF centerPoint, float angle, RectF rcFrame) {
        float radian = (float) (angle * Math.PI / 180f);
        calcLineData ret = new calcLineData(centerPoint, typeRebound.InvalidReboundDirection);
        float angleBtmRight = calcAngle(centerPoint, new PointF(rcFrame.right, rcFrame.bottom));
        float angleBtmLeft = calcAngle(centerPoint, new PointF(rcFrame.left, rcFrame.bottom));
        float angleTopLeft = calcAngle(centerPoint, new PointF(rcFrame.left, rcFrame.top));
        float angleTopRight = calcAngle(centerPoint, new PointF(rcFrame.right, rcFrame.top));
        if (angle >= angleBtmRight && angle < angleBtmLeft) {
            //Log.e("hgy414", "触碰下边界");
            float lineY = rcFrame.bottom - centerPoint.y;
            ret.mPoint.x = (float) (centerPoint.x + lineY / Math.tan(radian));
            ret.mPoint.y = rcFrame.bottom;
            ret.mType = typeRebound.HorizontalRebound;
        } else if (angle >= angleBtmLeft && angle < angleTopLeft) {
            //Log.e("hgy414", "触碰左边界");
//            if (angle == 180f) {
//                ret.mPoint.y = centerPoint.y;
//            } else { // tan（A - 90）=-cotA
//                float newangle = angle - 90f;
//                radian = (float) (newangle * Math.PI / 180f);
//                float lineX = rcFrame.left - centerPoint.x;
//                ret.mPoint.y = (float) (centerPoint.y - lineX / Math.tan(radian));
//            }
            // ==> 简化代码 tan（A - 90）=-cotA
            float lineX = rcFrame.left - centerPoint.x;
            ret.mPoint.y = (float) (centerPoint.y + lineX * Math.tan(radian));
            ret.mPoint.x = rcFrame.left;
            ret.mType = typeRebound.VerticalRebound;
        } else if (angle >= angleTopLeft && angle < angleTopRight) {
            //Log.e("hgy414", "触碰上边界");
//            if (angle == 270f) {
//                ret.mPoint.x = centerPoint.x;
//            } else {
//                float newangle = angle - 180f;
//                radian = (float) (newangle * Math.PI / 180f);
//                float lineY = rcFrame.top - centerPoint.y;
//                ret.mPoint.x = (float) (centerPoint.x + lineY / Math.tan(radian));
//            }
            // ==> 简化代码 tan（A - 180）= tanA
            float lineY = rcFrame.top - centerPoint.y;
            ret.mPoint.x = (float) (centerPoint.x + lineY / Math.tan(radian));
            ret.mPoint.y = rcFrame.top;
            ret.mType = typeRebound.HorizontalRebound;
        } else {
            //Log.e("hgy414", "触碰右边界");
//            if (angle == 360f) {
//                ret.mPoint.y = centerPoint.y;
//            } else {
//                float newangle = angle - 270f;
//                radian = (float) (newangle * Math.PI / 180f);
//                float lineX = rcFrame.right - centerPoint.x;
//                ret.mPoint.y = (float) (centerPoint.y - lineX / Math.tan(radian));
//            }
            // ==> 简化代码 tan（A - 270）=-cotA
            float lineX = rcFrame.right - centerPoint.x;
            ret.mPoint.y = (float) (centerPoint.y + lineX * Math.tan(radian));
            ret.mPoint.x = rcFrame.right;
            ret.mType = typeRebound.VerticalRebound;
        }
        return ret;
    }

    public static boolean isCanReflect(calcLineData lineData, RectF rcFrame, float radius) {
        try {
            if (lineData.mType == typeRebound.HorizontalRebound) {
                if (lineData.mPoint.x > rcFrame.left + 1.5 * radius && lineData.mPoint.x < (rcFrame.left + rcFrame.width() / 2 - 1.5 * radius)) {
                    return true;
                } else if (lineData.mPoint.x > (rcFrame.left + rcFrame.width() / 2 + 1.5 * radius) && lineData.mPoint.x < (rcFrame.right - 1.5 * radius)) {
                    return true;
                }
            } else if (lineData.mType == typeRebound.VerticalRebound) {
                if (lineData.mPoint.y < rcFrame.bottom - 1.5*radius && lineData.mPoint.y > rcFrame.top + 1.5*radius) {
                    return true;
                }
            }
        } catch (Throwable e) {
            //
        }
        return false;
    }

    public static float calcReflectionAngle_Direct(float incomingAngle, typeRebound reboundOrientation, int local_type, float xVelocity, float yVelocity) {
        float v0_1;
        float new_velocity;
        if (local_type != 1 && local_type != 2) {
            new_velocity = 90f;
        } else {
            new_velocity = (float) (Math.sqrt(xVelocity * xVelocity + yVelocity * yVelocity) * 90f);
            MLog.e("ReflectionAngle", String.format("velocity: %f, new_velocity: %f", 90f, new_velocity));
        }

        if (incomingAngle >= 0f && incomingAngle < 90f) {
            float reviseAngle = reviseAngle(new_velocity, (reboundOrientation == typeRebound.HorizontalRebound ? 180f - incomingAngle * 2f : incomingAngle * 2f), local_type, reboundOrientation);
            v0_1 = reboundOrientation == typeRebound.HorizontalRebound ? (180f - reviseAngle) / 2f : reviseAngle / 2f;
        } else if (incomingAngle >= 90f && incomingAngle < 180f) {
            float reviseAngle = reviseAngle(new_velocity, (reboundOrientation == typeRebound.HorizontalRebound ? incomingAngle * 2f - 180f : 360f - incomingAngle * 2f), local_type, reboundOrientation);
            v0_1 = reboundOrientation == typeRebound.HorizontalRebound ? (reviseAngle + 180f) / 2f : (360f - reviseAngle) / 2f;
        } else if (incomingAngle > 180f && incomingAngle < 270f) {
            float reviseAngle = reviseAngle(new_velocity, (reboundOrientation == typeRebound.HorizontalRebound ? 540f - incomingAngle * 2f : incomingAngle * 2f - 360f), local_type, reboundOrientation);
            v0_1 = reboundOrientation == typeRebound.HorizontalRebound ? (540f - reviseAngle) / 2f : (reviseAngle + 360f) / 2f;
        } else if (incomingAngle >= 270f && incomingAngle < 360f) {
            float reviseAngle = reviseAngle(new_velocity, (reboundOrientation == typeRebound.HorizontalRebound ? incomingAngle * 2f - 540f : 720f - incomingAngle * 2f), local_type, reboundOrientation);
            v0_1 = reboundOrientation == typeRebound.HorizontalRebound ? (reviseAngle + 540f) / 2f : (720f - reviseAngle) / 2f;
        } else {
            v0_1 = incomingAngle;
        }

        float v0_5 = reboundOrientation == typeRebound.HorizontalRebound ? 360f - v0_1 : 180f - v0_1;
        return v0_5 >= 0f ? v0_5 : v0_5 + 360f;
    }

    public static float calcReflectionAngle(float incomingAngle, typeRebound reboundOrientation, int local_type, float lineAngle, float shortLineAngle1) {
        float v0_1;
        float new_velocity;
        if (local_type != 1 && local_type != 2) {
            new_velocity = 90f;
        } else {
            float theta = lineAngle - shortLineAngle1;
            new_velocity = ((float) Math.cos(theta * Math.PI / 180)) * 90f;
            MLog.e("ReflectionAngle", String.format("line_angle: %f, theta: %f, velocity: %f, new_velocity: %f", shortLineAngle1, theta, 90f, new_velocity));
        }

        if (incomingAngle >= 0f && incomingAngle < 90f) {
            float reviseAngle = reviseAngle(new_velocity, (reboundOrientation == typeRebound.HorizontalRebound ? 180f - incomingAngle * 2f : incomingAngle * 2f), local_type, reboundOrientation);
            v0_1 = reboundOrientation == typeRebound.HorizontalRebound ? (180f - reviseAngle) / 2f : reviseAngle / 2f;
        } else if (incomingAngle >= 90f && incomingAngle < 180f) {
            float reviseAngle = reviseAngle(new_velocity, (reboundOrientation == typeRebound.HorizontalRebound ? incomingAngle * 2f - 180f : 360f - incomingAngle * 2f), local_type, reboundOrientation);
            v0_1 = reboundOrientation == typeRebound.HorizontalRebound ? (reviseAngle + 180f) / 2f : (360f - reviseAngle) / 2f;
        } else if (incomingAngle > 180f && incomingAngle < 270f) {
            float reviseAngle = reviseAngle(new_velocity, (reboundOrientation == typeRebound.HorizontalRebound ? 540f - incomingAngle * 2f : incomingAngle * 2f - 360f), local_type, reboundOrientation);
            v0_1 = reboundOrientation == typeRebound.HorizontalRebound ? (540f - reviseAngle) / 2f : (reviseAngle + 360f) / 2f;
        } else if (incomingAngle >= 270f && incomingAngle < 360f) {
            float reviseAngle = reviseAngle(new_velocity, (reboundOrientation == typeRebound.HorizontalRebound ? incomingAngle * 2f - 540f : 720f - incomingAngle * 2f), local_type, reboundOrientation);
            v0_1 = reboundOrientation == typeRebound.HorizontalRebound ? (reviseAngle + 540f) / 2f : (720f - reviseAngle) / 2f;
        } else {
            v0_1 = incomingAngle;
        }

        float v0_5 = reboundOrientation == typeRebound.HorizontalRebound ? 360f - v0_1 : 180f - v0_1;
        return v0_5 >= 0f ? v0_5 : v0_5 + 360f;
    }

    public static float reviseAngle(double velocity, double arg2, int type, typeRebound reboundOrientation) {
        double v10;
        double v1;
        if (type == 4) {
            v1 = (3.0E-4d * arg2 * arg2) + (1.0005d * arg2);
            mframeRebound = reboundOrientation;
            dUnknown10 = arg2;
        } else if (type == 2) {
            if (reboundOrientation == typeRebound.HorizontalRebound) {
                v10 = ((((Math.pow(velocity, 2.0d) * 0.0020056917d) + ((Math.pow(velocity, 4.0d) * 6.36E-8d) - (Math.pow(velocity, 3.0d) * 1.83873E-5d))) - (velocity * 0.0974962959d)) + 2.7922389487d) * arg2;
            } else {
                v10 = ((((9.2393E-6d * velocity) * velocity) - (velocity * 6.002806E-4d)) + 0.9999949915d) * arg2;
            }

            mframeRebound = reboundOrientation;
            dUnknown10 = arg2;
            v1 = v10;
        } else if (type != 3) {
            v1 = arg2;
        } else if (mframeRebound == typeRebound.HorizontalRebound && reboundOrientation == typeRebound.HorizontalRebound) {
            v1 = (dUnknown10 * 0.8822089285d) + (((Math.pow(dUnknown10, 3.0d) * 2.811864E-4d) + (Math.pow(dUnknown10, 4.0d) * -1.5698E-6d)) - (Math.pow(dUnknown10, 2.0d) * 0.0107807312d));
        } else if (mframeRebound == typeRebound.VerticalRebound && reboundOrientation == typeRebound.VerticalRebound) {
            v1 = -0.0071650614d * dUnknown10 * dUnknown10 + dUnknown10 * 0.9359630168d;
        } else if (mframeRebound == typeRebound.VerticalRebound && reboundOrientation == typeRebound.HorizontalRebound) {
            double v3_1 = Math.pow(dUnknown10, 4) * -7.948E-7d;
            v1 = 179.8054699962d + (Math.pow(dUnknown10, 3) * 1.8661E-4d + v3_1 - Math.pow(dUnknown10, 2.0d) * 0.0135976114d - dUnknown10 * 0.5269061041d);
        } else if (mframeRebound == typeRebound.HorizontalRebound && reboundOrientation == typeRebound.VerticalRebound) {
            double v3_2 = Math.pow(dUnknown10, 3.0d) * -7.48091E-5d;
            v1 = 378.1665339508d + (Math.pow(dUnknown10, 2) * 0.0307228063d + v3_2 - dUnknown10 * 5.2072128783d);
        } else {
            v1 = arg2;
        }

        double v0 = 0;
        if (v1 >= v0) {
            v0 = v1 <= 180 ? v1 : arg2;
        }

        if (type == 3) {
            MLog.e("reviseAngle", String.format("%f", ((double) v0)));
        }

        return (float) v0;
    }

    public static class calcLineData {
        public PointF mPoint;
        public typeRebound mType;

        public calcLineData(PointF mPoint, typeRebound mType) {
            this.mPoint = new PointF(mPoint.x, mPoint.y);
            this.mType = mType;
        }

        @Override
        public String toString() {
            return "calcLineData{" +
                    "mPoint=" + mPoint +
                    ", mType=" + mType +
                    '}';
        }
    }
}

