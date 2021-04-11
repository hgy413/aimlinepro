// IBinderDelegateService.aidl
package com.aimline.pro.server;

import android.content.ComponentName;

interface IBinderDelegateService {

   ComponentName getComponent();

   IBinder getService();

}
