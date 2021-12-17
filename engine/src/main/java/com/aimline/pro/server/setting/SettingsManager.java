package com.aimline.pro.server.setting;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.Parcel;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.SparseArray;


import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.providers.SettingsProviderHook;
import com.aimline.pro.os.VEnvironment;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;


public class SettingsManager { // 4.0.2
    private static final String TAG = "SM";
    private static SettingsManager instance = new SettingsManager();

    private SparseArray<HashMap<String, String>> mArrayOne = new SparseArray<>();
    private SparseArray<HashMap<String, String>> mArrayTwo = new SparseArray<>();
    private SparseArray<HashMap<String, String>> mArrayThree = new SparseArray<>();
    private SparseArray<HashMap<String, String>> mArrayFour = new SparseArray<>();
    private SparseArray[] mArray1;
    private Context mContext;
    private ContentResolver mContentResolver;
    private HandlerThread mHandleThread;
    private Handler mHandle;

    public static SettingsManager get() {
        return instance;
    }

    private SettingsManager() {
        mArray1 = new SparseArray[]{mArrayOne, mArrayTwo, mArrayThree, mArrayFour};
        mContext = PCore.get().getContext();
        mContentResolver = mContext.getContentResolver();
    }

    public final String getSettingsString(int userId, int segmentType, String arg6) {
        if (segmentType < mArray1.length && userId >= 0) {
            SparseArray sparseArray = mArray1[segmentType];
            HashMap hashMap = (HashMap) sparseArray.get(userId);
            if (hashMap == null) {
                synchronized (SettingsManager.class) {
                    readSettingsFile(userId);
                }

                hashMap = (HashMap) sparseArray.get(userId);
            }

            String v4_1 = (String) hashMap.get(arg6);
            if (v4_1 == null) {
                if (segmentType != 1) {
                    if (segmentType != 2) {
                        return segmentType != 3 || Build.VERSION.SDK_INT < 29
                                || !SettingsProviderHook.mList.contains(arg6.split("/")[0]) ? v4_1 : ((String) mirror.android.providers.Settings.Config.getString(mContentResolver, arg6));
                    }

                    return Build.VERSION.SDK_INT < 17 ? v4_1 : Settings.Global.getString(mContentResolver, arg6);
                }

                return Settings.Secure.getString(mContentResolver, arg6);
            }

            return v4_1;
        }

        return null;
    }

    public void putSettingsString(int userId, int segmentType, String key, String value) {
        boolean isThreadStart;
        if (segmentType < mArray1.length && userId >= 0) {
            SparseArray sparseArray = mArray1[segmentType];
            synchronized (SettingsManager.class) {
                if (sparseArray.get(userId) == null) {
                    readSettingsFile(userId);
                }
                HashMap hashMap = (HashMap) sparseArray.get(userId);
                if (!TextUtils.equals((CharSequence) hashMap.get(key), value)) {
                    hashMap.put(key, value);
                    isThreadStart = true;
                } else {
                    isThreadStart = false;
                }
                if (isThreadStart) {
                    if (mHandleThread == null) {
                        HandlerThread handlerThread = new HandlerThread("SETTINGS_SYNC");
                        mHandleThread = handlerThread;
                        handlerThread.start();
                        mHandle = new Handler(mHandleThread.getLooper()) {
                            @Override
                            public void handleMessage(Message msg) {
                                if (msg.what == 1) {
                                    writeSettingsFile(msg.arg1);
                                    if (mHandle.hasMessages(1)) {
                                        mHandle.sendEmptyMessageDelayed(2, 6000);
                                    }
                                } else if (msg.what == 2) {
                                    synchronized (SettingsManager.class) {
                                        if (!hasMessages(1)) {
                                            removeMessages(2);
                                            if (mHandleThread != null) {
                                                mHandleThread.quit();
                                            }
                                            mHandleThread = null;
                                            mHandle = null;
                                        }
                                    }
                                }
                            }
                        };
                    }
                    mHandle.removeMessages(1);
                    mHandle.sendMessageDelayed(mHandle.obtainMessage(1, userId, 0), 5000);
                }
            }
        }
    }

    private void readSettingsFile(int userId) {
        HashMap v0 = new HashMap();
        HashMap v1 = new HashMap();
        HashMap v2 = new HashMap();
        HashMap v3 = new HashMap();
        mArrayOne.put(userId, v0);
        mArrayTwo.put(userId, v1);
        mArrayThree.put(userId, v2);
        mArrayFour.put(userId, v3);
        File settingFile = getSettingsFile(userId);
        if (!settingFile.exists()) {
            return;
        }
        int N = (int) settingFile.length();
        byte[] buf = new byte[N];
        FileInputStream input = null;
        int iRead;
        try {
            input = new FileInputStream(settingFile);
            iRead = input.read(buf);

        } catch (Throwable e) {
            e.printStackTrace();
            iRead = 0;
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Throwable e) {
                    //
                }
            }
        }
        if (N != iRead) {
            settingFile.delete();
            return;
        }

        Parcel p = Parcel.obtain();
        p.unmarshall(buf, 0, N);
        p.setDataPosition(0);
        int version = p.readInt();
        int v7 = 0;
        if (version > 0 && version <= 1) {
            int v4_3 = p.readInt();
            int v5_1;
            for (v5_1 = 0; v5_1 < v4_3; ++v5_1) {
                v0.put(p.readString(), p.readString());
            }

            int v0_1 = p.readInt();
            int v4_4;
            for (v4_4 = 0; v4_4 < v0_1; ++v4_4) {
                v1.put(p.readString(), p.readString());
            }

            int v0_2 = p.readInt();
            int v1_1;
            for (v1_1 = 0; v1_1 < v0_2; ++v1_1) {
                v2.put(p.readString(), p.readString());
            }

            int v0_3 = p.readInt();
            while (v7 < v0_3) {
                v3.put(p.readString(), p.readString());
                ++v7;
            }

            p.recycle();
        }
    }

    private void writeSettingsFile(int userId) {
        Parcel p = Parcel.obtain();
        p.writeInt(1);
        writeMap(mArrayOne.get(userId), p);
        writeMap(mArrayTwo.get(userId), p);
        writeMap(mArrayThree.get(userId), p);
        writeMap(mArrayFour.get(userId), p);

        File settingFile = getSettingsFile(userId);

        FileOutputStream output = null;
        try {
            if (!settingFile.exists()) {
                settingFile.createNewFile();
            }

            output = new FileOutputStream(settingFile);
            output.write(p.marshall());
        } catch (Throwable e) {
            e.printStackTrace();
        } finally {
            if (output != null) {
                try {
                    output.close();
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            }
            p.recycle();
        }
    }

    private static void writeMap(HashMap<String, String> map, Parcel p) {
        if (map == null) {
            p.writeInt(0);
        } else {
            p.writeInt(map.size());
            for (Map.Entry<String, String> entry : map.entrySet()) {
                p.writeString(entry.getKey());
                p.writeString(entry.getValue());
            }
        }
    }

    private File getSettingsFile(int userId) {
        return VEnvironment.getSettingsFile(userId);
    }
}
