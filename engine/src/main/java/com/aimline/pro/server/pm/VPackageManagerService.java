package com.aimline.pro.server.pm;

import android.annotation.TargetApi;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionGroupInfo;
import android.content.pm.PermissionInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.SharedLibraryInfo;
import android.content.pm.VersionedPackage;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.text.TextUtils;
import android.util.Log;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.fixer.ComponentFixer;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.ObjectsCompat;
import com.aimline.pro.helper.compat.PermissionCompat;
import com.aimline.pro.helper.utils.ComponentUtils;
import com.aimline.pro.helper.utils.SignaturesUtils;
import com.aimline.pro.helper.utils.Singleton;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.remote.ReceiverInfo;
import com.aimline.pro.remote.VParceledListSlice;
import com.aimline.pro.server.am.VActivityManagerService;
import com.aimline.pro.server.interfaces.IPackageManager;
import com.aimline.pro.server.pm.installer.VPackageInstallerService;
import com.aimline.pro.server.pm.parser.PackageParserEx;
import com.aimline.pro.server.pm.parser.VPackage;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mirror.android.content.pm.SharedLibraryInfo26;


/**
 *
 */
public class VPackageManagerService extends IPackageManager.Stub {

    static final String TAG = "PackageManager";
    static final Comparator<ResolveInfo> sResolvePrioritySorter = new Comparator<ResolveInfo>() {
        public int compare(ResolveInfo r1, ResolveInfo r2) {
            int v1 = r1.priority;
            int v2 = r2.priority;
            if (v1 != v2) {
                return (v1 > v2) ? -1 : 1;
            }
            v1 = r1.preferredOrder;
            v2 = r2.preferredOrder;
            if (v1 != v2) {
                return (v1 > v2) ? -1 : 1;
            }
            if (r1.isDefault != r2.isDefault) {
                return r1.isDefault ? -1 : 1;
            }
            v1 = r1.match;
            v2 = r2.match;
            if (v1 != v2) {
                return (v1 > v2) ? -1 : 1;
            }
            return 0;
        }
    };
    private static final Singleton<VPackageManagerService> gService = new Singleton<VPackageManagerService>() {
        @Override
        protected VPackageManagerService create() {
            return new VPackageManagerService();
        }
    };
    private static final Comparator<ProviderInfo> sProviderInitOrderSorter = new Comparator<ProviderInfo>() {
        public int compare(ProviderInfo p1, ProviderInfo p2) {
            final int v1 = p1.initOrder;
            final int v2 = p2.initOrder;
            return (v1 > v2) ? -1 : ((v1 < v2) ? 1 : 0);
        }
    };

    private final ActivityIntentResolver mActivities = new ActivityIntentResolver();
    private final ServiceIntentResolver mServices = new ServiceIntentResolver();
    private final ActivityIntentResolver mReceivers = new ActivityIntentResolver();
    private final ProviderIntentResolver mProviders =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT ? new ProviderIntentResolver() : null;

    private final HashMap<ComponentName, VPackage.ProviderComponent> mProvidersByComponent = new HashMap<>();

    private final HashMap<String, VPackage.PermissionComponent> mPermissions = new HashMap<>();
    private final HashMap<String, VPackage.PermissionGroupComponent> mPermissionGroups = new HashMap<>();
    private final HashMap<String, VPackage.ProviderComponent> mProvidersByAuthority = new HashMap<>();

    private final Map<String, VPackage> mPackages = PackageCacheManager.PACKAGE_CACHE;
    private final Map<String, String[]> mDangerousPermissions = new HashMap<>();

    // 4.0.2
    private final Set<String> mHostRequestedPermissionSet  = new HashSet(20);;
    private HandlerThread mHandlerThread;
    private Handler mHandler;

    private VPackageManagerService() {
        this.loadHostRequestedPermission();
    }

