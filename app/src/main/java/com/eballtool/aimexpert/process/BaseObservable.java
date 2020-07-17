package com.eballtool.aimexpert.process;

import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BaseObservable {

    public boolean isCanRun = false;
    public List<SoftReference<BaseObservableCallback>> callbackList = new ArrayList();
    public List<String> keyList = new ArrayList();
    public List<SoftReference<BaseObservableCallback>> callbackEmptyList;

    public interface BaseObservableCallback {
        String getKey();
        void run(BaseObservable observable, String key, Object value);
    }

    public synchronized void setNotCanRun() {
        isCanRun = false;
    }

    public synchronized void setCanRun() {
        isCanRun = true;
    }

    public synchronized boolean isCanRun() {
        return isCanRun;
    }

    public synchronized void registerCallBack(BaseObservableCallback callback) {
        if (null != callback) {
            String key = callback.getKey();
            if (keyList.contains(key)) { // 已存在就移除
                int index = keyList.indexOf(key);
                if (-1 != index) {
                    callbackList.remove(index);
                }
                keyList.remove(index);
            }

            keyList.add(key);
            callbackList.add(new SoftReference<>(callback));
        }
    }

    public void runCallback(String key, Object value) {
        if (null == callbackEmptyList) {
            callbackEmptyList = new ArrayList<>();
        }

        synchronized (this) {
            if (!isCanRun()) {
                return;
            }
            Object[] array = callbackList.toArray();
            setNotCanRun();
            callbackEmptyList.clear();
            for(int i = array.length - 1; i >= 0; --i) {
                SoftReference sf = (SoftReference)array[i];
                BaseObservableCallback callback = (BaseObservableCallback)sf.get();
                if (callback == null) {
                    callbackEmptyList.add(sf);
                } else {
                    callback.run(this, key, value); // 所有注册的callbacek都会调用这个函数
                }
            }
            callbackList.removeAll(callbackEmptyList); // 移除所有的空callback
            keyList.clear();
        }

        // 重新同步keyList
        synchronized (this) {
            Iterator iter = callbackList.iterator();
            while(iter.hasNext()) {
                Object obj = iter.next();
                BaseObservableCallback callback = (BaseObservableCallback)((SoftReference)obj).get();
                if(callback == null) {
                    iter.remove();
                    continue;
                }
                keyList.add(callback.getKey());
            }
        }
    }
}
