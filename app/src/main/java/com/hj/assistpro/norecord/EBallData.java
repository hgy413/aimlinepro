package com.hj.assistpro.norecord;

import com.aimassist.pro.helper.Keep;
import com.alibaba.fastjson.annotation.JSONField;

@Keep
public class EBallData {

    /**
     * {"Ball":{"A":{"x1":%f,"y1":%f,"x2":%f,"y2":%f},"B":{"x1":%f,"y1":%f,"x2":%f,"y2":%f},
     * "Rebound":{"x1":%f,"y1":%f,"x2":%f,"y2":%f}}}
     */

    @JSONField(name = "Ball")
    private BallBean ball;

    public BallBean getBall() {
        return ball;
    }

    public void setBall(BallBean ball) {
        this.ball = ball;
    }

    @Keep
    public static class BallBean {
        @JSONField(name = "A")
        private LineBean a;
        @JSONField(name = "B")
        private LineBean b;
        @JSONField(name = "Rebound")
        private LineBean rebound;
        @JSONField(name = "Frame")
        private LineBean frame; // 左下角，右上角，形成的小矩形向内缩进了球的半径大小
        @JSONField(name = "BallBRebound")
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

        public LineBean getBallBRebound() {
            return ballBRebound;
        }

        public void setBallBRebound(LineBean ballBRebound) {
            this.ballBRebound = ballBRebound;
        }

        @Keep
        public static class LineBean {
            private double x1;
            private double y1;
            private double x2;
            private double y2;

            public double getX1() {
                return x1;
            }

            public void setX1(double x1) {
                this.x1 = x1;
            }

            public double getY1() {
                return y1;
            }

            public void setY1(double y1) {
                this.y1 = y1;
            }

            public double getX2() {
                return x2;
            }

            public void setX2(double x2) {
                this.x2 = x2;
            }

            public double getY2() {
                return y2;
            }

            public void setY2(double y2) {
                this.y2 = y2;
            }

            public boolean isDot() {
                return x1 == x2 && y1 == y2;
            }
        }
    }
}