    private void tryAutoStartAssistant() { // 4.0.2
        if (Build.VERSION.SDK_INT < 21) {
            return;
        }
        PackageManager pm = PCore.get().getPackageManager();
        if (pm != null) {
            if (VPackageManagerService.getApplicationInfo(pm, StubManifest.PACKAGE_NAME_32BIT, 0x80) == null) {
                return;
            }

            try {
                VActivityManager.get().tryStartAndCheck32BitStartPermission();
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
    }

    private static ApplicationInfo getApplicationInfo(PackageManager pm, String pkgName, int flags) { // 4.0.2
        if (pm != null && !TextUtils.isEmpty(pkgName)) {
            try {
                return pm.getApplicationInfo(pkgName, flags);
            } catch (Exception unused_ex) {
                return null;
            }
        }
        return null;
    }

    private void loadHostRequestedPermission() { // 4.0.2
        try {
            mHostRequestedPermissionSet.clear();
            String hostPkg = PCore.get().getHostPkg();
            PackageInfo info = PCore.get().getOutsidePackageInfo(hostPkg, 0x1000);
            if (info != null && info.requestedPermissions != null && info.requestedPermissions.length > 0) {
                String[] permissions = info.requestedPermissions;
                for (int i = 0; i < permissions.length; ++i) {
                    this.mHostRequestedPermissionSet.add(permissions[i]);
                }
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    public static void systemReady() {
        new VUserManagerService(PCore.get().getContext(), get(), new char[0], get().mPackages);
        try { // 4.0.2
            PCore.get().getContext().getExternalFilesDir("tombstones");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static VPackageManagerService get() {
        return gService.get();
    }

    void analyzePackageLocked(VPackage pkg) {
        int N = pkg.activities.size();
        for (int i = 0; i < N; i++) {
            VPackage.ActivityComponent a = pkg.activities.get(i);
            if (a.info.processName == null) {
                a.info.processName = a.info.packageName;
            }
            if (SpecialComponentList.FACEBOOK_APP_LIST.contains(pkg.packageName)) { // 4.0.2
                a.info.enabled = true;
            }
            mActivities.addActivity(a, "activity");
        }
        N = pkg.services.size();
        for (int i = 0; i < N; i++) {
            VPackage.ServiceComponent a = pkg.services.get(i);
            if (a.info.processName == null) {
                a.info.processName = a.info.packageName;
            }
            mServices.addService(a);
        }
        N = pkg.receivers.size();
        for (int i = 0; i < N; i++) {
            VPackage.ActivityComponent a = pkg.receivers.get(i);
            if (a.info.processName == null) {
                a.info.processName = a.info.packageName;
            }
            mReceivers.addActivity(a, "receiver");
        }

        N = pkg.providers.size();
        for (int i = 0; i < N; i++) {
            VPackage.ProviderComponent p = pkg.providers.get(i);
            if (p.info.processName == null) {
                p.info.processName = p.info.packageName;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                mProviders.addProvider(p);
            }
            String[] names = p.info.authority.split(";");
            synchronized (mProvidersByAuthority) {
                for (String name : names) {
                    if (!mProvidersByAuthority.containsKey(name)) {
                        if (SpecialComponentList.INSTAGRAM_APP_SET.contains(pkg.packageName)) { // 4.1.2
                            p.info.enabled = true;
                        }
                        mProvidersByAuthority.put(name, p);
                    }
                }
            }
            mProvidersByComponent.put(p.getComponentName(), p);
        }

        N = pkg.permissions.size();
        for (int i = 0; i < N; i++) {
            VPackage.PermissionComponent permission = pkg.permissions.get(i);
            mPermissions.put(permission.info.name, permission);
        }
        N = pkg.permissionGroups.size();
        for (int i = 0; i < N; i++) {
            VPackage.PermissionGroupComponent group = pkg.permissionGroups.get(i);
            mPermissionGroups.put(group.className, group);
        }
        //d permissions
        synchronized (mDangerousPermissions) {
            mDangerousPermissions
                    .put(pkg.packageName, PermissionCompat.findDangerousPermissions(pkg.requestedPermissions));
        }
    }

    @Override
    public String[] getDangrousPermissions(String packageName) {
        synchronized (mDangerousPermissions) {
            return mDangerousPermissions.get(packageName);
        }
    }

    void deletePackageLocked(String packageName) {
        VPackage pkg = mPackages.get(packageName);
        if (pkg == null) {
            return;
        }
        int N = pkg.activities.size();
        for (int i = 0; i < N; i++) {
            VPackage.ActivityComponent a = pkg.activities.get(i);
            mActivities.removeActivity(a, "activity");
        }
        N = pkg.services.size();
        for (int i = 0; i < N; i++) {
            VPackage.ServiceComponent a = pkg.services.get(i);
            mServices.removeService(a);
        }
        N = pkg.receivers.size();
        for (int i = 0; i < N; i++) {
            VPackage.ActivityComponent a = pkg.receivers.get(i);
            mReceivers.removeActivity(a, "receiver");
        }

        N = pkg.providers.size();
        for (int i = 0; i < N; i++) {
            VPackage.ProviderComponent p = pkg.providers.get(i);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                mProviders.removeProvider(p);
            }
            String[] names = p.info.authority.split(";");
            synchronized (mProvidersByAuthority) {
                for (String name : names) {
                    mProvidersByAuthority.remove(name);
                }
            }
            mProvidersByComponent.remove(p.getComponentName());
        }

        N = pkg.permissions.size();
        for (int i = 0; i < N; i++) {
            VPackage.PermissionComponent permission = pkg.permissions.get(i);
            mPermissions.remove(permission.className);
        }
        N = pkg.permissionGroups.size();
        for (int i = 0; i < N; i++) {
            VPackage.PermissionGroupComponent group = pkg.permissionGroups.get(i);
            mPermissionGroups.remove(group.className);
        }
    }

    @Override
    public List<String> getSharedLibraries(String packageName) {
        synchronized (mPackages) {
            VPackage p = mPackages.get(packageName);
            if (p != null) {
                return p.usesLibraries;
            }
            return null;
        }
    }

    @Override
    public PackageInfo getPackageInfo(String packageName, int flags, int userId) {
        checkUserId(userId);
        synchronized (mPackages) {
            VPackage p = mPackages.get(packageName);
            if (p != null) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return null;
                }
                return generatePackageInfo(p, ps, flags, userId);
            }
        }
        return null;
    }

    private PackageSetting getPackageSettingLocked(String packageName) {
        VPackage p;
        synchronized (mPackages) {
            p = mPackages.get(packageName);
        }
        if (p != null) {
            return (PackageSetting) p.mExtras;
        }
        return null;
    }


    private PackageInfo generatePackageInfo(VPackage p, PackageSetting ps, int flags, int userId) {
        flags = updateFlagsNought(flags);
        PackageInfo packageInfo = PackageParserEx.generatePackageInfo(p, flags, ps.appMode,
                ps.firstInstallTime, ps.lastUpdateTime, ps.readUserState(userId), userId);
        if (packageInfo != null) {
            return packageInfo;
        }
        return null;
    }

    private int updateFlagsNought(int flags) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return flags;
        }
        if ((flags & (PackageManager.MATCH_DIRECT_BOOT_UNAWARE
                | PackageManager.MATCH_DIRECT_BOOT_AWARE)) != 0) {
            // Caller expressed an explicit opinion about what encryption
            // aware/unaware components they want to see, so fall through and
            // give them what they want
        } else {
            // Caller expressed no opinion, so match based on user state
            flags |= PackageManager.MATCH_DIRECT_BOOT_AWARE | PackageManager.MATCH_DIRECT_BOOT_UNAWARE;
        }
        return flags;
    }

    private void checkUserId(int userId) {
        if (!VUserManagerService.get().exists(userId)) {
            throw new SecurityException("Invalid userId " + userId);
        }
    }

    @Override
    public ActivityInfo getActivityInfo(ComponentName component, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        synchronized (mPackages) {
            VPackage p = mPackages.get(component.getPackageName());
            if (p != null) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return null;
                }
                VPackage.ActivityComponent a = mActivities.mActivities.get(component);
                if (a != null) {
                    ActivityInfo activityInfo =
                            PackageParserEx.generateActivityInfo(a, flags, ps.readUserState(userId), userId);
                    ComponentFixer.fixComponentInfo(ps, activityInfo, userId);
                    return activityInfo;
                }
            }
        }
        return null;
    }

