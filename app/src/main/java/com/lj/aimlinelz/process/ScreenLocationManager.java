package com.lj.aimlinelz.process;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.aimline.pro.helper.compat.BuildCompat;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;
import com.lj.aimlinelz.utils.ReportUtils;
import com.lj.aimlinelz.utils.WindowManagerUtils;
import com.lj.aimlinelz.newpermission.RomUtils;
import com.lj.aimlinelz.process.surface.InspectionWindow;

public class ScreenLocationManager {

    private static volatile ScreenLocationManager instance;
    public static int sIColor = Color.parseColor("#ffff00ff");
    public Context mContext;
    public WindowManager mWindowMananger;
    public Handler mHandler;
    public int mWidPixels;
    public int mHeiPixels;
    public volatile boolean mIsLocationDetectOk;
    public long mStartTime;
    public boolean mIsNeedRedect;
    public boolean mIsOutOfTime;
    public boolean mIsNotNomal;
    public volatile boolean mIsFirst;

    public boolean mIsNeedSavePix;
    public int miPix;
    public int miNexHeiPix;
    public int miNexWHPix;
    public int miNexWidPix;

    public boolean mIsNeedSaveMidPix;
    public int miMidPix;
    public int miMidNexWidPix;
    public int miMidNexHePix;
    public int miMidNexWHPix;

    public boolean mIsNeedSaveRightPix;
    public int miRightPix;
    public int miRightPreHeiPix;
    public int miRightPreWHPix;
    public int miRightPreWidPix;
    public AnthorResult mAnthorResult;

    public InspectionWindow mInspectionWindow;
    public WindowManager.LayoutParams mLayoutParams;
    public InspectionWindow mInspectWindow1;
    public WindowManager.LayoutParams mLayoutParams1;
    public InspectionWindow mInspectWindow2;
    public WindowManager.LayoutParams mLayoutParam2;
    public volatile boolean mIsInitInspect;

    public static ScreenLocationManager getInstance() {
        if (null == instance) {
            synchronized (ScreenLocationManager.class) {
                if (null == instance) {
                    instance = new ScreenLocationManager();
                }
            }
        }
        return instance;
    }

    public ScreenLocationManager() {
        mIsLocationDetectOk = false;
        mStartTime = -1L;
        mIsNeedRedect = false;
        mIsOutOfTime = false;
        mIsNotNomal = true;
        mIsFirst = true;

        mIsNeedSavePix = true;
        mIsNeedSaveMidPix = true;
        mIsNeedSaveRightPix = true;
        miPix = miNexHeiPix = miNexWHPix = miNexWidPix = -1;
        miMidPix = miMidNexWidPix = miMidNexHePix = miMidNexWHPix = -1;
        miRightPix = miRightPreHeiPix = miRightPreWHPix = miRightPreWidPix = -1;
        mHandler = new MyHandler();
        mIsInitInspect = false;

        mContext = MainApp.getApp();
        mWidPixels = CustomUtils.getWidthPixels(mContext);
        mHeiPixels = CustomUtils.getHeightPixels(mContext);
        mWindowMananger = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
    }

    public AnthorResult localDetect(Bitmap bitmap) {
        AnthorResult anthorRet = null;
        String saveAnchorInfo = MMKVUtils.getString(formatAnchor(mContext), "");
        if (!TextUtils.isEmpty(saveAnchorInfo)) { // mmkv中取得
            anthorRet = new AnthorResult();
            String[] splitList = saveAnchorInfo.split("_");
            anthorRet.mLeftOffset = Integer.parseInt(splitList[0]);
            anthorRet.mScale = Float.parseFloat(splitList[1]);

            mIsNotNomal = anthorRet.mScale != 1f || anthorRet.mLeftOffset != 0 || anthorRet.mTopOffset != 0;
            mIsLocationDetectOk = true;
            mIsNeedRedect = true;
            mAnthorResult = anthorRet;
            mHandler.sendEmptyMessage(100110);
        } else {
            anthorRet = parseAnthor(bitmap);
            if (anthorRet != null) {
                mIsNotNomal = anthorRet.mScale != 1f || anthorRet.mLeftOffset != 0 || anthorRet.mTopOffset != 0;
                mIsLocationDetectOk = true;
                MMKVUtils.putString(formatAnchor(mContext), formatAnchorLeftScale(anthorRet));
            }
        }
        return anthorRet;
    }

