package com.lj.aimlinepro.process.service;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.Surface;

import androidx.annotation.NonNull;

import com.lj.aimlinepro.APAppState;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.permission.APCaptureHolder;
import com.lj.aimlinepro.permission.APPermissionRequestInstance;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.utils.APReportUtils;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

// 在Game_Core_Thread线程中运行
public class APGameCaptureHandler extends Handler {
    private static final String TAG = "APGameCaptureHandler";
    public static final int CAPTURE_MSG_START = 101;
    public static final int CAPTURE_MSG_STOP = 102;

    public MediaProjection mMediaProjection;
    public AtomicBoolean mIsRun;
    private CaptureCallback mCallback;
    private int mScreenWidth;
    private int mScreenHeight;
    private int mScreenDensity;
    private long mInitTime;
    private boolean isInitMediaProjection;
    private APAppState mAppState;
    private ImageReader mImgReader;
    private int rotation;
    public Bitmap bitmap;
    public final Object object = new Object();
    private boolean isReportMediaProjectionFailed = false; // 发现7个用户报了3.9万次！

    public interface CaptureCallback {
        void handleBitmap(Bitmap bitmap, int widthGap);
    }

    private MediaProjection.Callback mediaCallBack = new MediaProjection.Callback() {
        @Override
        public void onStop() {
            super.onStop();
            if (mMediaProjection != null) {
                synchronized (object) {
                    if (mMediaProjection != null) {
                        mMediaProjection.unregisterCallback(mediaCallBack);
                        mInitTime = System.currentTimeMillis();
                        if (mAppState.mIsScreenshotState) {
                            mAppState.mIsScreenshotState = false;
                            mAppState.setCanRun();
                            mAppState.runCallback("screenshotState", Boolean.valueOf(false));
                        }
                        Log.e(TAG, "Media Projection is invalid.");
                        isInitMediaProjection = false;
                    }
                }
            }
        }
    };

    public APGameCaptureHandler(Looper looper, CaptureCallback captureCallback) {
        super(looper);
        mCallback = captureCallback;
        isInitMediaProjection = false;
        mInitTime = 0L;
        mIsRun = new AtomicBoolean(false);
        mScreenHeight = APCustomUtils.getHeightPixels(APMainApp.getApp());
        mScreenWidth = APCustomUtils.getWidthPixels(APMainApp.getApp());
        int iTempWidPixels = mScreenWidth;
        int iTempHeiPixels = mScreenHeight;
        if (iTempWidPixels < iTempHeiPixels) {
            mScreenWidth = iTempHeiPixels;
            mScreenHeight = iTempWidPixels;
        }
        // 这里需要观察下，另的都是传的densityDpi
        mScreenDensity = (int) APMainApp.getApp().getResources().getDisplayMetrics().density;
        mAppState = APMainApp.getApp().getAppState();
    }

    public void init() {
        initMediaProjection(false);
        if (mMediaProjection == null) {
            APPermissionRequestInstance.getInstance().requestCapture(new APPermissionRequestInstance.PermissionResultCallBack() {
                @Override
                public void onFailed() {
                    initInner();
                }

                @Override
                public void onOk() {
                    initMediaProjection(true);
                    initInner();
                }
            });
        } else {
            initInner();
        }
    }

    private void initInner() {
        if (mMediaProjection == null) {
            APMLog.e(TAG, "NO MediaProjection");
            APReportUtils.getInstance().report(APContant.permission_no_media_projection, null);
        } else {
            try {
                if (mIsRun.compareAndSet(false, true)) {
                    Message obtainMessage = obtainMessage();
                    obtainMessage.what = APGameCaptureHandler.CAPTURE_MSG_START;
                    sendMessage(obtainMessage);
                }
            } catch (Exception e) {
                APMLog.e(TAG, e.getMessage());
                stop();
            }
        }
    }

    public void destroy() {
        removeCallbacksAndMessages(this);
    }

