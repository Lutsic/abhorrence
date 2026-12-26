package com.abhorrence.core.asm;

public final class NativeBridge {

    static {
        String path = System.getProperty("abhorrence.native.path");

        if (path == null) {
            throw new IllegalStateException(
                    "Native library path is not specified"
            );
        }

        System.load(path);
    }

    public static native int add(int a, int b);
}