    public AnthorResult parseAnthor(Bitmap bmp) {
        int iRet = 0;
        AnthorResult ret = null;
        if (bmp != null && !bmp.isRecycled()) {
            if (mStartTime == -1L) {
                mStartTime = System.currentTimeMillis();
                //  goto label_111;
            } else {
                if (InspectionWindowRender.size >= 6) { // label_34
                    InspectionWindowRender.size = 2;
                    mHandler.sendEmptyMessage(100120);
                    mIsNeedRedect = false;
                    mIsOutOfTime = true;
                    ReportUtils.getInstance().report(Contants.location_out_of_time, null);
                    return null; // 返回
                }

                if ((System.currentTimeMillis() - mStartTime) / 1000L > 3L) {
                    if (InspectionWindowRender.size < 6) {
                        InspectionWindowRender.size += 1;
                        mStartTime = System.currentTimeMillis();
                        //  goto label_111;
                    }
                }
            }

            //  label_111:
            mHandler.sendEmptyMessage(100110);
            if (mIsFirst) {
                mIsFirst = false;
                iRet = 1;
                ret = null; // 其实就是直接返回了
            } else {
                if (System.currentTimeMillis() - mStartTime <= 2000L) {
                    iRet = 1;
                    ret = null; // 其实就是直接返回了
                } else {
                    if (bmp.isRecycled()) {
                        iRet = 1;
                    } else {
                        int width = bmp.getWidth();
                        int height = bmp.getHeight();
                        int scaleWidth = width / 10;
                        int scaleHeight = height / 10;
                        Point leftPoint = null;
                        int iWidIndex = 0;
                        while (iWidIndex < scaleWidth && leftPoint == null) { // 定位leftPoint的代码
                            Point leftPointTemp = leftPoint;
                            for (int iHeiIndex = 0; iHeiIndex < scaleHeight && leftPointTemp == null; ++iHeiIndex) {
                                int iPix = bmp.getPixel(iWidIndex, iHeiIndex);
                                if (iPix == InspectionWindowRender.iColor) {
                                    int iNexHei_L = iHeiIndex + 1;
                                    int iNexHeiPix_L = bmp.getPixel(iWidIndex, iNexHei_L);
                                    int iNexWid_L = iWidIndex + 1;
                                    int iNexWHPix_L = bmp.getPixel(iNexWid_L, iNexHei_L);
                                    int iNexWidPix_L = bmp.getPixel(iNexWid_L, iHeiIndex);
                                    if ((mIsOutOfTime) && (mIsNeedSavePix)) {
                                        mIsNeedSavePix = false;
                                        miPix = iPix;
                                        miNexHeiPix = iNexHeiPix_L;
                                        miNexWHPix = iNexWHPix_L;
                                        miNexWidPix = iNexWidPix_L;
                                    }
                                    if (iNexHeiPix_L == iNexWHPix_L && iNexWHPix_L == iNexWidPix_L && iNexWidPix_L == InspectionWindowRender.iColor) {
                                        leftPointTemp = new Point(iWidIndex, iHeiIndex);
                                    }
                                } else if (RomUtils.checkIsVivoRom() && Math.abs(iPix - ScreenLocationManager.sIColor) == 1) {
                                    int iNexHei_L = iHeiIndex + 1;
                                    int iNextHeiPix_L = bmp.getPixel(iWidIndex, iNexHei_L);
                                    int iNexWid_L = iWidIndex + 1;
                                    int iNexWHPix_L = bmp.getPixel(iNexWid_L, iNexHei_L);
                                    int iNexHeiPix_L = bmp.getPixel(iNexWid_L, iHeiIndex);
                                    if (iNextHeiPix_L == iNexWHPix_L && iNexWHPix_L == iNexHeiPix_L && iNexHeiPix_L == iPix) {
                                        leftPointTemp = new Point(iWidIndex, iHeiIndex);
                                    }
                                }
                            }
                            ++iWidIndex;
                            leftPoint = leftPointTemp;
                        }

                        if (leftPoint == null) {// jeb红米5A手机值为手机值为（0，0）
                            iRet = 1;
                            ret = null; // 其实就是直接返回了
                        } else { // left不为0，继续找center
                            int midWidth = width / 2;
                            int midHeight = height / 2;
                            int iMidPix = bmp.getPixel(midWidth, midHeight);
                            int iMidNexWid_L = midWidth + 1;
                            int iMidNexWidPix_L = bmp.getPixel(iMidNexWid_L, midHeight);
                            int iMidNexHei_L = midHeight + 1;
                            int iMidNexHePix_L = bmp.getPixel(midWidth, iMidNexHei_L);
                            int iMidNexWHPix_L = bmp.getPixel(iMidNexWid_L, iMidNexHei_L);
                            Point centerPoint = iMidPix != InspectionWindowRender.iColor || iMidNexWidPix_L != InspectionWindowRender.iColor || iMidNexHePix_L != InspectionWindowRender.iColor || iMidNexWHPix_L != InspectionWindowRender.iColor ? null : new Point(midWidth, midHeight);
                            if ((mIsOutOfTime) && (mIsNeedSaveMidPix)) {
                                mIsNeedSaveMidPix = false;
                                miMidPix = iMidPix;
                                miMidNexWidPix = iMidNexWidPix_L;
                                miMidNexHePix = iMidNexHePix_L;
                                miMidNexWHPix = iMidNexWHPix_L;
                            }

                            int delta = 10;
                            int scaleCenWidth = width * 6 / 10;
                            int scaleCenHeight = height * 6 / 10;
                            int inlineScaleCenWidth = width * 4 / 10;
                            while (inlineScaleCenWidth < scaleCenWidth && centerPoint == null) {
                                int iHeiIndex;
                                for (iHeiIndex = height * 4 / delta; iHeiIndex < scaleCenHeight && centerPoint == null; ++iHeiIndex) {
                                    int iPix = bmp.getPixel(inlineScaleCenWidth, iHeiIndex);
                                    if (iPix == InspectionWindowRender.iColor) {
                                        int iCenNexHei_L = iHeiIndex + 1;
                                        int iCenHeiPix_L = bmp.getPixel(inlineScaleCenWidth, iCenNexHei_L);
                                        int iCenNexWid_L = inlineScaleCenWidth + 1;
                                        int iCenNexWHPix_L = bmp.getPixel(iCenNexWid_L, iCenNexHei_L);
                                        int iCenNexWidPix_L = bmp.getPixel(iCenNexWid_L, iHeiIndex);
                                        if (iCenHeiPix_L == iCenNexWHPix_L && iCenNexWHPix_L == iCenNexWidPix_L && iCenNexWidPix_L == InspectionWindowRender.iColor) {
                                            centerPoint = new Point(inlineScaleCenWidth, iHeiIndex);
                                        }
                                    } else if ((RomUtils.checkIsVivoRom()) && Math.abs(iPix - ScreenLocationManager.sIColor) == 1) {
                                        int iCenNexHei_L = iHeiIndex + 1;
                                        int iCenHeiPix_L = bmp.getPixel(inlineScaleCenWidth, iCenNexHei_L);
                                        int iCenNexWid_L = inlineScaleCenWidth + 1;
                                        int iCenNexWHPix_L = bmp.getPixel(iCenNexWid_L, iCenNexHei_L);
                                        int iCenNexWidPix_L = bmp.getPixel(iCenNexWid_L, iHeiIndex);
                                        if (iCenHeiPix_L == iCenNexWHPix_L && iCenNexWHPix_L == iCenNexWidPix_L && iCenNexWidPix_L == iPix) {
                                            centerPoint = new Point(inlineScaleCenWidth, iHeiIndex);
                                        }
                                    }
                                }

                                ++inlineScaleCenWidth;
                                delta = 10;
                            }

                            if (centerPoint == null) { // jeb红米5A手机值为手机值为（640，360）
                                iRet = 1;
                                ret = null; // 其实就是直接返回了
                            } else { //center不为null 继续找right
                                int scaleRightWidth = width * 7 / 10;
                                int scaleRightHeight = height * 7 / 10;
                                int inlineScaleRightWidth = width - 1;
                                Point rightPoint = null;
                                while (inlineScaleRightWidth > scaleRightWidth && rightPoint == null) {
                                    int iHeiIndex;
                                    for (iHeiIndex = height - 1; iHeiIndex > scaleRightHeight && rightPoint == null; --iHeiIndex) {
                                        int iPix = bmp.getPixel(inlineScaleRightWidth, iHeiIndex);
                                        if (iPix == InspectionWindowRender.iColor) {
                                            int iPreHei_L = iHeiIndex - 1;
                                            int iPreHeiPix_L = bmp.getPixel(inlineScaleRightWidth, iPreHei_L);
                                            int iPreWid_L = inlineScaleRightWidth - 1;
                                            int iPreWHPix_L = bmp.getPixel(iPreWid_L, iPreHei_L);
                                            int iPreWidPix_L = bmp.getPixel(iPreWid_L, iHeiIndex);
                                            if ((mIsOutOfTime) && (mIsNeedSaveRightPix)) {
                                                mIsNeedSaveRightPix = false;
                                                miRightPix = iPix;
                                                miRightPreHeiPix = iPreHeiPix_L;
                                                miRightPreWHPix = iPreWHPix_L;
                                                miRightPreWidPix = iPreWidPix_L;
                                            }

                                            if (iPreHeiPix_L == iPreWHPix_L && iPreWHPix_L == iPreWidPix_L && iPreWidPix_L == InspectionWindowRender.iColor) {
                                                rightPoint = new Point(inlineScaleRightWidth, iHeiIndex);
                                            }
                                        } else if ((RomUtils.checkIsVivoRom()) && Math.abs(iPix - ScreenLocationManager.sIColor) == 1) {
                                            int iPreHei_L = iHeiIndex - 1;
                                            int iPreHeiPix_L = bmp.getPixel(inlineScaleRightWidth, iPreHei_L);
                                            int iPreWid_L = inlineScaleRightWidth - 1;
                                            int iPreWHPix_L = bmp.getPixel(iPreWid_L, iPreHei_L);
                                            int iPreWidPix_L = bmp.getPixel(iPreWid_L, iHeiIndex);
                                            if (iPreHeiPix_L == iPreWHPix_L && iPreWHPix_L == iPreWidPix_L && iPreWidPix_L == iPix) {
                                                rightPoint = new Point(inlineScaleRightWidth, iHeiIndex);
                                            }
                                        }
                                    }

                                    --inlineScaleRightWidth;
                                }
                                iRet = 1;
                                //  rightPoint jeb红米5A手机值为（1158, 718) 或 （1159, 719)
                                ret = rightPoint == null ? null : new AnthorResult(leftPoint, centerPoint, rightPoint);
                            }
                        }
                    }
                }
            }

            if (null != ret) {
                int widPixels = mWidPixels; // 小米手机值1280
                Point leftPoint = ret.mLeftPoint; // 小米手机值（0，0）
                if (leftPoint != null && ret.mCenterPoint != null && ret.mRightPoint != null) {
                    int iLeft = leftPoint.x == 0 ? 1 : 0;
                    int midWid = widPixels / 2;
                    int v4_8 = Math.abs(ret.mCenterPoint.x - midWid) >= 10 ? 0 : 1;
                    int v6_7 = Math.abs(widPixels - 120 - ret.mRightPoint.x) >= 10 ? 0 : 1;
                    if (iLeft == 0) {
                        if (v4_8 != 0 && v6_7 != 0) {
                            ret.mLeftOffset = 0;
                            ret.mScale = 1f;
                        } else {
                            iLeft = Math.abs(ret.mCenterPoint.x - midWid - ret.mLeftPoint.x) >= 10 ? 0 : 1;
                            if (Math.abs(ret.mRightPoint.x + 120 - widPixels - ret.mLeftPoint.x) >= 10) {
                                iRet = 0;
                            }

                            ret.mLeftOffset = ret.mLeftPoint.x;
                            ret.mScale = iLeft != 0 && iRet != 0 ? 1f : ((float) widPixels) / ((float) (ret.mRightPoint.x + 120 - ret.mLeftPoint.x));
                        }
                    } else if (Math.abs(widPixels - ret.mRightPoint.x - 120) < 10) {
                        ret.mLeftOffset = 0;
                        ret.mScale = 1f;
                    } else if (Math.abs(ret.mCenterPoint.x - midWid) < 10) {
                        ret.mLeftOffset = 0;
                        ret.mScale = 1f;
                    } else {
                        ret.mLeftOffset = 0;
                        ret.mScale = ((float) widPixels) / ((float) (ret.mRightPoint.x + 120 - ret.mLeftPoint.x));
                    }

                    ret.mTopOffset = ret.mLeftPoint.y;
                    if (((double) Math.abs(ret.mScale - 1f)) < 0.001) {
                        ret.mScale = 1f;
                    }
                }
                mAnthorResult = ret;
                mStartTime = -1L;
                mHandler.sendEmptyMessage(100120);
                mIsNeedRedect = false;
            }
        }

        return ret;
    }

