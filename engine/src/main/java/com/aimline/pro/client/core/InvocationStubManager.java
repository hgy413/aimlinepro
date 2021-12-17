package com.aimline.pro.client.core;

import android.os.Build;

import com.aimline.pro.client.hook.base.MethodInvocationProxy;
import com.aimline.pro.client.hook.base.MethodInvocationStub;
import com.aimline.pro.client.hook.delegate.AppInstrumentation;
import com.aimline.pro.client.hook.proxies.accessibility.AccessibilityManagerStub;
import com.aimline.pro.client.hook.proxies.account.AccountManagerStub;
import com.aimline.pro.client.hook.proxies.alarm.AlarmManagerStub;
import com.aimline.pro.client.hook.proxies.am.ActivityManagerStub;
import com.aimline.pro.client.hook.proxies.am.HCallbackStub;
import com.aimline.pro.client.hook.proxies.appops.AppOpsManagerStub;
import com.aimline.pro.client.hook.proxies.appops.FlymePermissionServiceStub;
import com.aimline.pro.client.hook.proxies.appops.SmtOpsManagerStub;
import com.aimline.pro.client.hook.proxies.appwidget.AppWidgetManagerStub;
import com.aimline.pro.client.hook.proxies.content.integrity.AppIntegrityManagerStub;
import com.aimline.pro.client.hook.proxies.cross.ICrossProfileAppsStub;
import com.aimline.pro.client.hook.proxies.network.TetheringServiceStub;
import com.aimline.pro.client.hook.proxies.os.StatsManagerStub;
import com.aimline.pro.client.hook.proxies.os.UpdateEngineStub;
import com.aimline.pro.client.hook.proxies.print.PrintManagerStub;
import com.aimline.pro.client.hook.proxies.role.RoleManagerStub;
import com.aimline.pro.client.hook.proxies.slice.SliceManagerStub;
import com.aimline.pro.client.hook.proxies.system.NetworkScoreStub;
import com.aimline.pro.client.hook.proxies.task.ActivityTaskManagerStub;
import com.aimline.pro.client.hook.proxies.audio.AudioManagerStub;
import com.aimline.pro.client.hook.proxies.backup.BackupManagerStub;
import com.aimline.pro.client.hook.proxies.battery_stats.BatteryStatsHub;
import com.aimline.pro.client.hook.proxies.bluetooth.BluetoothStub;
import com.aimline.pro.client.hook.proxies.clipboard.ClipBoardStub;
import com.aimline.pro.client.hook.proxies.connectivity.ConnectivityStub;
import com.aimline.pro.client.hook.proxies.content.ContentServiceStub;
import com.aimline.pro.client.hook.proxies.context_hub.ContextHubServiceStub;
import com.aimline.pro.client.hook.proxies.os.DeviceIdentifiersPolicyServiceHub;
import com.aimline.pro.client.hook.proxies.devicepolicy.DevicePolicyManagerStub;
import com.aimline.pro.client.hook.proxies.display.DisplayStub;
import com.aimline.pro.client.hook.proxies.dropbox.DropBoxManagerStub;
import com.aimline.pro.client.hook.proxies.fingerprint.FingerprintManagerStub;
import com.aimline.pro.client.hook.proxies.graphics.GraphicsStatsStub;
import com.aimline.pro.client.hook.proxies.imms.MmsStub;
import com.aimline.pro.client.hook.proxies.input.InputMethodManagerStub;
import com.aimline.pro.client.hook.proxies.isms.ISmsStub;
import com.aimline.pro.client.hook.proxies.isub.ISubStub;
import com.aimline.pro.client.hook.proxies.job.JobServiceStub;
import com.aimline.pro.client.hook.proxies.libcore.LibCoreStub;
import com.aimline.pro.client.hook.proxies.location.LocationManagerStub;
import com.aimline.pro.client.hook.proxies.media.router.MediaRouterServiceStub;
import com.aimline.pro.client.hook.proxies.media.session.SessionManagerStub;
import com.aimline.pro.client.hook.proxies.mount.MountServiceStub;
import com.aimline.pro.client.hook.proxies.network.NetworkManagementStub;
import com.aimline.pro.client.hook.proxies.notification.NotificationManagerStub;
import com.aimline.pro.client.hook.proxies.permission.PermissionManagerStub;
import com.aimline.pro.client.hook.proxies.permission.UriGrantsManagerStub;
import com.aimline.pro.client.hook.proxies.persistent_data_block.PersistentDataBlockServiceStub;
import com.aimline.pro.client.hook.proxies.phonesubinfo.PhoneSubInfoStub;
import com.aimline.pro.client.hook.proxies.pm.PackageManagerStub;
import com.aimline.pro.client.hook.proxies.power.PowerManagerStub;
import com.aimline.pro.client.hook.proxies.pref.PerfManagerStub;
import com.aimline.pro.client.hook.proxies.restriction.RestrictionStub;
import com.aimline.pro.client.hook.proxies.search.SearchManagerStub;
import com.aimline.pro.client.hook.proxies.sem.SemClipboardStub;
import com.aimline.pro.client.hook.proxies.shortcut.ShortcutServiceStub;
import com.aimline.pro.client.hook.proxies.storage_stats.StorageStatsStub;
import com.aimline.pro.client.hook.proxies.system.LockSettingsStub;
import com.aimline.pro.client.hook.proxies.system.SystemUpdateStub;
import com.aimline.pro.client.hook.proxies.system.WifiScannerStub;
import com.aimline.pro.client.hook.proxies.telecom.TelecomManagerStub;
import com.aimline.pro.client.hook.proxies.telephony.HwTelephonyStub;
import com.aimline.pro.client.hook.proxies.telephony.TelephonyRegistryStub;
import com.aimline.pro.client.hook.proxies.telephony.TelephonyStub;
import com.aimline.pro.client.hook.proxies.trust.TrustManagerStub;
import com.aimline.pro.client.hook.proxies.usage.UsageStatsManagerStub;
import com.aimline.pro.client.hook.proxies.user.UserManagerStub;
import com.aimline.pro.client.hook.proxies.vibrator.VibratorStub;
import com.aimline.pro.client.hook.proxies.view.AutoFillManagerStub;
import com.aimline.pro.client.hook.proxies.vivo.VPerfManagerStub;
import com.aimline.pro.client.hook.proxies.wallpaper.WallpaperManagerStub;
import com.aimline.pro.client.hook.proxies.wifi.WifiManagerStub;
import com.aimline.pro.client.hook.proxies.window.WindowManagerStub;
import com.aimline.pro.client.interfaces.IInjector;
import com.aimline.pro.feature.Features;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.VLog;

