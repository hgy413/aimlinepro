package com.lody.virtual.client;

import android.content.Context;
import android.text.TextUtils;

import com.lody.virtual.client.core.VirtualCore;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;

// lds
public class NativeHook {
    private static final String DATA_PATH = "Android/data";
    private static final String OBB_PATH = "Android/obb";
    private static final String MEDIA_PATH = "Android/media";

    private static HashSet<String> mPathSet;

    static {
        mPathSet = new HashSet<>();
        mPathSet.add(DATA_PATH);
        mPathSet.add(OBB_PATH);
        mPathSet.add(MEDIA_PATH);
    }

    public static void init(Context context, int userId, String packageName) {
        String absolutePath;
        int indexOf;
        File[] externalCacheDirs = context.getExternalCacheDirs();
        if (!(externalCacheDirs == null || externalCacheDirs.length == 0)) {
            String hostPkg = VirtualCore.get().getHostPkg();
            HashSet hashSet = new HashSet();
            HashMap hashMap = new HashMap();
            String str2 = hostPkg + File.separator + "virtual" + File.separator + userId + File.separator;
            ArrayList<File> arrayList = new ArrayList();
            for (File file : externalCacheDirs) {
                if (file != null && (indexOf = (absolutePath = file.getAbsolutePath()).indexOf("/Android/data")) > 0) {
                    File file2 = new File(absolutePath.substring(0, indexOf));
                    if (file2.exists()) {
                        arrayList.add(file2);
                    }
                }
            }
            File file3 = new File("/sdcard/Android/data");
            if (file3.exists() && file3.isDirectory()) {
                arrayList.add(new File("/sdcard"));
            }
            for (File file4 : arrayList) {
                Iterator<String> it = mPathSet.iterator();
                while (it.hasNext()) {
                    String next = it.next();
                    String absolutePath2 = new File(file4, next).getAbsolutePath();
                    String str3 = absolutePath2 + File.separator + packageName + File.separator;
                    String str4 = absolutePath2 + File.separator + str2 + packageName + File.separator;
                    if (TextUtils.equals(next, OBB_PATH)) {
                        hashSet.add(str3);
                    } else {
                        new File(str4).mkdirs();
                        hashSet.add(str4);
                        hashMap.put(str3, str4);
                    }
                }
            }
            whitelist((HashSet<String>) hashSet, (String) null, false);
            redirectDirectory((HashMap<String, String>) hashMap, (String) null, false);
        }
    }

    private static void whitelist(HashSet<String> hashSet, String str, boolean z) {
        if (hashSet != null) {
            Iterator<String> it = hashSet.iterator();
            while (it.hasNext()) {
                NativeEngine.whitelist(it.next());
            }
        }
    }

    private static void redirectDirectory(HashMap<String, String> hashMap, String str, boolean z) {
        if (hashMap != null) {
            for (Map.Entry<String, String> entry : hashMap.entrySet()) {
                NativeEngine.redirectDirectory(entry.getKey(), entry.getValue());
            }
        }
    }
}
