package com.aimassist.pro.client.badger;

import android.content.Intent;

import com.aimassist.pro.remote.BadgerInfo;

/**
 *
 */
public interface IBadger {

    String getAction();

    BadgerInfo handleBadger(Intent intent);

}
