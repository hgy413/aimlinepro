package com.lj.aimlinepro.ext.zipio;

import com.lj.aimlinepro.utils.APMLog;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ZipListingHelper {

    static DateFormat dateFormat = new SimpleDateFormat("MM-dd-yy HH:mm");

    public static void listHeader(String tag) {
        APMLog.i(tag, " Length   Method    Size  Ratio   Date   Time   CRC-32    Name");
        APMLog.i(tag, "--------  ------  ------- -----   ----   ----   ------    ----");

    }

    public static void listEntry(String tag, ZioEntry entry) {
        int ratio = 0;
        if (entry.getSize() > 0) {
            ratio = (100 * (entry.getSize() - entry.getCompressedSize())) / entry.getSize();
        }
        APMLog.i(tag, String.format(Locale.ENGLISH, "%8d  %6s %8d %4d%% %s  %08x  %s",
                entry.getSize(),
                entry.getCompression() == 0 ? "Stored" : "Defl:N",
                entry.getCompressedSize(),
                ratio,
                dateFormat.format(new Date(entry.getTime())),
                entry.getCrc32(),
                entry.getName()));
    }
}


