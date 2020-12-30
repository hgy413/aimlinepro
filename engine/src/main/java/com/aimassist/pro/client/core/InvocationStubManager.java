package com.aimassist.pro.client.core;

import android.os.Build;

import com.aimassist.pro.client.hook.base.MethodInvocationProxy;
import com.aimassist.pro.client.hook.base.MethodInvocationStub;
import com.aimassist.pro.client.hook.delegate.AppInstrumentation;
import com.aimassist.pro.client.hook.proxies.accessibility.AccessibilityManagerStub;
import com.aimassist.pro.client.hook.proxies.account.AccountManagerStub;
import com.aimassist.pro.client.hook.proxies.alarm.AlarmManagerStub;
import com.aimassist.pro.client.hook.proxies.am.ActivityManagerStub;
import com.aimassist.pro.client.hook.proxies.am.HCallbackStub;
import com.aimassist.pro.client.hook.proxies.appops.AppOpsManagerStub;
import com.aimassist.pro.client.hook.proxies.appops.FlymePermissionServiceStub;
import com.aimassist.pro.client.hook.proxies.appops.SmtOpsManagerStub;
import com.aimassist.pro.client.hook.proxies.appwidget.AppWidgetManagerStub;
import com.aimassist.pro.client.hook.proxies.audio.AudioManagerStub;
import com.aimassist.pro.client.hook.proxies.backup.BackupManagerStub;
import com.aimassist.pro.client.hook.proxies.battery_stats.BatteryStatsHub;
import com.aimassist.pro.client.hook.proxies.bluetooth.BluetoothStub;
import com.aimassist.pro.client.hook.proxies.clipboard.ClipBoardStub;
import com.aimassist.pro.client.hook.proxies.connectivity.ConnectivityStub;
import com.aimassist.pro.client.hook.proxies.content.ContentServiceStub;
import com.aimassist.pro.client.hook.proxies.context_hub.ContextHubServiceStub;
import com.aimassist.pro.client.hook.proxies.devicepolicy.DevicePolicyManagerStub;
import com.aimassist.pro.client.hook.proxies.display.DisplayStub;
import com.aimassist.pro.client.hook.proxies.dropbox.DropBoxManagerStub;
import com.aimassist.pro.client.hook.proxies.fingerprint.FingerprintManagerStub;
import com.aimassist.pro.client.hook.proxies.graphics.GraphicsStatsStub;
import com.aimassist.pro.client.hook.proxies.imms.MmsStub;
import com.aimassist.pro.client.hook.proxies.input.InputMethodManagerStub;
import com.aimassist.pro.client.hook.proxies.isms.ISmsStub;
import com.aimassist.pro.client.hook.proxies.isub.ISubStub;
import com.aimassist.pro.client.hook.proxies.job.JobServiceStub;
import com.aimassist.pro.client.hook.proxies.location.LocationManagerStub;
import com.aimassist.pro.client.hook.proxies.media.router.MediaRouterServiceStub;
import com.aimassist.pro.client.hook.proxies.media.session.SessionManagerStub;
import com.aimassist.pro.client.hook.proxies.mount.MountServiceStub;
import com.aimassist.pro.client.hook.proxies.network.NetworkManagementStub;
import com.aimassist.pro.client.hook.proxies.notification.NotificationManagerStub;
import com.aimassist.pro.client.hook.proxies.os.DeviceIdentifiersPolicyServiceHub;
import com.aimassist.pro.client.hook.proxies.permission.PermissionManagerStub;
import com.aimassist.pro.client.hook.proxies.permission.UriGrantsManagerStub;
import com.aimassist.pro.client.hook.proxies.persistent_data_block.PersistentDataBlockServiceStub;
import com.aimassist.pro.client.hook.proxies.phonesubinfo.PhoneSubInfoStub;
import com.aimassist.pro.client.hook.proxies.pm.PackageManagerStub;
import com.aimassist.pro.client.hook.proxies.power.PowerManagerStub;
import com.aimassist.pro.client.hook.proxies.restriction.RestrictionStub;
import com.aimassist.pro.client.hook.proxies.search.SearchManagerStub;
import com.aimassist.pro.client.hook.proxies.shortcut.ShortcutServiceStub;
import com.aimassist.pro.client.hook.proxies.storage_stats.StorageStatsStub;
import com.aimassist.pro.client.hook.proxies.system.LockSettingsStub;
import com.aimassist.pro.client.hook.proxies.system.SystemUpdateStub;
import com.aimassist.pro.client.hook.proxies.system.WifiScannerStub;
import com.aimassist.pro.client.hook.proxies.task.ActivityTaskManagerStub;
import com.aimassist.pro.client.hook.proxies.telecom.TelecomManagerStub;
import com.aimassist.pro.client.hook.proxies.telephony.HwTelephonyStub;
import com.aimassist.pro.client.hook.proxies.telephony.TelephonyRegistryStub;
import com.aimassist.pro.client.hook.proxies.telephony.TelephonyStub;
import com.aimassist.pro.client.hook.proxies.usage.UsageStatsManagerStub;
import com.aimassist.pro.client.hook.proxies.user.UserManagerStub;
import com.aimassist.pro.client.hook.proxies.vibrator.VibratorStub;
import com.aimassist.pro.client.hook.proxies.view.AutoFillManagerStub;
import com.aimassist.pro.client.hook.proxies.wifi.WifiManagerStub;
import com.aimassist.pro.client.hook.proxies.window.WindowManagerStub;
import com.aimassist.pro.client.interfaces.IInjector;
import com.aimassist.pro.helper.compat.BuildCompat;

