// IAdProxyManager.aidl
package com.lody.virtual.client.ad;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

interface IAdProxyListener {
    void onAdClicked(String str, String str2);

    void onAdClosed(String str, String str2);

    void onAdFailedToLoad(String str, String str2, int i2);

    void onAdImpression(String str, String str2);

    void onAdLeftApplication(String str, String str2);

    void onAdLoaded(String str, String str2);

    void onAdOpened(String str, String str2);

    void onShowFailed(String str, String str2);

    void onStartLoad(String str, String str2);
}