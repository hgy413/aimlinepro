// IBinderDelegateService.aidl
package com.aimassist.ae.server;

import android.content.ComponentName;

interface IBinderDelegateService {

   ComponentName getComponent();

   IBinder getService();

}
