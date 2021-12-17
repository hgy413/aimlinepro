package com.aimline.pro.client.r;

import android.os.Looper;
import android.os.Message;
import android.os.MessageQueue;
import android.text.TextUtils;

import com.aimline.pro.helper.compat.BuildCompat;

import java.util.List;

import mirror.android.app.servertransaction.ClientTransaction;
import mirror.android.app.servertransaction.TopResumedActivityChangeItem;

public class Facebook { // 4.1.2
    public static void FixMessages(String packageName) {
        if (Looper.getMainLooper() != Looper.myLooper()) {
            return;
        }

        if ((BuildCompat.isS()) && (TextUtils.equals("com.facebook.orca", packageName))) {
            try {
                MessageQueue myQueue = Looper.myQueue();
                MessageQueue.class.getDeclaredField("mMessages").setAccessible(true);
                Message messages = (Message) MessageQueue.class.getDeclaredField("mMessages").get(myQueue);
                if (messages != null && messages.obj != null) {
                    List<Object> v0_1 = ClientTransaction.mActivityCallbacks.get(messages.obj);
                    if (v0_1 != null && !v0_1.isEmpty() && v0_1.get(0).getClass() == TopResumedActivityChangeItem.TYPE) {
                        MessageQueue.class.getDeclaredMethod("next").setAccessible(true);
                        MessageQueue.class.getDeclaredMethod("next").invoke(myQueue);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
