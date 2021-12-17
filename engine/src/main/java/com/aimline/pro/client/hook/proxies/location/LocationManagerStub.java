package com.aimline.pro.client.hook.proxies.location;

import android.content.Context;
import android.location.LocationManager;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.base.BinderInvocationStub;
import com.aimline.pro.client.hook.base.EmptyStaticMethodProxy;
import com.aimline.pro.client.hook.base.MethodInvocationProxy;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.Reflect;
import com.aimline.pro.helper.utils.ReflectException;

import java.lang.reflect.Method;

import mirror.android.location.ILocationManager;
import mirror.android.os.ServiceManager;

/**
 *
 * @see android.location.LocationManager
 */
@Inject(MethodProxies.class)
public class LocationManagerStub extends MethodInvocationProxy<BinderInvocationStub> {
    public LocationManagerStub() {
        super(new BinderInvocationStub(getInterface()));
    }

    private static IInterface getInterface() {
        IBinder base = ServiceManager.getService.call(Context.LOCATION_SERVICE);
        if (base instanceof Binder) {
            try {
                return Reflect.on(base).get("mILocationManager");
            } catch (ReflectException e) {
                e.printStackTrace();
            }
        }
        return ILocationManager.Stub.asInterface.call(base);
    }

    @Override
    public void inject() {
        LocationManager locationManager = (LocationManager) getContext().getSystemService(Context.LOCATION_SERVICE);
        Object base = mirror.android.location.LocationManager.mService.get(locationManager);
        if (base instanceof Binder) {
            Reflect.on(base).set("mILocationManager", getInvocationStub().getProxyInterface());
        }
        mirror.android.location.LocationManager.mService.set(locationManager, getInvocationStub().getProxyInterface());
        getInvocationStub().replaceService(Context.LOCATION_SERVICE);
    }

    @Override
    public boolean isEnvBad() {
        return false;
    }


    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // lds
            addMethodProxy(new FakeReplacePkgAfterRMethodProxy("addTestProvider"));
            addMethodProxy(new FakeReplacePkgAfterRMethodProxy("removeTestProvider"));
            addMethodProxy(new FakeReplacePkgAfterRMethodProxy("setTestProviderLocation"));
            addMethodProxy(new FakeReplacePkgAfterRMethodProxy("clearTestProviderLocation"));
            addMethodProxy(new FakeReplacePkgAfterRMethodProxy("setTestProviderEnabled"));
            addMethodProxy(new ReplaceLastPkgMethodProxy("clearTestProviderEnabled"));
            addMethodProxy(new ReplaceLastPkgMethodProxy("setTestProviderStatus"));
            addMethodProxy(new ReplaceLastPkgMethodProxy("clearTestProviderStatus"));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("addGpsMeasurementListener", true));
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("addGpsNavigationMessageListener", true));
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("removeGpsMeasurementListener", 0));
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("removeGpsNavigationMessageListener", 0));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("requestGeofence", 0));
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("removeGeofence", 0));
        }

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.JELLY_BEAN) {
            addMethodProxy(new MethodProxies.GetLastKnownLocation());
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("addProximityAlert", 0));
        }

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.JELLY_BEAN) {
            addMethodProxy(new MethodProxies.RequestLocationUpdatesPI());
            addMethodProxy(new MethodProxies.RemoveUpdatesPI());
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            addMethodProxy(new MethodProxies.RequestLocationUpdates());
            addMethodProxy(new MethodProxies.RemoveUpdates());
        }

        addMethodProxy(new MethodProxies.IsProviderEnabled());
        addMethodProxy(new MethodProxies.GetBestProvider());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            addMethodProxy(new MethodProxies.GetLastLocation());
            addMethodProxy(new MethodProxies.AddGpsStatusListener());
            addMethodProxy(new MethodProxies.RemoveGpsStatusListener());
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("addNmeaListener", 0));
            addMethodProxy(new FakeReplaceLastPkgMethodProxy("removeNmeaListener", 0));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            addMethodProxy(new MethodProxies.RegisterGnssStatusCallback());
            addMethodProxy(new MethodProxies.UnregisterGnssStatusCallback());
        }
        if (BuildCompat.isQ()) { // 4.1.2
            addMethodProxy(new EmptyStaticMethodProxy("setLocationControllerExtraPackageEnabled"));
            addMethodProxy(new EmptyStaticMethodProxy("setExtraLocationControllerPackageEnabled"));
            addMethodProxy(new EmptyStaticMethodProxy("setExtraLocationControllerPackage"));
        }
        if (BuildCompat.isR()) { // 4.1.2
            addMethodProxy(new EmptyStaticMethodProxy("setLocationEnabledForUser"));
        }
        if (BuildCompat.isS()) { // 4.1.2
            // todo,暂时用不着
        }
    }

    private static class FakeReplaceLastPkgMethodProxy extends ReplaceLastPkgMethodProxy {
        private Object mDefValue;

        private FakeReplaceLastPkgMethodProxy(String name, Object def) {
            super(name);
            mDefValue = def;
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (isFakeLocationEnable()) {
                return mDefValue;
            }
            return super.call(who, method, args);
        }
    }

    // lds
    public static class FakeReplacePkgAfterRMethodProxy extends StaticMethodProxy {
        private Object mDefValue;

        public FakeReplacePkgAfterRMethodProxy(String name) {
            super(name);
        }

        public FakeReplacePkgAfterRMethodProxy(String name, Object def) {
            super(name);
            mDefValue = def;
        }

        protected boolean replaceAppPkg(Method method, Object[] args, int index) throws Throwable {
            if (index >= 0 && index < args.length && ((args[index] instanceof String))) {
                String v1 = (String) args[index];
                if (PCore.get().isAppInstalled(v1)) {

                    args[index] = PCore.get().getHostPkg();
                    return true;
                }
            }

            return false;
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (MethodProxy.isFakeLocationEnable()) {
                return mDefValue;
            }

            int index = args == null || args.length <= 0 ? -1 : args.length - 1;
            if (!replaceAppPkg(method, args, index) && Build.VERSION.SDK_INT >= 30 && index > 0) {
                replaceAppPkg(method, args, index - 1);
            }

            return super.call(who, method, args);
        }
    }
}
