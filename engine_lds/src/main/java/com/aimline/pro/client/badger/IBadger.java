package com.aimline.pro.client.badger;

import android.content.Intent;

import com.aimline.pro.remote.BadgerInfo;

/**
 * @author Lody
 */
public interface IBadger {

    String getAction();

    BadgerInfo handleBadger(Intent intent);

}
