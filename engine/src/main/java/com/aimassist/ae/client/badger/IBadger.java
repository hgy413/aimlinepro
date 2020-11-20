package com.aimassist.ae.client.badger;

import android.content.Intent;

import com.aimassist.ae.remote.BadgerInfo;

/**
 *
 */
public interface IBadger {

    String getAction();

    BadgerInfo handleBadger(Intent intent);

}
