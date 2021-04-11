// IFbProxyListener.aidl
package com.lody.virtual.client.ad;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

interface IFbProxyListener {
    
    void onAdClicked(String str, String str2);

    void onAdLoaded(String str, String str2);

    void onError(String str, String str2, int i2, String str3);

    void onInterstitialDismissed(String str, String str2);

    void onInterstitialDisplayed(String str, String str2);

    void onLoggingImpression(String str, String str2);

    void onShowFailed(String str, String str2);

    void onStartLoad(String str, String str2);
}