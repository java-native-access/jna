/* Copyright (c) 2009 Timothy Wall, All Rights Reserved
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

/** General structure by value functionality tests. */
public class DirectStructureByValueTest extends StructureByValueTest {

    public static void main(java.lang.String[] argList) {
        junit.textui.TestRunner.run(DirectStructureByValueTest.class);
    }

    public static class DirectTestLibrary implements TestLibrary {
        public native byte testStructureByValueArgument8(ByValue8 arg);
        public native short testStructureByValueArgument16(ByValue16 arg);
        public native int testStructureByValueArgument32(ByValue32 arg);
        public native long testStructureByValueArgument64(ByValue64 arg);
        public native long testStructureByValueArgument128(ByValue128 arg);
        public native long testManyStructureByValueArguments192(ByValue192 a1, ByValue192 a2, ByValue192 a3, ByValue192 a4,
                                                                ByValue192 a5, ByValue192 a6, ByValue192 a7, ByValue192 a8,
                                                                ByValue192 a9, ByValue192 a10, ByValue192 a11, ByValue192 a12);
        public native int testStructureByValueArgument160AfterInts(int i1, int i2, int i3, int i4, int i5, int i6,
                                                                   int i7, int i8, int i9, ByValue160 arg, int i10);
        public native DemoStructureDifferentArrayLengths.ByValue returnLastElementOfComponentsDSDAL(DemoStructureDifferentArrayLengths.ByValue arg, int debug);
        static {
            Native.register("testlib");
        }
    }

    protected void setUp() {
        lib = new DirectTestLibrary();
    }
}