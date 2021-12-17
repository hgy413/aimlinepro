package com.aimline.pro.helper.utils;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.os.Build;
import android.os.Bundle;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.stub.ShadowPendingActivity;
import com.aimline.pro.client.stub.ShadowPendingReceiver;
import com.aimline.pro.client.stub.ShadowPendingService;
import com.aimline.pro.helper.compat.ActivityManagerCompat;
import com.aimline.pro.helper.compat.IntentCompat;
import com.aimline.pro.helper.compat.ObjectsCompat;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.remote.BroadcastIntentData;

import java.util.Set;

import static android.content.pm.ActivityInfo.LAUNCH_SINGLE_INSTANCE;
import static com.aimline.pro.client.env.SpecialComponentList.protectAction;

/**
 *
 */
public class ComponentUtils {

    public static String getTaskAffinity(ActivityInfo info) {
        if (info.launchMode == LAUNCH_SINGLE_INSTANCE) {
            return "-SingleInstance-" + info.packageName + "/" + info.name;
        } else if (info.taskAffinity == null && info.applicationInfo.taskAffinity == null) {
            return info.packageName;
        } else if (info.taskAffinity != null) {
            return info.taskAffinity;
        }
        return info.applicationInfo.taskAffinity;
    }

    public static boolean intentFilterEquals(Intent a, Intent b) {
        if (a != null && b != null) {
            if (!ObjectsCompat.equals(a.getAction(), b.getAction())) {
                return false;
            }
            if (!ObjectsCompat.equals(a.getData(), b.getData())) {
                return false;
            }
            if (!ObjectsCompat.equals(a.getType(), b.getType())) {
                return false;
            }
            Object pkgA = a.getPackage();
            if (pkgA == null && a.getComponent() != null) {
                pkgA = a.getComponent().getPackageName();
            }
            String pkgB = b.getPackage();
            if (pkgB == null && b.getComponent() != null) {
                pkgB = b.getComponent().getPackageName();
            }
            if (!ObjectsCompat.equals(pkgA, pkgB)) {
                return false;
            }
            if (!ObjectsCompat.equals(a.getComponent(), b.getComponent())) {
                return false;
            }
            if (!ObjectsCompat.equals(a.getCategories(), b.getCategories())) {
                return false;
            }
        }
        return true;
    }

    public static String getProcessName(ComponentInfo componentInfo) {
        String processName = componentInfo.processName;
        if (processName == null) {
            processName = componentInfo.packageName;
            componentInfo.processName = processName;
        }
        return processName;
    }

    public static boolean isSameComponent(ComponentInfo first, ComponentInfo second) {

        if (first != null && second != null) {
            String pkg1 = first.packageName + "";
            String pkg2 = second.packageName + "";
            String name1 = first.name + "";
            String name2 = second.name + "";
            return pkg1.equals(pkg2) && name1.equals(name2);
        }
        return false;
    }

    public static ComponentName toComponentName(ComponentInfo componentInfo) { // 4.0.2
        return new ComponentName(componentInfo.packageName, componentInfo.name);
    }

    public static boolean isSystemApp(ApplicationInfo applicationInfo) { 
        if (applicationInfo == null) {
            return false;
        }
        if (GmsSupport.isGoogleAppOrService(applicationInfo.packageName)) {
            return false;
        } else if (SpecialComponentList.isSpecSystemPackage(applicationInfo.packageName)) {
            return true;
        }
        return (applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0; // lds
    }

    public static String getComponentAction(ActivityInfo info) {
        return getComponentAction(info.packageName, info.name);
    }

    public static String getComponentAction(ComponentName component) {
        return getComponentAction(component.getPackageName(), component.getClassName());
    }

    public static String getComponentAction(String packageName, String name) {
        return String.format("_VA_%s_%s", packageName, name);
    }

    public static Intent proxyBroadcastIntent(Intent intent, int userId) {
        Intent newIntent = new Intent();
        newIntent.setDataAndType(intent.getData(), intent.getType());
        Set<String> categories = intent.getCategories();
        if (categories != null) {
            for (String category : categories) {
                newIntent.addCategory(category);
            }
        }
        ComponentName component = intent.getComponent();
        String targetPackage = intent.getPackage();
        // for static Receiver
        if (component != null) {
            String componentAction = getComponentAction(component);
            newIntent.setAction(componentAction);
            if (targetPackage == null) {
                targetPackage = component.getPackageName();
            }
        } else {
            newIntent.setAction(protectAction(intent.getAction()));
        }
        BroadcastIntentData data = new BroadcastIntentData(userId, intent, targetPackage);
        newIntent.putExtra("_MS_|_data_", data);
        newIntent.setFlags(intent.getFlags()); // 4.1.2
        return newIntent;
    }

    public static Intent redirectIntentSender(int type, String creator, Intent intent) {
        if (type == ActivityManagerCompat.INTENT_SENDER_ACTIVITY_RESULT) {
            return null;
        }
        Intent newIntent = new Intent();
        newIntent.setSourceBounds(intent.getSourceBounds());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            newIntent.setClipData(intent.getClipData());
        }
        newIntent.addFlags(intent.getFlags() & IntentCompat.IMMUTABLE_FLAGS);
        String originType = newIntent.getType();
        ComponentName component = newIntent.getComponent();
        String newType = originType != null ? originType + ":" + creator : creator;
        if (component != null) {
            newType = newType + ":" + component.flattenToString();
        }
        newIntent.setDataAndType(newIntent.getData(), newType);
        newIntent.setAction(intent.getAction()); //修复whatsapp通知栏标记为已读不响应问题

        String packageName32bit = PCore.getConfig().getHostPackageName();
        switch (type) {
            case ActivityManagerCompat.INTENT_SENDER_ACTIVITY: {
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                newIntent.setClassName(packageName32bit, ShadowPendingActivity.class.getName());
                break;
            }
            case ActivityManagerCompat.INTENT_SENDER_SERVICE: {
                newIntent.setClassName(packageName32bit, ShadowPendingService.class.getName());
                break;
            }
            case ActivityManagerCompat.INTENT_SENDER_BROADCAST: {
                newIntent.setClassName(packageName32bit, ShadowPendingReceiver.class.getName());
                break;
            }
            default:
                return null;
        }
        Intent selector = new Intent();
        selector.putExtra("_VA_|_intent_", intent);
        selector.putExtra("_VA_|_userId_", VUserHandle.myUserId());
        newIntent.setSelector(selector);
        return newIntent;
    }

