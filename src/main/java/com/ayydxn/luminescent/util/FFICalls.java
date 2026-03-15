package com.ayydxn.luminescent.util;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.libffi.FFICIF;
import org.lwjgl.system.libffi.FFIType;
import org.lwjgl.ultralight.Ultralight;

import java.nio.ByteBuffer;

import static org.lwjgl.system.libffi.LibFFI.*;

/**
 * A utility class containing methods that call functions which don't have a corresponding method in LWJGL's {@link org.lwjgl.system.JNI JNI} class.
 * <p>
 * This only exists because I'm stupid and built the bindings on a WAY newer version of LWJGL than what Minecraft uses.
 *
 * @author Ayydxn
 */
public class FFICalls
{
    public static void ulViewConfigSetInitialDeviceScale(long viewConfig, double scale)
    {
        try (MemoryStack memoryStack = MemoryStack.stackPush())
        {
            FFICIF callInterface = prepareCallInterface(memoryStack, ffi_type_void, ffi_type_pointer, ffi_type_double);

            PointerBuffer argumentValues =  memoryStack.mallocPointer(2);
            argumentValues.put(0, memoryStack.pointers(viewConfig));
            argumentValues.put(1, memoryStack.doubles(scale));

            ffi_call(callInterface, Ultralight.Functions.ViewConfigSetInitialDeviceScale, null, argumentValues);
        }
    }

    public static long ulCreateKeyEvent(int type, int modifiers, int virtualKeyCode, int nativeKeyCode, long text, long unmodifiedText, boolean isKeypad,
                                        boolean isAutoRepeat, boolean isSystemKey)
    {
        try (MemoryStack memoryStack = MemoryStack.stackPush())
        {
            FFICIF callInterface = prepareCallInterface(memoryStack, ffi_type_pointer, ffi_type_sint32, ffi_type_uint32, ffi_type_sint32, ffi_type_sint32,
                    ffi_type_pointer, ffi_type_pointer, ffi_type_uint8, ffi_type_uint8, ffi_type_uint8);

            PointerBuffer argumentValues = memoryStack.mallocPointer(9);
            argumentValues.put(0, memoryStack.ints(type));
            argumentValues.put(1, memoryStack.ints(modifiers));
            argumentValues.put(2, memoryStack.ints(virtualKeyCode));
            argumentValues.put(3, memoryStack.ints(nativeKeyCode));
            argumentValues.put(4, memoryStack.pointers(text));
            argumentValues.put(5, memoryStack.pointers(unmodifiedText));
            argumentValues.put(6, memoryStack.bytes((byte) (isKeypad ? 1 : 0)));
            argumentValues.put(7, memoryStack.bytes((byte) (isAutoRepeat ? 1 : 0)));
            argumentValues.put(8, memoryStack.bytes((byte) (isSystemKey ? 1 : 0)));

            ByteBuffer pkeyEvent = memoryStack.malloc(8);
            ffi_call(callInterface, Ultralight.Functions.CreateKeyEvent, pkeyEvent, argumentValues);

            return pkeyEvent.getLong(0);
        }
    }

    public static long ulCreateMouseEvent(int type, int x, int y, int button)
    {
        try (MemoryStack memoryStack = MemoryStack.stackPush())
        {
            FFICIF callInterface = prepareCallInterface(memoryStack, ffi_type_pointer, ffi_type_sint32, ffi_type_sint32, ffi_type_sint32, ffi_type_sint32);

            PointerBuffer argumentValues = memoryStack.mallocPointer(4);
            argumentValues.put(0, memoryStack.ints(type));
            argumentValues.put(1, memoryStack.ints(x));
            argumentValues.put(2, memoryStack.ints(y));
            argumentValues.put(3, memoryStack.ints(button));

            ByteBuffer pMouseEvent = memoryStack.malloc(8);
            ffi_call(callInterface, Ultralight.Functions.CreateMouseEvent, pMouseEvent, argumentValues);

            return pMouseEvent.getLong(0);
        }
    }

    public static long ulCreateScrollEvent(int type, int deltaX, int deltaY)
    {
        try (MemoryStack memoryStack = MemoryStack.stackPush())
        {
            FFICIF callInterface = prepareCallInterface(memoryStack, ffi_type_pointer, ffi_type_sint32, ffi_type_sint32, ffi_type_sint32);

            PointerBuffer argumentValues = memoryStack.mallocPointer(3);
            argumentValues.put(0, memoryStack.ints(type));
            argumentValues.put(1, memoryStack.ints(deltaX));
            argumentValues.put(2, memoryStack.ints(deltaY));

            ByteBuffer pScrollEvent = memoryStack.malloc(8);
            ffi_call(callInterface, Ultralight.Functions.CreateScrollEvent, pScrollEvent, argumentValues);

            return pScrollEvent.getLong(0);
        }
    }

    private static FFICIF prepareCallInterface(MemoryStack memoryStack, FFIType returnType, FFIType... argTypes)
    {
        PointerBuffer argumentTypes = memoryStack.mallocPointer(argTypes.length);
        for (int i = 0; i < argTypes.length; i++)
            argumentTypes.put(i, argTypes[i]);

        FFICIF callInterface = FFICIF.malloc(memoryStack);
        int status = ffi_prep_cif(callInterface, FFI_DEFAULT_ABI, returnType, argumentTypes);
        if (status != FFI_OK)
            throw new RuntimeException("ffi_prep_cif failed with status: " + status);

        return callInterface;
    }
}
