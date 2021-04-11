package com.lj.aimlinepro.cmd;

public class SimpleCmdInvoker implements CmdInvoker {
    // 有参数，有返回
    @Override
    public Object invoke(Object... args) {
        invokeEmptyReturn(args);
        invokeOnly();
        return invokeEmptyArgs();
    }

    // 有参数，无返回
    public void invokeEmptyReturn(Object... args) {
    }

    // 无参数，有返回
    public Object invokeEmptyArgs() {
        return null;
    }

    // 无参数，无返回
    public void invokeOnly() {
    }
}
