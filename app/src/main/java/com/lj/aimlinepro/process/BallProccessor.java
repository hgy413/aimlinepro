package com.lj.aimlinepro.process;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;
import android.view.WindowManager;

import com.lj.aimlinepro.MainApp;
import com.lj.aimlinepro.utils.CustomUtils;
import com.lj.aimlinely.alinely.kernel.ALinely;
import com.lj.aimlinely.alinely.kernel.myinfo.ALineBallsInfo;
import com.lj.aimlinely.alinely.kernel.myinfo.ALineBlackFrame;
import com.lj.aimlinely.alinely.kernel.ALineScene;

public class BallProccessor extends IProccessor {

    public ScreenLocationManager screenLocationManager;
    public ALineScene titanScence;
    public BallInterface ballInterface;
    public ALineBlackFrame blackFrameEvent;
    public Rect coordinateRect;
    public long startTime;
    public long timeOut;
    public boolean f;
    public boolean isCheckOk;

    public BallProccessor() {
        screenLocationManager = ScreenLocationManager.getInstance();
        titanScence = new ALineScene();
        Context context = MainApp.getApp();
        screenLocationManager.mContext = context;
        screenLocationManager.mWidPixels = CustomUtils.getWidthPixels(context);
        screenLocationManager.mHeiPixels = CustomUtils.getHeightPixels(context);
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

        StringBuilder ident = CustomUtils.append("scene_");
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

        int enqueueRet = ALinely.enqueueScene(this.titanScence);
        if (enqueueRet < 0) {
            ALinely.freeExpScene(this.titanScence.getIdentity());
            return;
        }

        if (!this.isCheckOk) {
            blackFrameEvent = ALinely.getBlackFrame(this.titanScence.getIdentity());
            if (blackFrameEvent == null) {
                ALinely.freeExpScene(this.titanScence.getIdentity());
                return;
            }
            Rect coordRect = blackFrameEvent.getCoordinate();
            if (coordRect == null) {
                ALinely.freeExpScene(this.titanScence.getIdentity());
                return;
            }
            if (!coordRect.isEmpty() && coordRect.left < 200 && coordRect.top < 10) {
                if (this.coordinateRect == null) {
                    this.coordinateRect = coordRect;
                    this.startTime = System.currentTimeMillis();
                    ALinely.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                if (System.currentTimeMillis() - this.startTime < this.timeOut) {
                    ALinely.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                if (!coordRect.equals(this.coordinateRect)) { // 二次校验
                    Log.e("tag", "------------- black info: double check failed");
                    this.coordinateRect = coordRect;
                    this.startTime = System.currentTimeMillis();
                    ALinely.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                this.isCheckOk = true;
                ((BallGame) this.ballInterface).mBlackFrameEvent = this.blackFrameEvent;
                StringBuilder blackInfo = CustomUtils.append("------------- black info:");
                blackInfo.append(this.blackFrameEvent.toString());
                Log.e("tag", blackInfo.toString());
            }
        }

        if (!this.isCheckOk) {
            ALinely.freeExpScene(this.titanScence.getIdentity());
            return;
        }

        ALinely.removeBlackFrame(this.titanScence.getIdentity());
        ALineBallsInfo bie = ALinely.lengthenLine(this.titanScence.getIdentity());
        if (bie != null && bie.getSceneCategory() >= 0) {
            if (this.f) {
                this.f = false;
                this.isCheckOk = false;
            }
            ((BallGame)this.ballInterface).drawBallsInfoEvent(bie);

        } else {
            BallGame bBallGame = (BallGame) this.ballInterface;
            if (bBallGame.mIsShowAssistLine.compareAndSet(true, false)) {
                bBallGame.mAssistLineView.removeView();
            }
        }

        ALinely.freeExpScene(this.titanScence.getIdentity());
    }

    @Override
    public void setBallInterface(BallInterface ballInterface) {
        if ((ballInterface instanceof BallInterface)) {
            this.ballInterface = ballInterface;
        }
        super.setBallInterface(ballInterface);
    }
}