    @Override
    public boolean activitySupportsIntent(ComponentName component, Intent intent, String resolvedType) {
        synchronized (mPackages) {
            VPackage.ActivityComponent a = mActivities.mActivities.get(component);
            if (a == null) {
                return false;
            }
            for (int i = 0; i < a.intents.size(); i++) {
                if (a.intents.get(i).filter
                        .match(intent.getAction(), resolvedType, intent.getScheme(), intent.getData(),
                                intent.getCategories(), TAG) >= 0) {
                    return true;
                }
            }
            return false;
        }
    }

	// lds
    public static boolean isEnabledLPr(ComponentInfo componentInfo, int flags, int userId) {
        ComponentName component = ComponentUtils.toComponentName(componentInfo);
        int state = ComponentStateManager.user(userId).get(component);
        if (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) { 
            return (VirtualRuntime.is64bit()) || !"com.facebook.orca".equals(component.getPackageName())
                    || !ComponentStateConstant.COMPONENT_NAME_LIST.contains(component) ? componentInfo.enabled : true;
        }
        if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
            return false;
        }
        if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED) {
            return false;
        }
        if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER) {
            return false;
        }
        return true;
    }

    @Override
    public ActivityInfo getReceiverInfo(ComponentName component, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        synchronized (mPackages) {
            VPackage p = mPackages.get(component.getPackageName());
            if (p != null) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return null;
                }
                VPackage.ActivityComponent a = mReceivers.mActivities.get(component);
                if (a != null && isEnabledLPr(a.info, flags, userId)) {
                    ActivityInfo receiverInfo =
                            PackageParserEx.generateActivityInfo(a, flags, ps.readUserState(userId), userId);
                    ComponentFixer.fixComponentInfo(ps, receiverInfo, userId);
                    return receiverInfo;
                }
            }
        }
        return null;
    }

    @Override
    public ServiceInfo getServiceInfo(ComponentName component, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        synchronized (mPackages) {
            VPackage p = mPackages.get(component.getPackageName());
            if (p != null) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return null;
                }
                VPackage.ServiceComponent s = mServices.mServices.get(component);
                if (s != null) {
                    ServiceInfo serviceInfo =
                            PackageParserEx.generateServiceInfo(s, flags, ps.readUserState(userId), userId);
                    ComponentFixer.fixComponentInfo(ps, serviceInfo, userId);
                    return serviceInfo;
                }
            }
        }
        return null;
    }

    @Override
    public ProviderInfo getProviderInfo(ComponentName component, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        synchronized (mPackages) {
            VPackage p = mPackages.get(component.getPackageName());
            if (p != null) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return null;
                }
                VPackage.ProviderComponent provider = mProvidersByComponent.get(component);
                if (provider != null && isEnabledLPr(provider.info, flags, userId)) {
                    ProviderInfo providerInfo =
                            PackageParserEx.generateProviderInfo(provider, flags, ps.readUserState(userId), userId);
                    ComponentFixer.fixComponentInfo(ps, providerInfo, userId);
                    return providerInfo;
                }
            }
        }
        return null;
    }

    @Override
    public ResolveInfo resolveIntent(Intent intent, String resolvedType, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        List<ResolveInfo> query = queryIntentActivities(intent, resolvedType, flags, 0);
        return chooseBestActivity(intent, resolvedType, flags, query);
    }

    private ResolveInfo chooseBestActivity(Intent intent, String resolvedType, int flags, List<ResolveInfo> query) {
        if (query != null) {
            final int N = query.size();
            if (N == 1) {
                return query.get(0);
            } else if (N > 1) {
                // If there is more than one activity with the same priority,
                // then let the user decide between them.
                ResolveInfo r0 = query.get(0);
                ResolveInfo r1 = query.get(1);
                // If the first activity has a higher priority, or a different
                // default, then it is always desireable to pick it.
                if (r0.priority != r1.priority || r0.preferredOrder != r1.preferredOrder
                        || r0.isDefault != r1.isDefault) {
                    return query.get(0);
                }
                // If we have saved a preference for a preferred activity for
                // this Intent, use that.

                ResolveInfo ri = findPreferredActivity(intent, resolvedType,
                        flags, query, r0.priority);
                //noinspection ConstantConditions
                if (ri != null) {
                    return ri;
                }
                return query.get(0);
            }
        }
        return null;
    }

    private ResolveInfo findPreferredActivity(Intent intent, String resolvedType, int flags, List<ResolveInfo> query,
                                              int priority) {
        return null;
    }

    @Override
    public List<ResolveInfo> queryIntentActivities(Intent intent, String resolvedType, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        ComponentName comp = intent.getComponent();
        if (comp == null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1) {
                if (intent.getSelector() != null) {
                    intent = intent.getSelector();
                    comp = intent.getComponent();
                }
            }
        }
        if (comp != null) {
            final List<ResolveInfo> list = new ArrayList<ResolveInfo>(1);
            final ActivityInfo ai = getActivityInfo(comp, flags, userId);
            if (ai != null) {
                final ResolveInfo ri = new ResolveInfo();
                ri.activityInfo = ai;
                list.add(ri);
            }
            return list;
        }

        // reader
        synchronized (mPackages) {
            final String pkgName = intent.getPackage();
            if (pkgName == null) {
                return mActivities.queryIntent(intent, resolvedType, flags, userId);
            }
            final VPackage pkg = mPackages.get(pkgName);
            if (pkg != null) {
                PackageSetting ps = (PackageSetting)pkg.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return Collections.emptyList();
                }
                return mActivities.queryIntentForPackage(intent, resolvedType, flags, pkg.activities, userId);
            }
            return Collections.emptyList();
        }
    }

    @Override
    public List<ResolveInfo> queryIntentReceivers(Intent intent, String resolvedType, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        ComponentName comp = intent.getComponent();
        if (comp == null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1) {
                if (intent.getSelector() != null) {
                    intent = intent.getSelector();
                    comp = intent.getComponent();
                }
            }
        }
        if (comp != null) {
            List<ResolveInfo> list = new ArrayList<ResolveInfo>(1);
            ActivityInfo ai = getReceiverInfo(comp, flags, userId);
            if (ai != null) {
                ResolveInfo ri = new ResolveInfo();
                ri.activityInfo = ai;
                list.add(ri);
            }
            return list;
        }

        // reader
        synchronized (mPackages) {
            String pkgName = intent.getPackage();
            if (pkgName == null) {
                return mReceivers.queryIntent(intent, resolvedType, flags, userId);
            }
            final VPackage pkg = mPackages.get(pkgName);
            if (pkg != null) {
                return mReceivers.queryIntentForPackage(intent, resolvedType, flags, pkg.receivers, userId);
            }
            return Collections.emptyList();
        }
    }

    @Override
    public ResolveInfo resolveService(Intent intent, String resolvedType, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        List<ResolveInfo> query = queryIntentServices(intent, resolvedType, flags, userId);
        if (query != null) {
            if (query.size() >= 1) {
                // If there is more than one service with the same priority,
                // just arbitrarily pick the first one.
                return query.get(0);
            }
        }
        return null;
    }

    @Override
    public List<ResolveInfo> queryIntentServices(Intent intent, String resolvedType, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        ComponentName comp = intent.getComponent();
        if (comp == null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1) {
                if (intent.getSelector() != null) {
                    intent = intent.getSelector();
                    comp = intent.getComponent();
                }
            }
        }
        if (comp != null) {
            final List<ResolveInfo> list = new ArrayList<ResolveInfo>(1);
            final ServiceInfo si = getServiceInfo(comp, flags, userId);
            if (si != null) {
                final ResolveInfo ri = new ResolveInfo();
                ri.serviceInfo = si;
                list.add(ri);
            }
            return list;
        }

        // reader
        synchronized (mPackages) {
            String pkgName = intent.getPackage();
            if (pkgName == null) {
                return mServices.queryIntent(intent, resolvedType, flags, userId);
            }
            final VPackage pkg = mPackages.get(pkgName);
            if (pkg != null) {
                PackageSetting ps = (PackageSetting)pkg.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return Collections.emptyList();
                }
                return mServices.queryIntentForPackage(intent, resolvedType, flags, pkg.services, userId);
            }
            return Collections.emptyList();
        }
    }

    @TargetApi(Build.VERSION_CODES.KITKAT)
    @Override
    public List<ResolveInfo> queryIntentContentProviders(Intent intent, String resolvedType, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        ComponentName comp = intent.getComponent();
        if (comp == null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1) {
                if (intent.getSelector() != null) {
                    intent = intent.getSelector();
                    comp = intent.getComponent();
                }
            }
        }
        if (comp != null) {
            final List<ResolveInfo> list = new ArrayList<ResolveInfo>(1);
            final ProviderInfo pi = getProviderInfo(comp, flags, userId);
            if (pi != null) {
                final ResolveInfo ri = new ResolveInfo();
                ri.providerInfo = pi;
                list.add(ri);
            }
            return list;
        }
        // reader
        synchronized (mPackages) {
            String pkgName = intent.getPackage();
            if (pkgName == null) {
                return mProviders.queryIntent(intent, resolvedType, flags, userId);
            }
            final VPackage pkg = mPackages.get(pkgName);
            if (pkg != null) {
                PackageSetting ps = (PackageSetting)pkg.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return Collections.emptyList();
                }
                return mProviders.queryIntentForPackage(intent, resolvedType, flags, pkg.providers, userId);
            }
            return Collections.emptyList();
        }
    }

    @Override
    public VParceledListSlice<ProviderInfo> queryContentProviders(String processName, int vuid, int flags) {
        int userId = VUserHandle.getUserId(vuid);
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        ArrayList<ProviderInfo> finalList = new ArrayList<>(3);
        // reader
        synchronized (mPackages) {
            for (VPackage.ProviderComponent p : mProvidersByAuthority.values()) {
                if (!isEnabledLPr(p.info, flags, userId)) {
                    continue;
                }
                PackageSetting ps = (PackageSetting) p.owner.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    continue;
                }
                if (processName == null
                        || (ps.appId == VUserHandle.getAppId(vuid) && p.info.processName.equals(processName))) {
                    ProviderInfo providerInfo =
                            PackageParserEx.generateProviderInfo(p, flags, ps.readUserState(userId), userId);
                    finalList.add(providerInfo);
                }
            }
        }
        if (!finalList.isEmpty()) {
            Collections.sort(finalList, sProviderInitOrderSorter);
        }
        return new VParceledListSlice<>(finalList);
    }


    @Override
    public VParceledListSlice<PackageInfo> getInstalledPackages(int flags, int userId) {
        checkUserId(userId);
        ArrayList<PackageInfo> pkgList = new ArrayList<>(mPackages.size());
        synchronized (mPackages) {
            for (VPackage p : mPackages.values()) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    continue;
                }
                PackageInfo info = generatePackageInfo(p, ps, flags, userId);
                if (info != null) {
                    pkgList.add(info);
                }
            }
        }
        return new VParceledListSlice<>(pkgList);
    }

    @Override
    public VParceledListSlice<ApplicationInfo> getInstalledApplications(int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        ArrayList<ApplicationInfo> list = new ArrayList<>(mPackages.size());
        synchronized (mPackages) {
            for (VPackage p : mPackages.values()) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    continue;
                }
                ApplicationInfo info = PackageParserEx.generateApplicationInfo(p, flags,
                        ps.readUserState(userId), userId);
                if (info != null) {
                    list.add(info);
                }
            }
        }
        return new VParceledListSlice<>(list);
    }

    @Override
    public PermissionInfo getPermissionInfo(String name, int flags) {
        synchronized (mPackages) {
            VPackage.PermissionComponent p = mPermissions.get(name);
            if (p != null) {
                return new PermissionInfo(p.info);
            }
        }
        return null;
    }

    @Override
    public List<PermissionInfo> queryPermissionsByGroup(String group, int flags) {
        List<PermissionInfo> infos = new ArrayList<>();
        if (group != null) {
            synchronized (mPackages) {
                for (VPackage.PermissionComponent p : mPermissions.values()) {
                    if (p.info.group.equals(group)) {
                        infos.add(p.info);
                    }
                }
            }
        }
        return infos;
    }

    @Override
    public PermissionGroupInfo getPermissionGroupInfo(String name, int flags) {
        synchronized (mPackages) {
            VPackage.PermissionGroupComponent p = mPermissionGroups.get(name);
            if (p != null) {
                return new PermissionGroupInfo(p.info);
            }
        }
        return null;
    }

    @Override
    public List<PermissionGroupInfo> getAllPermissionGroups(int flags) {
        synchronized (mPackages) {
            final int N = mPermissionGroups.size();
            ArrayList<PermissionGroupInfo> out = new ArrayList<>(N);
            for (VPackage.PermissionGroupComponent pg : mPermissionGroups.values()) {
                out.add(new PermissionGroupInfo(pg.info));
            }
            return out;
        }
    }

    @Override
    public ProviderInfo resolveContentProvider(String name, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        final VPackage.ProviderComponent provider;
        synchronized (mProvidersByAuthority) {
            provider = mProvidersByAuthority.get(name);
        }
        if (provider != null && isEnabledLPr(provider.info, flags, userId)) {
            PackageSetting ps = (PackageSetting) provider.owner.mExtras;
            if (ps != null && (ps.is0State())) { // 4.0.2
                return null;
            }
            ProviderInfo providerInfo =
                    PackageParserEx.generateProviderInfo(provider, flags, ps.readUserState(userId), userId);
            if (providerInfo != null) {
                ComponentFixer.fixComponentInfo(getPackageSettingLocked(providerInfo.packageName), providerInfo, userId); // 4.2.1
                return providerInfo;
            }
        }
        return null;
    }

    @Override
    public ApplicationInfo getApplicationInfo(String packageName, int flags, int userId) {
        checkUserId(userId);
        flags = updateFlagsNought(flags);
        synchronized (mPackages) {
            VPackage p = mPackages.get(packageName);
            if (p != null) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return null;
                }
                return PackageParserEx.generateApplicationInfo(p, flags, ps.readUserState(userId),
                        userId);
            }
        }
        return null;
    }

    @Override
    public String[] getPackagesForUid(int uid) {
        int userId = VUserHandle.getUserId(uid);
        checkUserId(userId);
        synchronized (this) {
            List<String> pkgList = new ArrayList<>(2);
            for (VPackage p : mPackages.values()) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    continue;
                }
                if (VUserHandle.getUid(userId, ps.appId) == uid) { // lds
                    pkgList.add(p.packageName);
                }
            }
            if (pkgList.isEmpty()) {
                VLog.e(TAG, "getPackagesForUid return an empty result.");
                return PCore.get().getUnHookPackageManager().getPackagesForUid(uid); // 4.1.2
            }
            return pkgList.toArray(new String[0]);
        }
    }

    @Override
    public int getPackageUid(String packageName, int userId) {
        checkUserId(userId);
        synchronized (mPackages) {
            VPackage p = mPackages.get(packageName);
            if (p != null) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    return -1;
                }
                return VUserHandle.getUid(userId, ps.appId);
            }
            return -1;
        }
    }

    @Override
    public String getNameForUid(int uid) {
        int appId = VUserHandle.getAppId(uid);
        synchronized (mPackages) {
            for (VPackage p : mPackages.values()) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps != null && (ps.is0State())) { // 4.0.2
                    continue;
                }
                if (ps.appId == appId) {
                    return ps.packageName;
                }
            }
            return null;
        }
    }


    @Override
    public List<String> querySharedPackages(String packageName) {
        synchronized (mPackages) {
            VPackage p = mPackages.get(packageName);
            if (p == null || p.mSharedUserId == null) {
                // noinspection unchecked
                return Collections.EMPTY_LIST;
            }
            PackageSetting ps = (PackageSetting)p.mExtras;
            if (ps != null && (ps.is0State())) { // 4.0.2
                return Collections.EMPTY_LIST;
            }
            ArrayList<String> list = new ArrayList<>();
            for (VPackage one : mPackages.values()) {
                if (TextUtils.equals(one.mSharedUserId, p.mSharedUserId)) {
                    list.add(one.packageName);
                }
            }
            return list;
        }
    }

    @Override
    public IBinder getPackageInstaller() {
        return VPackageInstallerService.get();
    }

    @Override
    public boolean isVirtualAuthority(String authority) {
        synchronized (mProvidersByAuthority) {
            return mProvidersByAuthority.containsKey(authority);
        }
    }

    @Override
    public void setComponentEnabledSetting(ComponentName component, int newState, int flags, int userId) {
        if (component == null) {
            return;
        }
        checkUserId(userId);
        ComponentStateManager.user(userId).set(component, newState); // lds
    }

    @Override
    public int getComponentEnabledSetting(ComponentName component, int userId) {
        if (component == null) {
            return 0;
        }
        checkUserId(userId);
        synchronized (mPackages) {
            return ComponentStateManager.user(userId).get(component); // lds
        }
    }

    @Override
    public String getApkPath(String packageName, int arg2, int userId) { // 4.0.2
        checkUserId(userId);
        synchronized (mPackages) {
            VPackage v1_1 = this.mPackages.get(packageName);
            return v1_1 != null ? ((PackageSetting) v1_1.mExtras).getApkPath() : null;
        }
    }

    @Override
    public List<ReceiverInfo> getReceiverInfos(String packageName, String processName, int userId) { // 4.0.2
        List<ReceiverInfo> retList = new ArrayList();
        synchronized (mPackages) {
            VPackage vpkg = this.mPackages.get(packageName);
            if (vpkg == null) {
                return Collections.emptyList();
            }

            PackageSetting ps = (PackageSetting) vpkg.mExtras;
            if (ps != null && (ps.is0State())) {
                return Collections.emptyList();
            }

            for (Object v2_1 : vpkg.receivers) {
                VPackage.ActivityComponent v2_2 = (VPackage.ActivityComponent) v2_1;
                if (!this.isEnabledLPr(v2_2.info, 0, userId)) {
                    continue;
                }

                if (!v2_2.info.processName.equals(processName)) {
                    continue;
                }

                ArrayList v3 = new ArrayList();
                for (Object v5 : v2_2.intents) {
                    v3.add(((VPackage.ActivityIntentInfo) v5).filter);
                }

                retList.add(new ReceiverInfo(v2_2.info, v3));
            }

            return retList;
        }
    }

    @TargetApi(21)
    private List<String> getPathList(VPackage pkg) { // 4.1.2
        ArrayList<String> retList = new ArrayList();
        PackageSetting ps = (PackageSetting) pkg.mExtras;
        if (ps != null) {
            retList.add(ps.getPackagePath(ps.is32Bit));
        }

        String[] splitSourceDirs = pkg.applicationInfo.splitSourceDirs;
        if (!(splitSourceDirs == null || splitSourceDirs.length == 0)) {
            if (ps.is32Bit) {
                String[] dirs = ps.getSplitSourceDirs32(splitSourceDirs);
                if (!(dirs == null || dirs.length == 0)) {
                    Collections.addAll(retList, dirs);
                    return retList;
                }

                Collections.addAll(retList, splitSourceDirs);
                return retList;
            }

            Collections.addAll(retList, splitSourceDirs);
        }

        return retList;
    }

    @Override
    public List<SharedLibraryInfo> getSharedLibraryInfos(String packageName, int argInt1, int argInt2) { // 4.1.2
        ArrayList retList = new ArrayList();
        if (Build.VERSION.SDK_INT < 26) {
            return retList;
        }
        synchronized (mPackages) {
            for (VPackage vpkg : this.mPackages.values()) {
                if (vpkg.staticSharedLibName == null) {
                    continue;
                }

                if (vpkg.staticSharedLibVersion <= 0L) {
                    continue;
                }

                PackageSetting ps = (PackageSetting) vpkg.mExtras;
                if (ps == null) {
                    continue;
                }

                if (ps.appMode == 1) {
                    continue;
                }

                PackageInfo pif = generatePackageInfo(vpkg, ps, 0, 0);
                try {
                    SharedLibraryInfo sli = null;
                    if (Build.VERSION.SDK_INT >= 29) {
                        sli = (SharedLibraryInfo) mirror.android.content.pm.SharedLibraryInfo.ctor.
                                newInstance(new Object[]{null, vpkg.packageName, getPathList(vpkg), vpkg.packageName,
                                        pif.getLongVersionCode(), 2, new VersionedPackage(pif.packageName, pif.getLongVersionCode()), null, null});
                    } else if (Build.VERSION.SDK_INT >= 26) {
                        sli = (SharedLibraryInfo) SharedLibraryInfo26.ctor.newInstance(new Object[]{vpkg.packageName, pif.getLongVersionCode(),
                                2, new VersionedPackage(pif.packageName, pif.getLongVersionCode()), null});
                    }

                    if (sli == null) {
                        continue;
                    }

                    retList.add(sli);
                    continue;
                } catch (Exception v1_2) {
                }
            }
            VLog.e(TAG, "getSharedLibraryInfos " + Arrays.toString(retList.toArray()));
            return retList;
        }
    }

    void createNewUser(int userId, File userPath) {
        for (VPackage p : mPackages.values()) {
            PackageSetting setting = (PackageSetting) p.mExtras;
            setting.modifyUserState(userId);
        }
    }

    void cleanUpUser(int userId) {
        for (VPackage p : mPackages.values()) {
            PackageSetting ps = (PackageSetting) p.mExtras;
            ps.removeUser(userId);
        }
        //clear component states
        ComponentStateManager.user(userId).clearAll(); // lds
    }


    private PermissionInfo findPermission(String permission) {
        synchronized (mPackages) {
            for (VPackage pkg : mPackages.values()) {
                ArrayList<VPackage.PermissionComponent> permissions = pkg.permissions;
                if (permissions != null) {
                    for (VPackage.PermissionComponent component : permissions) {
                        if (component.info != null && TextUtils.equals(permission, component.info.name)) {
                            return component.info;
                        }
                    }
                }
            }
        }
        return null;
    }


    private boolean hasRequestedPermission(String permission, String packageName) {
        VPackage pkg;
        synchronized (mPackages) {
            pkg = mPackages.get(packageName);
        }
        if (pkg != null && pkg.requestedPermissions != null) {
            return pkg.requestedPermissions.contains(permission);
        }
        return false;
    }


    @Override
    public int checkPermission(boolean isExt, String permission, String pkgName, int userId) {
        if ("android.permission.INTERACT_ACROSS_USERS".equals(permission)
                || "android.permission.INTERACT_ACROSS_USERS_FULL".equals(permission)) {
            return PackageManager.PERMISSION_DENIED;
        }
        return checkUidPermission(isExt, permission, pkgName, 0); // 4.0.2
    }

    @Override
    public int checkSignatures(String pkg1, String pkg2) {
        if (TextUtils.equals(pkg1, pkg2)) {
            return PackageManager.SIGNATURE_MATCH;
        }
        PackageInfo pkgOne, pkgTwo;

        pkgOne = getPackageInfo(pkg1, PackageManager.GET_SIGNATURES, 0);
        pkgTwo = getPackageInfo(pkg2, PackageManager.GET_SIGNATURES, 0);

        if (pkgOne == null) {
            pkgOne = PCore.get().getOutsidePackageInfo(pkg1, PackageManager.GET_SIGNATURES);
        }
        if (pkgTwo == null) {
            pkgTwo = PCore.get().getOutsidePackageInfo(pkg2, PackageManager.GET_SIGNATURES);
            try {
                pkgTwo = PCore.get().getUnHookPackageManager().getPackageInfo(pkg2, PackageManager.GET_SIGNATURES);
            } catch (PackageManager.NameNotFoundException e) {
                return PackageManager.SIGNATURE_UNKNOWN_PACKAGE;
            }
        }
        return pkgOne == null || pkgTwo == null ? PackageManager.SIGNATURE_UNKNOWN_PACKAGE : SignaturesUtils.compareSignatures(pkgOne.signatures, pkgTwo.signatures);
    }

    public int checkUidPermission(boolean isExt, String permission, String appPkgName, int uid) { // 4.1.2
        if (SpecialComponentList.isAtPermissionList(permission) && !this.mHostRequestedPermissionSet.contains(permission) && !TextUtils.equals("com.facebook.katana", appPkgName)) {
            return 0;
        }

        if ((BuildCompat.isS()) && (TextUtils.equals("android.permission.READ_DEVICE_CONFIG", permission))) {
            return 0;
        }

        if (getPermissionInfo(permission, 0) != null) {
            return 0;
        }

        PermissionInfo info = null;
        try {
            info = PCore.get().getUnHookPackageManager().getPermissionInfo(permission, 0);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        if (info == null) {
            return 0;
        }
        if ((info.protectionLevel & 0x10) != 0) {
            boolean isGms = GmsSupport.getGApps().contains(appPkgName);
            if (isGms) {
                return 0;
            }
        }
        int ret = PCore.getPM().checkPermission(permission, StubManifest.getStubPackageName(isExt));
        if ((TextUtils.equals(appPkgName, "com.google.android.gms"))
                && ((TextUtils.equals(permission, "android.permission.READ_PHONE_STATE"))
                && !this.mHostRequestedPermissionSet.contains("android.permission.SEND_SMS") && (VActivityManagerService.get().topActivityIsLoging()))) {
            ret = -1;
        }
        return ret;
    }

    private final class ActivityIntentResolver extends IntentResolver<VPackage.ActivityIntentInfo, ResolveInfo> {
        // Keys are String (activity class name), values are Activity.
        private final HashMap<ComponentName, VPackage.ActivityComponent> mActivities = new HashMap<>();
        private int mFlags;

        public List<ResolveInfo> queryIntent(Intent intent, String resolvedType, boolean defaultOnly, int userId) {
            mFlags = defaultOnly ? PackageManager.MATCH_DEFAULT_ONLY : 0;
            return super.queryIntent(intent, resolvedType, defaultOnly, userId);
        }

        List<ResolveInfo> queryIntent(Intent intent, String resolvedType, int flags, int userId) {
            mFlags = flags;
            return super.queryIntent(intent, resolvedType, (flags & PackageManager.MATCH_DEFAULT_ONLY) != 0, userId);
        }

        List<ResolveInfo> queryIntentForPackage(Intent intent, String resolvedType, int flags,
                                                ArrayList<VPackage.ActivityComponent> packageActivities, int userId) {
            if (packageActivities == null) {
                return null;
            }
            mFlags = flags;
            final boolean defaultOnly = (flags & PackageManager.MATCH_DEFAULT_ONLY) != 0;
            final int N = packageActivities.size();
            ArrayList<VPackage.ActivityIntentInfo[]> listCut = new ArrayList<>(
                    N);

            ArrayList<VPackage.ActivityIntentInfo> intentFilters;
            for (int i = 0; i < N; ++i) {
                intentFilters = packageActivities.get(i).intents;
                if (intentFilters != null && intentFilters.size() > 0) {
                    VPackage.ActivityIntentInfo[] array = new VPackage.ActivityIntentInfo[intentFilters
                            .size()];
                    intentFilters.toArray(array);
                    listCut.add(array);
                }
            }
            return super.queryIntentFromList(intent, resolvedType, defaultOnly, listCut, userId);
        }

        public final void addActivity(VPackage.ActivityComponent a, String type) {
            mActivities.put(a.getComponentName(), a);
            final int NI = a.intents.size();
            for (int j = 0; j < NI; j++) {
                VPackage.ActivityIntentInfo intent = a.intents.get(j);
                if (intent.filter.getPriority() > 0 && "activity".equals(type)) {
                    intent.filter.setPriority(0);
                    Log.w(TAG, "Package " + a.info.applicationInfo.packageName + " has activity " + a.className
                            + " with priority > 0, forcing to 0");
                }
                addFilter(intent);
            }
        }

        public final void removeActivity(VPackage.ActivityComponent a, String type) {
            mActivities.remove(a.getComponentName());
            final int NI = a.intents.size();
            for (int j = 0; j < NI; j++) {
                VPackage.ActivityIntentInfo intent = a.intents.get(j);
                removeFilter(intent);
            }
        }

        @Override
        protected boolean allowFilterResult(VPackage.ActivityIntentInfo filter, List<ResolveInfo> dest) {
            ActivityInfo filterAi = filter.activity.info;
            for (int i = dest.size() - 1; i >= 0; i--) {
                ActivityInfo destAi = dest.get(i).activityInfo;
                if (ObjectsCompat.equals(destAi.name, filterAi.name) &&
                        ObjectsCompat.equals(destAi.packageName, filterAi.packageName)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        protected VPackage.ActivityIntentInfo[] newArray(int size) {
            return new VPackage.ActivityIntentInfo[size];
        }

        @Override
        protected boolean isFilterStopped(VPackage.ActivityIntentInfo filter) {
            return false;
        }

        @Override
        protected boolean isPackageForFilter(String packageName, VPackage.ActivityIntentInfo info) {
            return packageName.equals(info.activity.owner.packageName);
        }

        @Override
        protected ResolveInfo newResult(VPackage.ActivityIntentInfo info, int match, int userId) {
            final VPackage.ActivityComponent activity = info.activity;
            if (!isEnabledLPr(activity.info, mFlags, userId)) {
                return null;
            }
            PackageSetting ps = (PackageSetting) activity.owner.mExtras;
            ActivityInfo ai = PackageParserEx.generateActivityInfo(activity, mFlags, ps.readUserState(userId), userId);
            if (ai == null) {
                return null;
            }
            final ResolveInfo res = new ResolveInfo();
            res.activityInfo = ai;
            if ((mFlags & PackageManager.GET_RESOLVED_FILTER) != 0) {
                res.filter = info.filter;
            }
            res.priority = info.filter.getPriority();
            res.preferredOrder = activity.owner.mPreferredOrder;
            res.match = match;
            res.isDefault = info.hasDefault;
            res.labelRes = info.labelRes;
            res.nonLocalizedLabel = info.nonLocalizedLabel;
            res.icon = info.icon;
            return res;
        }

        @Override
        protected void sortResults(List<ResolveInfo> results) {
            Collections.sort(results, sResolvePrioritySorter);
        }

        @Override
        protected void dumpFilter(PrintWriter out, String prefix, VPackage.ActivityIntentInfo filter) {

        }

        @Override
        protected Object filterToLabel(VPackage.ActivityIntentInfo filter) {
            return filter.activity;
        }

        protected void dumpFilterLabel(PrintWriter out, String prefix, Object label, int count) {

        }
    }

    private final class ServiceIntentResolver extends IntentResolver<VPackage.ServiceIntentInfo, ResolveInfo> {
        // Keys are String (activity class name), values are Activity.
        private final HashMap<ComponentName, VPackage.ServiceComponent> mServices = new HashMap<>();
        private int mFlags;

        public List<ResolveInfo> queryIntent(Intent intent, String resolvedType, boolean defaultOnly, int userId) {
            mFlags = defaultOnly ? PackageManager.MATCH_DEFAULT_ONLY : 0;
            return super.queryIntent(intent, resolvedType, defaultOnly, userId);
        }

        public List<ResolveInfo> queryIntent(Intent intent, String resolvedType, int flags, int userId) {
            mFlags = flags;
            return super.queryIntent(intent, resolvedType, (flags & PackageManager.MATCH_DEFAULT_ONLY) != 0, userId);
        }

        public List<ResolveInfo> queryIntentForPackage(Intent intent, String resolvedType, int flags,
                                                       ArrayList<VPackage.ServiceComponent> packageServices,
                                                       int userId) {
            if (packageServices == null) {
                return null;
            }
            mFlags = flags;
            final boolean defaultOnly = (flags & PackageManager.MATCH_DEFAULT_ONLY) != 0;
            final int N = packageServices.size();
            ArrayList<VPackage.ServiceIntentInfo[]> listCut = new ArrayList<VPackage.ServiceIntentInfo[]>(N);

            ArrayList<VPackage.ServiceIntentInfo> intentFilters;
            for (int i = 0; i < N; ++i) {
                intentFilters = packageServices.get(i).intents;
                if (intentFilters != null && intentFilters.size() > 0) {
                    VPackage.ServiceIntentInfo[] array = new VPackage.ServiceIntentInfo[intentFilters.size()];
                    intentFilters.toArray(array);
                    listCut.add(array);
                }
            }
            return super.queryIntentFromList(intent, resolvedType, defaultOnly, listCut, userId);
        }

        public final void addService(VPackage.ServiceComponent s) {
            mServices.put(s.getComponentName(), s);
            final int NI = s.intents.size();
            int j;
            for (j = 0; j < NI; j++) {
                VPackage.ServiceIntentInfo intent = s.intents.get(j);
                addFilter(intent);
            }
        }

        public final void removeService(VPackage.ServiceComponent s) {
            mServices.remove(s.getComponentName());
            final int NI = s.intents.size();
            int j;
            for (j = 0; j < NI; j++) {
                VPackage.ServiceIntentInfo intent = s.intents.get(j);
                removeFilter(intent);
            }
        }

        @Override
        protected boolean allowFilterResult(VPackage.ServiceIntentInfo filter, List<ResolveInfo> dest) {
            ServiceInfo filterSi = filter.service.info;
            for (int i = dest.size() - 1; i >= 0; i--) {
                ServiceInfo destAi = dest.get(i).serviceInfo;
                if (ObjectsCompat.equals(destAi.name, filterSi.name)
                        && ObjectsCompat.equals(destAi.packageName, filterSi.packageName)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        protected VPackage.ServiceIntentInfo[] newArray(int size) {
            return new VPackage.ServiceIntentInfo[size];
        }

        @Override
        protected boolean isFilterStopped(VPackage.ServiceIntentInfo filter) {
            return false;
        }

        @Override
        protected boolean isPackageForFilter(String packageName, VPackage.ServiceIntentInfo info) {
            return packageName.equals(info.service.owner.packageName);
        }

        @Override
        protected ResolveInfo newResult(VPackage.ServiceIntentInfo filter, int match, int userId) {
            final VPackage.ServiceComponent service = filter.service;
            if (!isEnabledLPr(service.info, mFlags, userId)) {
                return null;
            }
            PackageSetting ps = (PackageSetting) service.owner.mExtras;
            ServiceInfo si = PackageParserEx.generateServiceInfo(service, mFlags, ps.readUserState(userId), userId);
            if (si == null) {
                return null;
            }
            final ResolveInfo res = new ResolveInfo();
            res.serviceInfo = si;
            if ((mFlags & PackageManager.GET_RESOLVED_FILTER) != 0) {
                res.filter = filter.filter;
            }
            res.priority = filter.filter.getPriority();
            res.preferredOrder = service.owner.mPreferredOrder;
            res.match = match;
            res.isDefault = filter.hasDefault;
            res.labelRes = filter.labelRes;
            res.nonLocalizedLabel = filter.nonLocalizedLabel;
            res.icon = filter.icon;
            return res;
        }

        @Override
        protected void sortResults(List<ResolveInfo> results) {
            Collections.sort(results, sResolvePrioritySorter);
        }

        @Override
        protected void dumpFilter(PrintWriter out, String prefix, VPackage.ServiceIntentInfo filter) {

        }

        @Override
        protected Object filterToLabel(VPackage.ServiceIntentInfo filter) {
            return filter.service;
        }

        protected void dumpFilterLabel(PrintWriter out, String prefix, Object label, int count) {

        }
    }

}
