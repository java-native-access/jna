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
import junit.framework.TestCase;

/**
 * Platform independent checks of handle constants that are negative values
 * (sign extended on 64-bit). These do not call into native Windows code.
 */
public class HandleConstantsTest extends TestCase {

    public void testHwndMessageIsSignExtended() {
        assertEquals(Native.POINTER_SIZE == 8 ? -3L : 0xFFFFFFFDL, Pointer.nativeValue(WinUser.HWND_MESSAGE.getPointer()));
    }

    public void testHgdiErrorIsSignExtended() {
        long expected = Native.POINTER_SIZE == 8 ? -1L : 0xFFFFFFFFL;
        assertEquals(expected, Pointer.nativeValue(WinGDI.HGDI_ERROR.getPointer()));
    }

    public void testBroadcastIsNotSignExtended() {
        assertEquals(0xFFFFL, Pointer.nativeValue(WinUser.HWND_BROADCAST.getPointer()));
    }
}