    public AnthorResult location_redetect(Bitmap bmp) {
        ReportUtils.getInstance().report(Contants.location_redetect, null);
        AnthorResult anthorResult = parseAnthor(bmp);
        if (anthorResult != null) {
            String anchorInfo = MMKVUtils.getString(formatAnchor(mContext), "");
            if (!TextUtils.isEmpty(anchorInfo) && !anchorInfo.equalsIgnoreCase(formatAnchorLeftScale(anthorResult))) {
                String secondaryAnchorInfo = MMKVUtils.getString(formatSecondaryAnchor(mContext), "");
                if (TextUtils.isEmpty(secondaryAnchorInfo)) {
                    MMKVUtils.putString(formatSecondaryAnchor(mContext), formatAnchorLeftScale(anthorResult));
                    return anthorResult;
                }

                if (secondaryAnchorInfo.equalsIgnoreCase(formatAnchorLeftScale(anthorResult))) {
                    MMKVUtils.putString(formatAnchor(mContext), formatAnchorLeftScale(anthorResult));
                    MMKVUtils.putString(formatSecondaryAnchor(mContext), anchorInfo);
                    return anthorResult;
                }

                MMKVUtils.putString(formatSecondaryAnchor(mContext), formatAnchorLeftScale(anthorResult));
                return anthorResult;
            }

            MMKVUtils.putString(formatAnchor(mContext), formatAnchorLeftScale(anthorResult));
        }

        return anthorResult;
    }

