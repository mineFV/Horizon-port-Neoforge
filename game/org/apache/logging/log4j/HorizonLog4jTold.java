package org.apache.logging.log4j;

import org.apache.logging.log4j.util.Supplier;

/** Not log4j's: what each of these gives (Logger). */
final class HorizonLog4jTold {
    private HorizonLog4jTold() {}

    static Object[] of(Supplier<?>... params) {
        Object[] all = new Object[params.length];
        for (int i = 0; i < all.length; i++) all[i] = params[i] == null ? null : params[i].get();
        return all;
    }
}
