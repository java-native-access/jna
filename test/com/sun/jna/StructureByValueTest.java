/* Copyright (c) 2007 Timothy Wall, All Rights Reserved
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

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;

import junit.framework.TestCase;

import static com.sun.jna.Paths.BUILDDIR;

/** General structure by value functionality tests. */
public class StructureByValueTest extends TestCase {

    public static void main(java.lang.String[] argList) {
        junit.textui.TestRunner.run(StructureByValueTest.class);
    }

    public static class TestNativeMappedInStructure extends Structure {
        public static class ByValue extends TestNativeMappedInStructure implements Structure.ByValue { }
        public static final List<String> FIELDS = createFieldsOrder("field");
        public NativeLong field;
        @Override
        protected List<String> getFieldOrder() {
            return FIELDS;
        }
    }

    @Structure.FieldOrder({"t1", "t2", "t3"})
    public static class DemoStructureDifferentArrayLengths extends Structure {

        public static class ByValue extends DemoStructureDifferentArrayLengths implements Structure.ByValue {
        }
        public double t1[] = new double[3];
        public double t2[] = new double[4];
        public double t3[] = new double[5];
    }

    public void testNativeMappedInByValue() {
        new TestNativeMappedInStructure.ByValue();
    }

    public interface TestLibrary extends Library {
        byte testStructureByValueArgument8(ByValue8 arg);
        short testStructureByValueArgument16(ByValue16 arg);
        int testStructureByValueArgument32(ByValue32 arg);
        long testStructureByValueArgument64(ByValue64 arg);
        long testStructureByValueArgument128(ByValue128 arg);
        long testManyStructureByValueArguments192(ByValue192 a1, ByValue192 a2, ByValue192 a3, ByValue192 a4,
                                                  ByValue192 a5, ByValue192 a6, ByValue192 a7, ByValue192 a8,
                                                  ByValue192 a9, ByValue192 a10, ByValue192 a11, ByValue192 a12);
        int testStructureByValueArgument160AfterInts(int i1, int i2, int i3, int i4, int i5, int i6,
                                                     int i7, int i8, int i9, ByValue160 arg, int i10);
        DemoStructureDifferentArrayLengths.ByValue returnLastElementOfComponentsDSDAL(DemoStructureDifferentArrayLengths.ByValue ts, int debug);
    }

    TestLibrary lib;

    @Override
    protected void setUp() {
        lib = Native.load("testlib", TestLibrary.class);
    }

    @Override
    protected void tearDown() {
        lib = null;
    }

    public static abstract class ByValueStruct extends Structure implements Structure.ByValue { }
    public static class ByValue8 extends ByValueStruct {
        public static final List<String> FIELDS = createFieldsOrder("data");
        public byte data;
        @Override
        protected List<String> getFieldOrder() {
            return FIELDS;
        }
    }
    public static class ByValue16 extends ByValueStruct {
        public static final List<String> FIELDS = createFieldsOrder("data");
        public short data;
        @Override
        protected List<String> getFieldOrder() {
            return FIELDS;
        }
    }
    public static class ByValue32 extends ByValueStruct {
        public static final List<String> FIELDS = createFieldsOrder("data");
        public int data;
        @Override
        protected List<String> getFieldOrder() {
            return FIELDS;
        }
    }
    public static class ByValue64 extends ByValueStruct {
        public static final List<String> FIELDS = createFieldsOrder("data");
        public long data;
        @Override
        protected List<String> getFieldOrder() {
            return FIELDS;
        }
    }
    public static class ByValue128 extends ByValueStruct {
        public static final List<String> FIELDS = createFieldsOrder("data", "data1");
        public long data, data1;
        @Override
        protected List<String> getFieldOrder() {
            return FIELDS;
        }
    }
    public static class ByValue160 extends ByValueStruct {
        public static final List<String> FIELDS = createFieldsOrder("data");
        public int[] data = new int[5];
        @Override
        protected List<String> getFieldOrder() {
            return FIELDS;
        }
    }
    public static class ByValue192 extends ByValueStruct {
        public static final List<String> FIELDS = createFieldsOrder("data", "data1", "data2");
        public long data, data1, data2;
        @Override
        protected List<String> getFieldOrder() {
            return FIELDS;
        }
    }
    final long MAGIC = 0x0123456789ABCDEFL;
    public void testStructureArgByValue8() {
        ByValue8 data = new ByValue8();
        final byte DATA = (byte)MAGIC;
        data.data = DATA;
        assertEquals("Failed to pass 8-bit struct by value",
                     DATA, lib.testStructureByValueArgument8(data));
    }
    public void testStructureArgByValue16() {
        ByValue16 data = new ByValue16();
        final short DATA = (short)MAGIC;
        data.data = DATA;
        assertEquals("Failed to pass 16-bit struct by value",
                     DATA, lib.testStructureByValueArgument16(data));
    }
    public void testStructureArgByValue32() {
        ByValue32 data = new ByValue32();
        final int DATA = (int)MAGIC;
        data.data = DATA;
        assertEquals("Failed to pass 32-bit struct by value",
                     DATA, lib.testStructureByValueArgument32(data));
    }
    public void testStructureArgByValue64() {
        ByValue64 data = new ByValue64();
        final long DATA = MAGIC;
        data.data = DATA;
        assertEquals("Failed to pass 64-bit struct by value",
                     DATA, lib.testStructureByValueArgument64(data));
    }
    public void testStructureArgByValue128() {
        ByValue128 data = new ByValue128();
        final long DATA = MAGIC;
        data.data = DATA;
        data.data1 = DATA;
        assertEquals("Failed to pass 128-bit struct by value",
                     2*DATA, lib.testStructureByValueArgument128(data));
    }
    // https://github.com/java-native-access/jna/issues/1736
    public void testManyStructureArgsByValue192() {
        ByValue192[] args = new ByValue192[12];
        long expected = 0;
        for (int i = 0; i < args.length; i++) {
            args[i] = new ByValue192();
            args[i].data = i + 1;
            args[i].data1 = i + 2;
            args[i].data2 = i + 3;
            expected += (i + 1) * (args[i].data + 100 * args[i].data1 + 10000 * args[i].data2);
        }
        assertEquals("Failed to pass many 192-bit structs by value", expected,
                     lib.testManyStructureByValueArguments192(args[0], args[1], args[2], args[3],
                                                              args[4], args[5], args[6], args[7],
                                                              args[8], args[9], args[10], args[11]));
    }
    public void testStructureArgByValue160AfterInts() {
        ByValue160 data = new ByValue160();
        for (int i = 0; i < data.data.length; i++) {
            data.data[i] = i + 1;
        }
        assertEquals("Failed to pass 160-bit struct by value on the stack",
                     15, lib.testStructureByValueArgument160AfterInts(1, 2, 3, 4, 5, 6, 7, 8, 9, data, 10));
    }