    public String formatAnchor(Context context) {
        int rotation = getRotation(context);
        return String.format("anchor_%s", rotation + "_" + mWidPixels + "_" + mHeiPixels);
    }

    public final String formatSecondaryAnchor(Context context) {
        int rotation = getRotation(context);
        return String.format("secondary_anchor_%s", rotation + "_" + mWidPixels + "_" + mHeiPixels);
    }

    public String formatAnchorLeftScale(AnthorResult anthorResult) {
        return anthorResult.mLeftOffset + "_" + anthorResult.mScale;
    }

    public int getRotation(Context context) {
        return ((WindowManager) context.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRotation();
    }

    public class MyHandler extends Handler {

        @Override
        public void handleMessage(@NonNull Message msg) {
            switch (msg.what) {
                case 100110: {
                    ScreenLocationManager slm = ScreenLocationManager.this;
                    int widPixels = slm.mWidPixels;
                    int heiPixels = slm.mHeiPixels;
                    if (widPixels < heiPixels) {
                        slm.mHeiPixels = widPixels;
                        slm.mWidPixels = heiPixels;
                    }

                    if (slm.mInspectionWindow == null) {
                        try {
                            slm.initInspect();
                        } catch (Exception e) {
                            //
                        }
                    } else {
                        int rotation = slm.getRotation(slm.mContext);
                        try {
                            if (slm.mInspectionWindow.drawRect(rotation)) {
                                WindowManager.LayoutParams layoutParams = slm.mLayoutParams;
                                layoutParams.x = 0;
                                layoutParams.y = 0;
                                layoutParams.width = InspectionWindowRender.size;
                                layoutParams.height = InspectionWindowRender.size;
                                slm.mWindowMananger.updateViewLayout(slm.mInspectionWindow, layoutParams);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        try {
                            if (slm.mInspectWindow1.drawRect(rotation)) {
                                WindowManager.LayoutParams layoutParams1 = slm.mLayoutParams1;
                                layoutParams1.x = slm.mWidPixels / 2;
                                layoutParams1.y = slm.mHeiPixels / 2;
                                layoutParams1.width = InspectionWindowRender.size;
                                layoutParams1.height = InspectionWindowRender.size;
                                slm.mWindowMananger.updateViewLayout(slm.mInspectWindow1, layoutParams1);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        try {
                            if (slm.mInspectWindow2.drawRect(rotation)) {
                                WindowManager.LayoutParams layoutParam2 = slm.mLayoutParam2;
                                layoutParam2.x = slm.mWidPixels - InspectionWindowRender.size - 120;
                                layoutParam2.y = slm.mHeiPixels - InspectionWindowRender.size;
                                layoutParam2.width = InspectionWindowRender.size;
                                layoutParam2.height = InspectionWindowRender.size;
                                slm.mWindowMananger.updateViewLayout(slm.mInspectWindow2, layoutParam2);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                break;
                case 100120: {
                    removeView();
                }
                break;
                default:
                    break;
            }
        }

    }

    public void removeView() {
        try {
            if (mInspectionWindow != null) {
                mWindowMananger.removeView(mInspectionWindow);
                mInspectionWindow = null;
            }
        } catch (Exception e) {
            MLog.e("", e.getMessage());
        }

        try {
            if (mInspectWindow1 != null) {
                mWindowMananger.removeView(mInspectWindow1);
                mInspectWindow1 = null;
            }
        } catch (Exception e) {
            MLog.e("", e.getMessage());
        }

        try {
            if (mInspectWindow2 != null) {
                mWindowMananger.removeView(mInspectWindow2);
                mInspectWindow2 = null;
            }
        } catch (Exception e) {
            MLog.e("", e.getMessage());
        }

        mIsInitInspect = false;
    }

    public void initInspect() {
        int successCount;
        if (mIsInitInspect) {
            return;
        }
        mInspectionWindow = new InspectionWindow(mContext);
        mLayoutParams = new WindowManager.LayoutParams();
        mLayoutParams.packageName = mContext.getPackageName();
        mLayoutParams.flags = 312;
        mLayoutParams.type = WindowManagerUtils.getType();
        mLayoutParams.gravity = 0x800033;
        if (BuildCompat.isS()) {
            mLayoutParams.alpha = 0.55f;
        }
        mLayoutParams.x = 0;
        mLayoutParams.y = 0;
        mLayoutParams.width = InspectionWindowRender.size;
        mLayoutParams.height = InspectionWindowRender.size;
        mLayoutParams.format = PixelFormat.RGBA_8888;
        try {
            mWindowMananger.addView(mInspectionWindow, mLayoutParams);
            successCount = 1;
        } catch (Exception e) {
            e.printStackTrace();
            mInspectionWindow = null;
            mLayoutParams = null;
            mIsInitInspect = false;
            successCount = 0;
        }

        mInspectWindow1 = new InspectionWindow(mContext);
        mLayoutParams1 = new WindowManager.LayoutParams();
        mLayoutParams1.packageName = mContext.getPackageName();
        mLayoutParams1.flags = 312;
        mLayoutParams1.type = WindowManagerUtils.getType();
        mLayoutParams1.gravity = 0x800033;
        mLayoutParams1.x = mWidPixels / 2;
        mLayoutParams1.y = mHeiPixels / 2;
        mLayoutParams1.width = InspectionWindowRender.size;
        mLayoutParams1.height = InspectionWindowRender.size;
        mLayoutParams1.format = PixelFormat.RGBA_8888;

        try {
            mWindowMananger.addView(mInspectWindow1, mLayoutParams1);
            ++successCount;
        } catch (Exception e) {
            e.printStackTrace();
            mInspectWindow1 = null;
            mLayoutParams1 = null;
            mIsInitInspect = false;
        }

        mInspectWindow2 = new InspectionWindow(mContext);
        mLayoutParam2 = new WindowManager.LayoutParams();
        mLayoutParam2.packageName = mContext.getPackageName();
        mLayoutParam2.flags = 312;
        mLayoutParam2.type = WindowManagerUtils.getType();
        mLayoutParam2.gravity = 0x800033;
        mLayoutParam2.x = mWidPixels - InspectionWindowRender.size - 120;
        mLayoutParam2.y = mHeiPixels - InspectionWindowRender.size;
        mLayoutParam2.width = InspectionWindowRender.size;
        mLayoutParam2.height = InspectionWindowRender.size;
        mLayoutParam2.format = PixelFormat.RGBA_8888;

        try {
            mWindowMananger.addView(mInspectWindow2, mLayoutParam2);
            ++successCount;
        } catch (Exception e) {
            e.printStackTrace();
            mInspectWindow2 = null;
            mLayoutParam2 = null;
            mIsInitInspect = false;
        }

        if (successCount == 3) {
            mIsInitInspect = true;
        }
    }
}

