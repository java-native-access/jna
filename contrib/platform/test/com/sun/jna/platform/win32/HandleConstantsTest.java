/* Copyright (c) 2025 Beehtrix, All Rights Reserved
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
package com.sun.jna.platform.win32;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef.HWND;
import junit.framework.TestCase;

/**
 * Checks the native values of handle constants that are negative or
 * zero-extended values. On Windows it also creates a message-only window with
 * HWND_MESSAGE to exercise the handle in CreateWindowEx.
 */
public class HandleConstantsTest extends TestCase {

    /**
     * Asserts that value has the low 32 bits of the two's-complement handle
     * and, on a 64-bit JVM, that the upper bits sign-extend it to expected64.
     */
    private static void assertHandleValue(long expected64, long low32, Pointer pointer) {
        long value = Pointer.nativeValue(pointer);
        assertEquals("low 32 bits", low32, value & 0xFFFFFFFFL);
        if (Native.POINTER_SIZE == 8) {
            assertEquals("64-bit sign-extended value", expected64, value);
        } else {
            assertEquals("32-bit value", low32, value);
        }
    }

    public void testHwndMessageIsSignExtended() {
        assertHandleValue(-3L, 0xFFFFFFFDL, WinUser.HWND_MESSAGE.getPointer());
    }

    public void testHgdiErrorIsSignExtended() {
        assertHandleValue(-1L, 0xFFFFFFFFL, WinGDI.HGDI_ERROR.getPointer());
    }

    public void testHgdiErrorMatchesInvalidHandle() {
        assertEquals(WinBase.INVALID_HANDLE_VALUE, WinGDI.HGDI_ERROR);
    }

    public void testBroadcastIsNotSignExtended() {
        assertEquals(0xFFFFL, Pointer.nativeValue(WinUser.HWND_BROADCAST.getPointer()));
    }

    public void testHwndMessageCreatesMessageOnlyWindow() {
        assertMessageOnlyWindow(WinUser.HWND_MESSAGE);
        assertMessageOnlyWindow(User32.HWND_MESSAGE);
    }

    private static void assertMessageOnlyWindow(HWND parent) {
        String title = "JNA_HWND_MESSAGE_" + System.nanoTime();
        HWND hwnd = User32.INSTANCE.CreateWindowEx(0, "STATIC", title, 0, 0, 0, 0, 0,
                parent, null, null, null);
        assertNotNull("CreateWindowEx failed with " + parent + ": " + Native.getLastError(), hwnd);
        try {
            assertEquals("window is not parented to HWND_MESSAGE",
                    hwnd, User32.INSTANCE.FindWindowEx(parent, null, null, title));
        } finally {
            assertTrue("DestroyWindow failed: " + Native.getLastError(),
                    User32.INSTANCE.DestroyWindow(hwnd));
        }
    }
}