    public void initMediaProjection(boolean force) {
        synchronized (object) {
            try {
                if (force || !isInitMediaProjection && System.currentTimeMillis() - mInitTime > 30000L) {
                    APMLog.e(TAG, "refresh media projection.");
                    MediaProjectionManager mediaProjectionManager =
                            (MediaProjectionManager) APMainApp.getApp().getSystemService(Context.MEDIA_PROJECTION_SERVICE);
                    mMediaProjection = mediaProjectionManager.getMediaProjection(-1, APCaptureHolder.INSTANCE.captureIntent);
                    if (null != mMediaProjection) {
                        mMediaProjection.registerCallback(mediaCallBack, null);
                        mImgReader = ImageReader.newInstance(mScreenWidth, mScreenHeight, PixelFormat.RGBA_8888, 1);
                        handle(mImgReader.getSurface(), mMediaProjection);
                        if (!mAppState.mIsScreenshotState) {
                            mAppState.setScreenshotState(true);
                        }
                        isInitMediaProjection = true;
                        mInitTime = 0L;
                        APMLog.e(TAG, "Build new media projection");
                    }
                }
            } catch (Exception e) {
                if (!isReportMediaProjectionFailed) {
                    isReportMediaProjectionFailed = true;
                    APMLog.e(TAG, e.getMessage());
                    Bundle bundle = new Bundle();
                    bundle.putString("exception", e.getMessage());
                    APReportUtils.getInstance().report(APContant.permission_screenshot_exception, bundle);
                }
            }
        }
    }

    public void stop() {
        if (mIsRun.compareAndSet(true, false)) {
            Message obtainMessage = obtainMessage();
            obtainMessage.what = CAPTURE_MSG_STOP;
            obtainMessage.sendToTarget();
        }
    }

    private void handle(Surface surface, MediaProjection mediaProjection) {
        mediaProjection.createVirtualDisplay("screen-mirror",
                mScreenWidth, mScreenHeight, mScreenDensity,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, surface, null, null);
    }

    // 转成bitmap并调用callback
    public synchronized void handleCapture(Image image) {
        if (!mAppState.mIsUseAI) {
            return;
        }
        int width = image.getWidth();
        int height = image.getHeight();
        Image.Plane[] planes = image.getPlanes();
        ByteBuffer buffer = planes[0].getBuffer();
        // getPixelStride表示相邻的相同YUV数据间隔的距离
        int pixelStride = planes[0].getPixelStride();
        // getRowStride是每一行数据相隔的间隔
        int rowStride = ((planes[0].getRowStride() - (pixelStride * width)) / pixelStride) + width;
        int widthGap = rowStride - width;
        if (mCallback != null) {
            if (bitmap == null || bitmap.getWidth() != rowStride || height != bitmap.getHeight()) {
                bitmap = Bitmap.createBitmap(rowStride, height, Bitmap.Config.ARGB_8888);
            }
            buffer.rewind();
            bitmap.copyPixelsFromBuffer(buffer);
            buffer.position(0);
            Bitmap bmp = bitmap;
            if (widthGap != 0) {
                bmp = Bitmap.createBitmap(this.bitmap, 0, 0, width, height);
                widthGap = 0;
            }
            mCallback.handleBitmap(bmp, widthGap);
        }
    }

    @Override
    public void handleMessage(@NonNull Message msg) {
        if (msg.what == CAPTURE_MSG_START) {
            try {
                rotation = APCustomUtils.getRotation(APMainApp.getApp());
            } catch (Exception ignored) {
            }
            mAppState.setRotation(rotation);
            Image image = null;
            if (mImgReader != null) {
                try {
                    image = mImgReader.acquireLatestImage();
                } catch (Exception ignored) {
                }
                if (image == null || !isInitMediaProjection) {
                    initMediaProjection(false);
                } else {
                    handleCapture(image);
                    image.close();
                }
            }
            msg.getTarget().sendEmptyMessageDelayed(CAPTURE_MSG_START, 250L);
        } else if (msg.what == CAPTURE_MSG_STOP) {
            removeMessages(CAPTURE_MSG_START);
            if (mMediaProjection != null) {
                try {
                    mMediaProjection.stop();
                    mMediaProjection = null;
                } catch (Exception ignored) {
                }
            }
        }
        super.handleMessage(msg);
    }
}
