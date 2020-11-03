package com.gy.aimassist.process;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;
import android.view.WindowManager;

import com.gy.aimassist.MainApp;
import com.hj.aimsafely.asafely.kernel.ASafely;
import com.hj.aimsafely.asafely.kernel.myinfo.ASafeBallsInfo;
import com.hj.aimsafely.asafely.kernel.myinfo.ASafeBlackFrame;
import com.gy.aimassist.utils.CustomUtils;
import com.hj.aimsafely.asafely.kernel.ASafeScene;

public class BBallProccessor extends IProccessor {

    public ScreenLocationManager screenLocationManager;
    public ASafeScene titanScence;
    public BBallInterface ballInterface;
    public ASafeBlackFrame blackFrameEvent;
    public Rect coordinateRect;
    public long startTime;
    public long timeOut;
    public boolean f;
    public boolean isCheckOk;

    public BBallProccessor() {
        screenLocationManager = ScreenLocationManager.getInstance();
        titanScence = new ASafeScene();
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

        int enqueueRet = ASafely.enqueueScene(this.titanScence);
        if (enqueueRet < 0) {
            ASafely.releaseScene(this.titanScence.getIdentity());
            return;
        }

        if (!this.isCheckOk) {
            blackFrameEvent = ASafely.getBlackFrame(this.titanScence.getIdentity());
            if (blackFrameEvent == null) {
                ASafely.releaseScene(this.titanScence.getIdentity());
                return;
            }
            Rect coordRect = blackFrameEvent.getCoordinate();
            if (coordRect == null) {
                ASafely.releaseScene(this.titanScence.getIdentity());
                return;
            }
            if (!coordRect.isEmpty() && coordRect.left < 200 && coordRect.top < 10) {
                if (this.coordinateRect == null) {
                    this.coordinateRect = coordRect;
                    this.startTime = System.currentTimeMillis();
                    ASafely.releaseScene(this.titanScence.getIdentity());
                    return;
                }

                if (System.currentTimeMillis() - this.startTime < this.timeOut) {
                    ASafely.releaseScene(this.titanScence.getIdentity());
                    return;
                }

                if (!coordRect.equals(this.coordinateRect)) { // 二次校验
                    Log.e("tag", "------------- black info: double check failed");
                    this.coordinateRect = coordRect;
                    this.startTime = System.currentTimeMillis();
                    ASafely.releaseScene(this.titanScence.getIdentity());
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
            ASafely.releaseScene(this.titanScence.getIdentity());
            return;
        }

        ASafely.removeBlackFrame(this.titanScence.getIdentity());
        ASafeBallsInfo bie = ASafely.lengthenLine(this.titanScence.getIdentity());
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

        ASafely.releaseScene(this.titanScence.getIdentity());
    }

    @Override
    public void setBallInterface(BBallInterface ballInterface) {
        if ((ballInterface instanceof BBallInterface)) {
            this.ballInterface = ballInterface;
        }
        super.setBallInterface(ballInterface);
    }
}
