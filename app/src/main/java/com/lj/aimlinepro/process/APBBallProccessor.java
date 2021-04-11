package com.lj.aimlinepro.process;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;
import android.view.WindowManager;

import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.asafely.kernel.ASafely;
import com.lj.aimlinepro.asafely.kernel.myinfo.ASafeBallsInfo;
import com.lj.aimlinepro.asafely.kernel.myinfo.ASafeBlackFrame;
import com.lj.aimlinepro.asafely.kernel.ASafeScene;

public class APBBallProccessor extends APIProccessor {

    public APScreenLocationManager screenLocationManager;
    public ASafeScene titanScence;
    public APBBallInterface ballInterface;
    public ASafeBlackFrame blackFrameEvent;
    public Rect coordinateRect;
    public long startTime;
    public long timeOut;
    public boolean f;
    public boolean isCheckOk;

    public APBBallProccessor() {
        screenLocationManager = APScreenLocationManager.getInstance();
        titanScence = new ASafeScene();
        Context context = APMainApp.getApp();
        screenLocationManager.mContext = context;
        screenLocationManager.mWidPixels = APCustomUtils.getWidthPixels(context);
        screenLocationManager.mHeiPixels = APCustomUtils.getHeightPixels(context);
        screenLocationManager.mWindowMananger = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        this.startTime = 0L;
        this.timeOut = 5000L;
        this.f = true;
        this.isCheckOk = false;
    }

    @Override
    public void handleBitmap(Bitmap bitmap, int widthGap) {
        if (screenLocationManager.mIsLocationDetectOk) {
            if (screenLocationManager.mIsNeedRedect) {
                screenLocationManager.location_redetect(bitmap);
            }
        } else {
            screenLocationManager.localDetect(bitmap);
        }

        StringBuilder ident = APCustomUtils.append("scene_");
        ident.append(System.currentTimeMillis());
        String v0_2 = ident.toString();
        titanScence.setIdentity(ident.toString());
        titanScence.setName(v0_2);
        titanScence.setWidth(bitmap.getWidth());
        titanScence.setHeight(bitmap.getHeight());
        titanScence.setFormat(1);
        titanScence.setImageMode(0);
        titanScence.setBitmap(bitmap);
        titanScence.setWidthGap(widthGap);

        int enqueueRet = ASafely.enqueueScene(this.titanScence);
        if (enqueueRet < 0) {
            ASafely.freeExpScene(this.titanScence.getIdentity());
            return;
        }

        if (!this.isCheckOk) {
            blackFrameEvent = ASafely.getBlackFrame(this.titanScence.getIdentity());
            if (blackFrameEvent == null) {
                ASafely.freeExpScene(this.titanScence.getIdentity());
                return;
            }
            Rect coordRect = blackFrameEvent.getCoordinate();
            if (coordRect == null) {
                ASafely.freeExpScene(this.titanScence.getIdentity());
                return;
            }
            if (!coordRect.isEmpty() && coordRect.left < 200 && coordRect.top < 10) {
                if (this.coordinateRect == null) {
                    this.coordinateRect = coordRect;
                    this.startTime = System.currentTimeMillis();
                    ASafely.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                if (System.currentTimeMillis() - this.startTime < this.timeOut) {
                    ASafely.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                if (!coordRect.equals(this.coordinateRect)) { // 二次校验
                    Log.e("tag", "------------- black info: double check failed");
                    this.coordinateRect = coordRect;
                    this.startTime = System.currentTimeMillis();
                    ASafely.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                this.isCheckOk = true;
                ((APBBallGame) this.ballInterface).mBlackFrameEvent = this.blackFrameEvent;
                StringBuilder blackInfo = APCustomUtils.append("------------- black info:");
                blackInfo.append(this.blackFrameEvent.toString());
                Log.e("tag", blackInfo.toString());
            }
        }

        if (!this.isCheckOk) {
            ASafely.freeExpScene(this.titanScence.getIdentity());
            return;
        }

        ASafely.removeBlackFrame(this.titanScence.getIdentity());
        ASafeBallsInfo bie = ASafely.lengthenLine(this.titanScence.getIdentity());
        if (bie != null && bie.getSceneCategory() >= 0) {
            if (this.f) {
                this.f = false;
                this.isCheckOk = false;
            }
            ((APBBallGame)this.ballInterface).drawBallsInfoEvent(bie);

        } else {
            APBBallGame bBallGame = (APBBallGame) this.ballInterface;
            if (bBallGame.mIsShowAssistLine.compareAndSet(true, false)) {
                bBallGame.mAssistLineView.removeView();
            }
        }

        ASafely.freeExpScene(this.titanScence.getIdentity());
    }

    @Override
    public void setBallInterface(APBBallInterface ballInterface) {
        if ((ballInterface instanceof APBBallInterface)) {
            this.ballInterface = ballInterface;
        }
        super.setBallInterface(ballInterface);
    }
}
