// IAdProxyManager.aidl
package com.aimline.pro.client.ad;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.aimline.pro.client.ad.IAdProxyListener;
import com.aimline.pro.client.ad.IFbProxyListener;

interface IAdProxyManager {
    boolean init(IAdProxyListener iAdProxyListener, IFbProxyListener iFbProxyListener);

    boolean isInsertEnable(String str, String str2, String str3);

    boolean preLoad(String str, String str2, String str3);

    boolean show(String str, String str2, String str3, boolean z);
}