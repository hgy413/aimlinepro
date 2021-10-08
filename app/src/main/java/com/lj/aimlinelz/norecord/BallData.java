package com.lj.aimlinelz.norecord;

import androidx.annotation.Keep;

import com.google.gson.annotations.SerializedName;


public class BallData {

    /**
     * {"Ball":{"A":{"x1":%f,"y1":%f,"x2":%f,"y2":%f},"B":{"x1":%f,"y1":%f,"x2":%f,"y2":%f},
     * "Rebound":{"x1":%f,"y1":%f,"x2":%f,"y2":%f}}}
     */

    @SerializedName("Ball")
    private BallBean ball;

    public BallBean getBall() {
        return ball;
    }

    public void setBall(BallBean ball) {
        this.ball = ball;
    }

    public static class BallBean {
        @SerializedName("A")
        private LineBean a;
        @SerializedName("B")
        private LineBean b;
        @SerializedName("Rebound")
        private LineBean rebound;
        @SerializedName("Frame")
        private LineBean frame; // 左下角，右上角，形成的小矩形向内缩进了球的半径大小
        @SerializedName("G")
        private LineBean g; // 母球延长线
        @SerializedName("H")
        private LineBean h; // 扩展延长线, x1记录x坐标的力度, y1记录y坐标的力度， x2, y2暂时不用
        @SerializedName("BallBRebound")
        private LineBean ballBRebound;

        public LineBean getA() {
            return a;
        }

        public void setA(LineBean a) {
            this.a = a;
        }

        public LineBean getB() {
            return b;
        }

        public void setB(LineBean b) {
            this.b = b;
        }

        public LineBean getRebound() {
            return rebound;
        }

        public void setRebound(LineBean rebound) {
            this.rebound = rebound;
        }

        public LineBean getFrame() {
            return frame;
        }

        public void setFrame(LineBean frame) {
            this.frame = frame;
        }

        public LineBean getG() {
            return g;
        }

        public void setG(LineBean g) {
            this.g = g;
        }

        public LineBean getH() {
            return h;
        }

        public void setH(LineBean h) {
            this.h = h;
        }

        public LineBean getBallBRebound() {
            return ballBRebound;
        }

        public void setBallBRebound(LineBean ballBRebound) {
            this.ballBRebound = ballBRebound;
        }

        public static class LineBean {
            @SerializedName("x1")
            private float x1;
            @SerializedName("y1")
            private float y1;
            @SerializedName("x2")
            private float x2;
            @SerializedName("y2")
            private float y2;

            public float getX1() {
                return x1;
            }

            public void setX1(float x1) {
                this.x1 = x1;
            }

            public float getY1() {
                return y1;
            }

            public void setY1(float y1) {
                this.y1 = y1;
            }

            public float getX2() {
                return x2;
            }

            public void setX2(float x2) {
                this.x2 = x2;
            }

            public float getY2() {
                return y2;
            }

            public void setY2(float y2) {
                this.y2 = y2;
            }

            public boolean isDot() {
                return x1 == x2 && y1 == y2;
            }

            @Override
            public String toString() {
                return "LineBean{" +
                        "x1=" + x1 +
                        ", y1=" + y1 +
                        ", x2=" + x2 +
                        ", y2=" + y2 +
                        '}';
            }
        }
    }
}
