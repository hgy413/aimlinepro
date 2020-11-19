package com.aimexpert.engine.client.badger;

import android.content.Intent;

import com.aimexpert.engine.remote.BadgerInfo;

/**
 *
 */
public interface IBadger {

    String getAction();

    BadgerInfo handleBadger(Intent intent);

}