import java.util.HashMap;
import java.util.Map;

import mirror.android.app.UriGrantsManager;
import mirror.com.android.internal.app.ISmtOpsService;
import mirror.com.android.internal.telephony.IHwTelephony;

import static android.os.Build.VERSION_CODES.JELLY_BEAN_MR1;
import static android.os.Build.VERSION_CODES.JELLY_BEAN_MR2;
import static android.os.Build.VERSION_CODES.KITKAT;
import static android.os.Build.VERSION_CODES.LOLLIPOP;
import static android.os.Build.VERSION_CODES.LOLLIPOP_MR1;
import static android.os.Build.VERSION_CODES.M;
import static android.os.Build.VERSION_CODES.N;

/**
 *
 */
public final class InvocationStubManager {

    private static InvocationStubManager sInstance = new InvocationStubManager();
    private static boolean sInit;

    private Map<Class<?>, IInjector> mInjectors = new HashMap<>(13);

    private InvocationStubManager() {
    }

    public static InvocationStubManager getInstance() {
        return sInstance;
    }

    void injectAll() throws Throwable {
        for (IInjector injector : mInjectors.values()) {
            injector.inject();
        }
        if (AAEngine.get().isVAppProcess()) {
            // XXX: Lazy inject the Instrumentation,
            addInjector(AppInstrumentation.getDefault());
        }
    }

    /**
     * @return if the InvocationStubManager has been initialized.
     */
    public boolean isInit() {
        return sInit;
    }


    public void init() throws Throwable {
        if (isInit()) {
            throw new IllegalStateException("InvocationStubManager Has been initialized.");
        }
        injectInternal();
        sInit = true;

    }

