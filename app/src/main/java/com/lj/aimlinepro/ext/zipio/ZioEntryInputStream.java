package com.lj.aimlinepro.ext.zipio;

import com.lj.aimlinepro.utils.APMLog;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;

public class ZioEntryInputStream extends InputStream {
    private static final String TAG = "ZioEntryInputStream";
    RandomAccessFile raf;
    int size;
    int offset;
    boolean returnDummyByte = false;
    OutputStream monitor = null;

    public ZioEntryInputStream(ZioEntry entry) throws IOException {
        offset = 0;
        size = entry.getCompressedSize();
        raf = entry.getZipInput().in;
        long dpos = entry.getDataPosition();
        if (dpos >= 0) {
            APMLog.i(TAG, String.format("Seeking to %d", entry.getDataPosition()));
            raf.seek(entry.getDataPosition());
        } else {
            // seeks to, then reads, the local header, causing the
            // file pointer to be positioned at the start of the data.
            entry.readLocalHeader();
        }
    }

    public void setReturnDummyByte(boolean returnExtraByte) {
        returnDummyByte = returnExtraByte;
    }

    public void setMonitorStream(OutputStream monitorStream) {
        monitor = monitorStream;
    }

    @Override
    public void close() throws IOException {
    }

    @Override
    public boolean markSupported() {
        return false;
    }

    @Override
    public int available() throws IOException {
        int available = size - offset;
        APMLog.i(TAG, String.format("Available = %d", available));
        if (available == 0 && returnDummyByte) return 1;
        else return available;
    }

    @Override
    public int read() throws IOException {
        if ((size - offset) == 0) {
            if (returnDummyByte) {
                returnDummyByte = false;
                return 0;
            } else return -1;
        }
        int b = raf.read();
        if (b >= 0) {
            if (monitor != null) monitor.write(b);
            APMLog.i(TAG, "Read 1 byte");
            offset += 1;
        } else APMLog.i(TAG, "Read 0 bytes");
        return b;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        return readBytes(b, off, len);
    }

    private int readBytes(byte[] b, int off, int len) throws IOException {
        if ((size - offset) == 0) {
            if (returnDummyByte) {
                returnDummyByte = false;
                b[off] = 0;
                return 1;
            } else return -1;
        }
        int numToRead = Math.min(len, available());
        int numRead = raf.read(b, off, numToRead);
        if (numRead > 0) {
            if (monitor != null) monitor.write(b, off, numRead);
            offset += numRead;
        }
        APMLog.i(TAG, String.format("Read %d bytes for read(b,%d,%d)", numRead, off, len));
        return numRead;
    }

    @Override
    public int read(byte[] b) throws IOException {
        return readBytes(b, 0, b.length);
    }

    @Override
    public long skip(long n) throws IOException {
        long numToSkip = Math.min(n, available());
        raf.seek(raf.getFilePointer() + numToSkip);
        APMLog.i(TAG, String.format("Skipped %d bytes", numToSkip));
        return numToSkip;
    }
}


