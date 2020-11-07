package com.hj.aimassist.process;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;
import android.view.WindowManager;

import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimsafely.asafely.kernel.ASafely;
import com.hj.aimsafely.asafely.kernel.myinfo.ASafeBallsInfo;
import com.hj.aimsafely.asafely.kernel.myinfo.ASafeBlackFrame;
import com.hj.aimsafely.asafely.kernel.ASafeScene;

public class AABBallProccessor extends AAIProccessor {

    public AAScreenLocationManager screenLocationManager;
    public ASafeScene titanScence;
    public AABBallInterface ballInterface;
    public ASafeBlackFrame blackFrameEvent;
    public Rect coordinateRect;
    public long startTime;
    public long timeOut;
    public boolean f;
    public boolean isCheckOk;

    public AABBallProccessor() {
        screenLocationManager = AAScreenLocationManager.getInstance();
        titanScence = new ASafeScene();
        Context context = AAMainApp.getApp();
        screenLocationManager.mContext = context;
        screenLocationManager.mWidPixels = AACustomUtils.getWidthPixels(context);
        screenLocationManager.mHeiPixels = AACustomUtils.getHeightPixels(context);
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

        StringBuilder ident = AACustomUtils.append("scene_");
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
                ((AABBallGame) this.ballInterface).mBlackFrameEvent = this.blackFrameEvent;
                StringBuilder blackInfo = AACustomUtils.append("------------- black info:");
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
            ((AABBallGame)this.ballInterface).drawBallsInfoEvent(bie);

        } else {
            AABBallGame bBallGame = (AABBallGame) this.ballInterface;
            if (bBallGame.mIsShowAssistLine.compareAndSet(true, false)) {
                bBallGame.mAssistLineView.removeView();
            }
        }

        ASafely.releaseScene(this.titanScence.getIdentity());
    }

    @Override
    public void setBallInterface(AABBallInterface ballInterface) {
        if ((ballInterface instanceof AABBallInterface)) {
            this.ballInterface = ballInterface;
        }
        super.setBallInterface(ballInterface);
    }
}