    public static Bundle getBundleExtras(Intent intent) {
        Bundle bundle = intent == null ? null : intent.getExtras();
        if (bundle != null) {
            try {
                bundle.size();
            } catch (Throwable e) {
                //
            }
        }
        return bundle;
    }

    // todo ludashi del
//    public static Intent processOutsideIntent(int userId, boolean is32bit, Intent intent) {
//        Uri data = intent.getData();
//        if (data != null) {
//            intent.setDataAndType(processOutsideUri(userId, is32bit, data), intent.getType());
//        }
//        if (Build.VERSION.SDK_INT >= 16 && intent.getClipData() != null) {
//            ClipData clipData = intent.getClipData();
//            if (clipData.getItemCount() >= 0) {
//                ClipData.Item item = clipData.getItemAt(0);
//                Uri uri = item.getUri();
//                if (uri != null) {
//                    Uri processedUri = processOutsideUri(userId, is32bit, uri);
//                    if (processedUri != uri) {
//                        ClipData processedClipData = new ClipData(clipData.getDescription(), new ClipData.Item(item.getText(), item.getHtmlText(), item.getIntent(), processedUri));
//                        for (int i = 1; i < clipData.getItemCount(); i++) {
//                            ClipData.Item processedItem = clipData.getItemAt(i);
//                            uri = processedItem.getUri();
//                            if (uri != null) {
//                                uri = processOutsideUri(userId, is32bit, uri);
//                            }
//                            processedClipData.addItem(new ClipData.Item(processedItem.getText(), processedItem.getHtmlText(), processedItem.getIntent(), uri));
//                        }
//                        intent.setClipData(processedClipData);
//                    }
//                }
//            }
//        }
//        if (intent.hasExtra("output")) {
//            Object output = intent.getParcelableExtra("output");
//            if (output instanceof Uri) {
//                intent.putExtra("output", processOutsideUri(userId, is32bit, (Uri) output));
//            } else if (output instanceof ArrayList) {
//                ArrayList list = (ArrayList) output;
//                ArrayList<Uri> newList = new ArrayList<>();
//                for (Object o : list) {
//                    if (!(o instanceof Uri)) {
//                        break;
//                    }
//                    newList.add(processOutsideUri(userId, is32bit, (Uri) o));
//                }
//                if (!newList.isEmpty()) {
//                    intent.putExtra("output", newList);
//                }
//            }
//        }
//        if (intent.hasExtra(Intent.EXTRA_STREAM)) {
//            Object output = intent.getParcelableExtra(Intent.EXTRA_STREAM);
//            if (output instanceof Uri) {
//                intent.putExtra(Intent.EXTRA_STREAM, processOutsideUri(userId, is32bit, (Uri) output));
//            } else if (output instanceof ArrayList) {
//                ArrayList list = (ArrayList) output;
//                ArrayList<Uri> newList = new ArrayList<>();
//                for (Object o : list) {
//                    if (!(o instanceof Uri)) {
//                        break;
//                    }
//                    newList.add(processOutsideUri(userId, is32bit, (Uri) o));
//                }
//                if (!newList.isEmpty()) {
//                    intent.putExtra(Intent.EXTRA_STREAM, newList);
//                }
//            }
//        }
//        return intent;
//    }
//
//    private static Uri processOutsideUri(int userId, boolean is32bit, Uri uri) {
//        if (TextUtils.equals(uri.getScheme(), "file")) {
//            return Uri.fromFile(new File(NativeEngine.resverseRedirectedPath(uri.getPath())));
//        }
//        if (!TextUtils.equals(uri.getScheme(), "content")) {
//            return uri;
//        }
//        String authority = uri.getAuthority();
//        if (authority == null) {
//            return uri;
//        }
//        ProviderInfo info = VirtualCore.get().getUnHookPackageManager().resolveContentProvider(authority, 0);
//        if (info == null) {
//            return uri;
//        }
//        uri = ContentProviderProxy.buildProxyUri(userId, is32bit, authority, uri);
//        return uri;
//    }
}
