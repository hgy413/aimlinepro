// IBinderDelegateService.aidl
package com.aimexpert.engine.server;

import android.content.ComponentName;

interface IBinderDelegateService {

   ComponentName getComponent();

   IBinder getService();

}
