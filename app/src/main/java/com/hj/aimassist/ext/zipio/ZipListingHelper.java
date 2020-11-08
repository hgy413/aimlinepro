package com.hj.aimassist.ext.zipio;

import com.hj.aimassist.utils.AAMLog;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ZipListingHelper {

    static DateFormat dateFormat = new SimpleDateFormat("MM-dd-yy HH:mm");

    public static void listHeader(String tag) {
        AAMLog.i(tag, " Length   Method    Size  Ratio   Date   Time   CRC-32    Name");
        AAMLog.i(tag, "--------  ------  ------- -----   ----   ----   ------    ----");

    }

    public static void listEntry(String tag, ZioEntry entry) {
        int ratio = 0;
        if (entry.getSize() > 0) {
            ratio = (100 * (entry.getSize() - entry.getCompressedSize())) / entry.getSize();
        }
        AAMLog.i(tag, String.format(Locale.ENGLISH, "%8d  %6s %8d %4d%% %s  %08x  %s",
                entry.getSize(),
                entry.getCompression() == 0 ? "Stored" : "Defl:N",
                entry.getCompressedSize(),
                ratio,
                dateFormat.format(new Date(entry.getTime())),
                entry.getCrc32(),
                entry.getName()));
    }
}


