// IBinderDelegateService.aidl
package com.aimassist.pro.server;

import android.content.ComponentName;

interface IBinderDelegateService {

   ComponentName getComponent();

   IBinder getService();

}