import java.util.HashMap;
import java.util.Map;

import mirror.com.android.internal.app.ISmtOpsService;
import mirror.com.android.internal.telephony.IHwTelephony;

import static android.os.Build.VERSION_CODES.JELLY_BEAN_MR1;
import static android.os.Build.VERSION_CODES.JELLY_BEAN_MR2;
import static android.os.Build.VERSION_CODES.KITKAT;
import static android.os.Build.VERSION_CODES.LOLLIPOP;
import static android.os.Build.VERSION_CODES.LOLLIPOP_MR1;
import static android.os.Build.VERSION_CODES.M;
import static android.os.Build.VERSION_CODES.N;
import static android.os.Build.VERSION_CODES.O_MR1;
import static android.os.Build.VERSION_CODES.Q;

/**
 *
 */
public final class InvocationStubManager {
    private static final String TAG = "InvocationStubManager";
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
        if (PCore.get().isVAppProcess()) {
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
        if (PCore.get().isMainProcess()) {
            if (Features.mLog) {
                VLog.d(TAG, "injectInternal isMainProcess");
            }
            return;
        }
        if (PCore.get().isServerProcess()) {
            addInjector(new ActivityManagerStub());
            addInjector(new PackageManagerStub());
            if (Features.mLog) {
                VLog.d(TAG, "injectInternal isServerProcess");
            }
            return;
        }
        if (PCore.get().isVAppProcess()) {
            addInjector(new LibCoreStub());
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
                if (BuildCompat.isS()) { // 4.1.2
                    addInjector(new VibratorStub(true));
                } else {
                    addInjector(new VibratorStub());
                }
                addInjector(new WifiManagerStub());
                addInjector(new ContextHubServiceStub());
            }

            if (Build.VERSION.SDK_INT >= JELLY_BEAN_MR1) {
                addInjector(new UserManagerStub());
                addInjector(new WallpaperManagerStub()); // ova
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

                addInjector(new PrintManagerStub()); // 4.0.2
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
                addInjector(new UpdateEngineStub());
            }
            if (Build.VERSION.SDK_INT >= 28) { // 4.0.2
                addInjector(new ICrossProfileAppsStub());
            }
            if (BuildCompat.isOreo()) {
                addInjector(new AutoFillManagerStub());
                addInjector(new StorageStatsStub());
                addInjector(new NetworkScoreStub()); // 4.1.2
            }
            if (BuildCompat.isPie()) {
                addInjector(new SystemUpdateStub());
                addInjector(new LockSettingsStub());
                addInjector(new SliceManagerStub());
            }
            if (mirror.oem.IFlymePermissionService.TYPE != null) {
                addInjector(new FlymePermissionServiceStub());
            }
            if (BuildCompat.isQ()) {
                addInjector(new ActivityTaskManagerStub());
                addInjector(new DeviceIdentifiersPolicyServiceHub());
                addInjector(new UriGrantsManagerStub()); // lds
            }
            if (Build.VERSION.SDK_INT <= O_MR1) {  // lds
                addInjector(new TrustManagerStub());
            }
            if (Build.VERSION.SDK_INT >= Q) {  // lds
                if (BuildCompat.isVivo()) {
                    addInjector(new VPerfManagerStub());
                } else {
                    addInjector(new PerfManagerStub());
                }
                addInjector(new RoleManagerStub()); // 4.0.2
            }
            if (Build.VERSION.SDK_INT >= 30) {
                addInjector(new PermissionManagerStub());
                addInjector(new AppIntegrityManagerStub());
                addInjector(new TetheringServiceStub());
                addInjector(new StatsManagerStub());
            }
            if ("samsung".equalsIgnoreCase(Build.BRAND) && BuildCompat.isQ()) {  // lds
                addInjector(new SemClipboardStub());
            }
        }
        if (Features.mLog) {
            VLog.d(TAG, "injectInternal App end");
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