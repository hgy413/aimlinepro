package mirror.android.os.storage;

import mirror.RefClass;
import mirror.RefStaticObject;

// 4.0.2
public class StorageManager {
    public static Class<?> TYPE = RefClass.load(StorageManager.class, android.os.storage.StorageManager.class);

    public static RefStaticObject<Object> sStorageManager;

    public static void sStorageManager(Object arg1) {
        if (sStorageManager != null) {
            sStorageManager.set(arg1);
        }
    }
}
