/* Copyright (c) 2026 Matthias Bläsing, All Rights Reserved
 *
 * The contents of this file is dual-licensed under 2
 * alternative Open Source/Free licenses: LGPL 2.1 or later and
 * Apache License 2.0. (starting with JNA version 4.0.0).
 *
 * You can freely decide which license you want to apply to
 * the project.
 *
 * You may obtain a copy of the LGPL License at:
 *
 * http://www.gnu.org/licenses/licenses.html
 *
 * A copy is also included in the downloadable source code package
 * containing JNA, in file "LGPL2.1".
 *
 * You may obtain a copy of the Apache License at:
 *
 * http://www.apache.org/licenses/
 *
 * A copy is also included in the downloadable source code package
 * containing JNA, in file "AL2.0".
 */

package com.sun.jna;

import com.sun.jna.Structure.FieldOrder;
import java.lang.reflect.Method;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;

/**
 * See testSizeOfStructureByValueIsConstant for an explanation
 */
public class StructureByValueInner implements Callable<long[]> {

    private static TestLibrary lib = Native.load("testlib", TestLibrary.class);

    /**
     * Prepare ten parallal calls that all use the {@link ByValue128} structure.
     * The calls are irrelevant. Relevant is the side effect of the determined
     * structure size.
     *
     * @return array of sizes for the ByValue128 structure
     * @throws Exception
     */
    @Override
    public long[] call() throws Exception {
        CountDownLatch cdl = new CountDownLatch(1);
        T[] test = new T[10];
        long[] result = new long[test.length];
        for(int i = 0; i < test.length; i++) {
            test[i] = new T(cdl);
            test[i].start();
        }

        cdl.countDown();

        for(int i = 0; i < test.length; i++) {
            test[i].join();
            result[i] = test[i].size;
        }

        return result;
    }

    public interface TestLibrary extends Library {
        long testStructureByValueArgument128(ByValue128 arg);
    }

    @FieldOrder({"data", "data1"})
    public static class ByValue128 extends Structure implements Structure.ByValue {
        public long data, data1;
    }

    public static class T extends Thread {

        private final CountDownLatch cdl;
        public volatile long size = 0;

        public T(CountDownLatch cdl) {
            this.cdl = cdl;
        }

        @Override
        public void run() {
            try {
                ByValue128 targetStructure  = new ByValue128();
                cdl.await();
                lib.testStructureByValueArgument128(targetStructure);
                size = ffiSize(targetStructure);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Test hook only: JNA's native ffi_type for a Structure class (size_t size @0, short alignment @8).
        private static long ffiSize(Structure s) throws Exception {
            Method m = Structure.class.getDeclaredMethod("getTypeInfo");
            m.setAccessible(true);
            if (Native.SIZE_T_SIZE == 8) {
                return ((Pointer) m.invoke(s)).getLong(0);
            } else if (Native.SIZE_T_SIZE == 4) {
                return ((Pointer) m.invoke(s)).getInt(0);
            } else {
                throw new IllegalStateException("Unexpected SIZE_T size: " + Native.SIZE_T_SIZE);
            }
        }
    }
}