    private void injectInternal() throws Throwable {
        if (AAEngine.get().isMainProcess()) {
            return;
        }
        if (AAEngine.get().isServerProcess()) {
            addInjector(new ActivityManagerStub());
            addInjector(new PackageManagerStub());
            return;
        }
        if (AAEngine.get().isVAppProcess()) {
            //addInjector(new LibCoreStub());
            addInjector(new ActivityManagerStub());
            addInjector(new PackageManagerStub());
            addInjector(HCallbackStub.getDefault());
            addInjector(new ISmsStub());
            addInjector(new ISubStub());
            addInjector(new DropBoxManagerStub());
            addInjector(new NotificationManagerStub());
            addInjector(new LocationManagerStub());
            addInjector(new WindowManagerStub());
            addInjector(new ClipBoardStub());
            addInjector(new MountServiceStub());
            addInjector(new BackupManagerStub());
            addInjector(new TelephonyStub());
            addInjector(new AccessibilityManagerStub());
            if (BuildCompat.isOreo()) {
                if (IHwTelephony.TYPE != null) {
                    addInjector(new HwTelephonyStub());
                }
            }
            addInjector(new TelephonyRegistryStub());
            addInjector(new PhoneSubInfoStub());
            addInjector(new PowerManagerStub());
            addInjector(new AppWidgetManagerStub());
            addInjector(new AccountManagerStub());
            addInjector(new AudioManagerStub());
            addInjector(new SearchManagerStub());
            addInjector(new ContentServiceStub());
            addInjector(new ConnectivityStub());
            addInjector(new BluetoothStub());

            if (Build.VERSION.SDK_INT >= JELLY_BEAN_MR2) {
                addInjector(new VibratorStub());
                addInjector(new WifiManagerStub());
                addInjector(new ContextHubServiceStub());
            }

            if (Build.VERSION.SDK_INT >= JELLY_BEAN_MR1) {
                addInjector(new UserManagerStub());
            }

            if (Build.VERSION.SDK_INT >= JELLY_BEAN_MR1) {
                addInjector(new DisplayStub());
            }
            if (Build.VERSION.SDK_INT >= LOLLIPOP) {
                addInjector(new PersistentDataBlockServiceStub());
                addInjector(new InputMethodManagerStub());
                addInjector(new MmsStub());
                addInjector(new SessionManagerStub());
                addInjector(new JobServiceStub());
                addInjector(new RestrictionStub());
                addInjector(new TelecomManagerStub());
            }
            if (Build.VERSION.SDK_INT >= KITKAT) {
                addInjector(new AlarmManagerStub());
                addInjector(new AppOpsManagerStub());
                addInjector(new MediaRouterServiceStub());
                if (ISmtOpsService.TYPE != null) {
                    addInjector(new SmtOpsManagerStub());
                }
            }
            if (Build.VERSION.SDK_INT >= LOLLIPOP_MR1) {
                addInjector(new GraphicsStatsStub());
                addInjector(new UsageStatsManagerStub());
            }
            if (Build.VERSION.SDK_INT >= M) {
                addInjector(new FingerprintManagerStub());
                addInjector(new NetworkManagementStub());
            }
            if (Build.VERSION.SDK_INT >= N) {
                addInjector(new WifiScannerStub());
                addInjector(new ShortcutServiceStub());
                addInjector(new DevicePolicyManagerStub());
                addInjector(new BatteryStatsHub());
            }
            if (BuildCompat.isOreo()) {
                addInjector(new AutoFillManagerStub());
                addInjector(new StorageStatsStub());
            }
            if (BuildCompat.isPie()) {
                addInjector(new SystemUpdateStub());
                addInjector(new LockSettingsStub());
            }
            if (mirror.oem.IFlymePermissionService.TYPE != null) {
                addInjector(new FlymePermissionServiceStub());
            }
            if (BuildCompat.isQ()) {
                addInjector(new ActivityTaskManagerStub());
                addInjector(new DeviceIdentifiersPolicyServiceHub());
            }
            if (BuildCompat.isR()) {
                addInjector(new PermissionManagerStub());
            }
            if (UriGrantsManager.getService != null) {
                addInjector(new UriGrantsManagerStub());
            }
        }
    }

    private void addInjector(IInjector IInjector) {
        mInjectors.put(IInjector.getClass(), IInjector);
    }

    public <T extends IInjector> T findInjector(Class<T> clazz) {
        // noinspection unchecked
        return (T) mInjectors.get(clazz);
    }

    public <T extends IInjector> void checkEnv(Class<T> clazz) {
        IInjector IInjector = findInjector(clazz);
        if (IInjector != null && IInjector.isEnvBad()) {
            try {
                IInjector.inject();
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
    }

    public void checkAllEnv() {
        for (IInjector injector : mInjectors.values()) {
            if (injector.isEnvBad()) {
                try {
                    injector.inject();
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public <T extends IInjector, H extends MethodInvocationStub> H getInvocationStub(Class<T> injectorClass) {
        T injector = findInjector(injectorClass);
        if (injector instanceof MethodInvocationProxy) {
            // noinspection unchecked
            return (H) ((MethodInvocationProxy) injector).getInvocationStub();
        }
        return null;
    }

}