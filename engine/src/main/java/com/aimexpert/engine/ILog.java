package com.aimexpert.engine;

public interface ILog {
    void i(String tag, String msg, Object... format);

    void d(String tag, String msg, Object... format);

    void w(String tag, String msg, Object... format);

    void e(String tag, String msg, Object... format);

    void v(String tag, String msg, Object... format);
}
