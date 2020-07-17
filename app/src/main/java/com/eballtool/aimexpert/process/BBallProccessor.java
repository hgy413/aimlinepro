package com.eballtool.aimexpert.process;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;
import android.view.WindowManager;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.aexpert.AExpert;
import com.eballtool.aimexpert.aexpert.mycore.ACoreBallsInfo;
import com.eballtool.aimexpert.aexpert.mycore.ACoreBlackFrame;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.eballtool.aimexpert.aexpert.ACoreScene;

public class BBallProccessor extends IProccessor {

    public ScreenLocationManager screenLocationManager;
    public ACoreScene titanScence;
    public BBallInterface ballInterface;
    public ACoreBlackFrame blackFrameEvent;
    public Rect coordinateRect;
    public long startTime;
    public long timeOut;
    public boolean f;
    public boolean isCheckOk;

    public BBallProccessor() {
        screenLocationManager = ScreenLocationManager.getInstance();
        titanScence = new ACoreScene();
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

        int enqueueRet = AExpert.enqueueScene(this.titanScence);
        if (enqueueRet < 0) {
            AExpert.freeExpScene(this.titanScence.getIdentity());
            return;
        }

        if (!this.isCheckOk) {
            blackFrameEvent = AExpert.getBlackFrame(this.titanScence.getIdentity());
            if (blackFrameEvent == null) {
                AExpert.freeExpScene(this.titanScence.getIdentity());
                return;
            }
            Rect coordRect = blackFrameEvent.getCoordinate();
            if (coordRect == null) {
                AExpert.freeExpScene(this.titanScence.getIdentity());
                return;
            }
            if (!coordRect.isEmpty() && coordRect.left < 200 && coordRect.top < 10) {
                if (this.coordinateRect == null) {
                    this.coordinateRect = coordRect;
                    this.startTime = System.currentTimeMillis();
                    AExpert.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                if (System.currentTimeMillis() - this.startTime < this.timeOut) {
                    AExpert.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                if (!coordRect.equals(this.coordinateRect)) { // 二次校验
                    Log.e("tag", "------------- black info: double check failed");
                    this.coordinateRect = coordRect;
                    this.startTime = System.currentTimeMillis();
                    AExpert.freeExpScene(this.titanScence.getIdentity());
                    return;
                }

                this.isCheckOk = true;
                ((BBallGame) this.ballInterface).mBlackFrameEvent = this.blackFrameEvent;
                StringBuilder blackInfo = CustomUtils.append("------------- black info:");
                blackInfo.append(this.blackFrameEvent.toString());
                Log.e("tag", blackInfo.toString());
            }
        }

        if (!this.isCheckOk) {
            AExpert.freeExpScene(this.titanScence.getIdentity());
            return;
        }

        AExpert.removeBlackFrame(this.titanScence.getIdentity());
        ACoreBallsInfo bie = AExpert.lengthenLine(this.titanScence.getIdentity());
        if (bie != null && bie.getSceneCategory() >= 0) {
            if (this.f) {
                this.f = false;
                this.isCheckOk = false;
            }
            ((BBallGame)this.ballInterface).drawBallsInfoEvent(bie);

        } else {
            BBallGame bBallGame = (BBallGame) this.ballInterface;
            if (bBallGame.mIsShowAssistLine.compareAndSet(true, false)) {
                bBallGame.mAssistLineView.removeView();
            }
        }

        AExpert.freeExpScene(this.titanScence.getIdentity());
    }

    @Override
    public void setBallInterface(BBallInterface ballInterface) {
        if ((ballInterface instanceof BBallInterface)) {
            this.ballInterface = ballInterface;
        }
        super.setBallInterface(ballInterface);
    }
}