    public void testStructureDifferentArrayLengths() {
        // returnLastElementOfComponentsDSDAL copies the last element of the
        // components of t1, t2 and t3, which are double arrays with lengths
        // 3, 4 and 5. In the observed case JNA created ffi_types for primitive
        // arrays with wrong element count (the first array definition was used)

        DemoStructureDifferentArrayLengths.ByValue ts = new DemoStructureDifferentArrayLengths.ByValue();
        ts.t1 = new double[]{1, 1, 1};
        ts.t2 = new double[]{2, 2, 2, 2};
        ts.t3 = new double[]{3, 3, 3, 3, 3};

        DemoStructureDifferentArrayLengths.ByValue result = lib.returnLastElementOfComponentsDSDAL(ts, 0);

        assertEquals(1.0d, result.t1[2], 0.1d);
        assertEquals(2.0d, result.t2[3], 0.1d);
        assertEquals(3.0d, result.t3[4], 0.1d);
    }

    /**
     * Check that the size calculation of the of structure by value calls
     * is constant. The determination of the type info is done lazily by the
     * libffi infrastructure on the first call. If this happens concurrently in
     * multiple threads the structure is corrupted which results in differing
     * sizes.
     */
    public void testSizeOfStructureByValueIsConstant() throws Exception {
        Map<Long,Integer> histogram = new TreeMap<>();

        // Run each loop with a fresh URLClassLoader. This is required as the
        // critical path is only reached on the first invocation.
        for (int i = 0; i < 1000; i++) {

            try (URLClassLoader classLoader = createTestClassLoader()) {
                @SuppressWarnings("unchecked")
                Class<Callable<long[]>> testClass = (Class<Callable<long[]>>) classLoader.loadClass("com.sun.jna.StructureByValueInner");
                Callable<long[]> test = testClass.getConstructor().newInstance();
                for (long l : test.call()) {
                    histogram.compute(l, (k, v) -> v == null ? 1 : (v + 1));
                }
            }
        }
        assertEquals("More than one size was determined for the structure ByValue128", 1, histogram.size());
        long structSize = histogram.keySet().iterator().next();
        assertTrue("Structure has invalid size: " + structSize, histogram.keySet().iterator().next() > 0);
    }

    private static URLClassLoader createTestClassLoader() throws MalformedURLException {
        return new URLClassLoader(new URL[]{new File(BUILDDIR + "/test-classes").toURI().toURL()}) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                Class<?> loadedClass = findLoadedClass(name);
                if (loadedClass != null) {
                    return loadedClass;
                }
                if (name.startsWith("com.sun.jna.StructureByValueInner")) {
                    Class<?> localClass = findClass(name);
                    if (localClass != null) {
                        if (resolve) {
                            resolveClass(localClass);
                        }
                        return localClass;
                    }
                }
                return super.loadClass(name, resolve);
            }

        };
    }
}