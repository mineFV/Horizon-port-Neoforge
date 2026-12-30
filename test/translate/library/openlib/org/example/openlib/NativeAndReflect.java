package org.example.openlib;

import java.lang.reflect.Proxy;

/** Open library classes containing a native method and reflection the model doesn't have. */
public final class NativeAndReflect {
    private NativeAndReflect() {}

    public static native int nativeSecret(int x);

    public static int maybeNative(boolean runNative, int x) {
        if (runNative) return nativeSecret(x);
        return x * 2 + 1;
    }

    public static Object makeProxy() {
        return Proxy.newProxyInstance(
                null,
                new Class<?>[] {OpenContract.class},
                (proxy, method, args) -> 0);
    }

    public static int maybeReflect(boolean runReflect, int x) {
        if (runReflect) return makeProxy().hashCode();
        return x + 100;
    }
}
