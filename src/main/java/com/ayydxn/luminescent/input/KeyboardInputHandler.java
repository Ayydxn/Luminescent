package com.ayydxn.luminescent.input;

import com.ayydxn.luminescent.core.UltralightView;
import com.ayydxn.luminescent.util.FFICalls;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.ultralight.Ultralight.*;

public class KeyboardInputHandler
{
    private KeyboardInputHandler()
    {
    }

    public static void fireKeyEvent(UltralightView view, int keyCode, int scanCode,
                                    int modifiers, boolean pressed)
    {
        int ulType = pressed ? kKeyEventType_RawKeyDown : kKeyEventType_KeyUp;
        int ulMods = translateModifiers(modifiers);
        int ulVKey = glfwKeyToVirtualKey(keyCode);
        String keyText = pressed ? getKeyText(keyCode, modifiers) : "";

        long textStr = ulCreateString(keyText);
        long unmodifiedText = ulCreateString("");

        try
        {
            long keyEvent = FFICalls.ulCreateKeyEvent(ulType, ulMods, ulVKey, scanCode, textStr, unmodifiedText, isKeypad(keyCode), false, false);
            ulViewFireKeyEvent(view.getHandle(), keyEvent);
            ulDestroyKeyEvent(keyEvent);
        }
        finally
        {
            ulDestroyString(textStr);
            ulDestroyString(unmodifiedText);
        }
    }

    public static void fireCharEvent(UltralightView view, char codePoint, int modifiers)
    {
        String charStr = String.valueOf(codePoint);
        long textStr = ulCreateString(charStr);
        long unmodifiedText = ulCreateString("");
        int ulMods = translateModifiers(modifiers);

        try
        {
            long keyEvent = FFICalls.ulCreateKeyEvent(kKeyEventType_Char, ulMods, 0, 0, textStr, unmodifiedText, false,
                    false, false);
            ulViewFireKeyEvent(view.getHandle(), keyEvent);
            ulDestroyKeyEvent(keyEvent);
        }
        finally
        {
            ulDestroyString(textStr);
            ulDestroyString(unmodifiedText);
        }
    }

    private static int translateModifiers(int glfwMods)
    {
        int out = 0;
        if ((glfwMods & GLFW_MOD_SHIFT) != 0) out |= 1;
        if ((glfwMods & GLFW_MOD_CONTROL) != 0) out |= 2;
        if ((glfwMods & GLFW_MOD_ALT) != 0) out |= 4;
        if ((glfwMods & GLFW_MOD_SUPER) != 0) out |= 8;

        return out;
    }

    private static String getKeyText(int glfwKey, int mods)
    {
        boolean shift = (mods & GLFW_MOD_SHIFT) != 0;
        return switch (glfwKey)
        {
            case GLFW_KEY_ENTER, GLFW_KEY_KP_ENTER -> "\r";
            case GLFW_KEY_TAB -> "\t";
            case GLFW_KEY_BACKSPACE -> "\u0008";
            case GLFW_KEY_DELETE -> "\u007F";
            default ->
            {
                String name = glfwGetKeyName(glfwKey, 0);
                if (name != null && name.length() == 1)
                {
                    yield shift ? name.toUpperCase() : name;
                }

                yield "";
            }
        };
    }

    private static boolean isKeypad(int glfwKey)
    {
        return glfwKey >= GLFW_KEY_KP_0 && glfwKey <= GLFW_KEY_KP_EQUAL;
    }

    public static int glfwKeyToVirtualKey(int glfwKey)
    {
        return switch (glfwKey)
        {
            case GLFW_KEY_SPACE -> 0x20;
            case GLFW_KEY_APOSTROPHE -> 0xDE;
            case GLFW_KEY_COMMA -> 0xBC;
            case GLFW_KEY_MINUS -> 0xBD;
            case GLFW_KEY_PERIOD -> 0xBE;
            case GLFW_KEY_SLASH -> 0xBF;
            case GLFW_KEY_0 -> 0x30;
            case GLFW_KEY_1 -> 0x31;
            case GLFW_KEY_2 -> 0x32;
            case GLFW_KEY_3 -> 0x33;
            case GLFW_KEY_4 -> 0x34;
            case GLFW_KEY_5 -> 0x35;
            case GLFW_KEY_6 -> 0x36;
            case GLFW_KEY_7 -> 0x37;
            case GLFW_KEY_8 -> 0x38;
            case GLFW_KEY_9 -> 0x39;
            case GLFW_KEY_SEMICOLON -> 0xBA;
            case GLFW_KEY_EQUAL -> 0xBB;
            case GLFW_KEY_A -> 0x41;
            case GLFW_KEY_B -> 0x42;
            case GLFW_KEY_C -> 0x43;
            case GLFW_KEY_D -> 0x44;
            case GLFW_KEY_E -> 0x45;
            case GLFW_KEY_F -> 0x46;
            case GLFW_KEY_G -> 0x47;
            case GLFW_KEY_H -> 0x48;
            case GLFW_KEY_I -> 0x49;
            case GLFW_KEY_J -> 0x4A;
            case GLFW_KEY_K -> 0x4B;
            case GLFW_KEY_L -> 0x4C;
            case GLFW_KEY_M -> 0x4D;
            case GLFW_KEY_N -> 0x4E;
            case GLFW_KEY_O -> 0x4F;
            case GLFW_KEY_P -> 0x50;
            case GLFW_KEY_Q -> 0x51;
            case GLFW_KEY_R -> 0x52;
            case GLFW_KEY_S -> 0x53;
            case GLFW_KEY_T -> 0x54;
            case GLFW_KEY_U -> 0x55;
            case GLFW_KEY_V -> 0x56;
            case GLFW_KEY_W -> 0x57;
            case GLFW_KEY_X -> 0x58;
            case GLFW_KEY_Y -> 0x59;
            case GLFW_KEY_Z -> 0x5A;
            case GLFW_KEY_LEFT_BRACKET -> 0xDB;
            case GLFW_KEY_BACKSLASH -> 0xDC;
            case GLFW_KEY_RIGHT_BRACKET -> 0xDD;
            case GLFW_KEY_GRAVE_ACCENT -> 0xC0;
            case GLFW_KEY_ESCAPE -> 0x1B;
            case GLFW_KEY_ENTER -> 0x0D;
            case GLFW_KEY_TAB -> 0x09;
            case GLFW_KEY_BACKSPACE -> 0x08;
            case GLFW_KEY_INSERT -> 0x2D;
            case GLFW_KEY_DELETE -> 0x2E;
            case GLFW_KEY_RIGHT -> 0x27;
            case GLFW_KEY_LEFT -> 0x25;
            case GLFW_KEY_DOWN -> 0x28;
            case GLFW_KEY_UP -> 0x26;
            case GLFW_KEY_PAGE_UP -> 0x21;
            case GLFW_KEY_PAGE_DOWN -> 0x22;
            case GLFW_KEY_HOME -> 0x24;
            case GLFW_KEY_END -> 0x23;
            case GLFW_KEY_CAPS_LOCK -> 0x14;
            case GLFW_KEY_SCROLL_LOCK -> 0x91;
            case GLFW_KEY_NUM_LOCK -> 0x90;
            case GLFW_KEY_PRINT_SCREEN -> 0x2C;
            case GLFW_KEY_PAUSE -> 0x13;
            case GLFW_KEY_F1 -> 0x70;
            case GLFW_KEY_F2 -> 0x71;
            case GLFW_KEY_F3 -> 0x72;
            case GLFW_KEY_F4 -> 0x73;
            case GLFW_KEY_F5 -> 0x74;
            case GLFW_KEY_F6 -> 0x75;
            case GLFW_KEY_F7 -> 0x76;
            case GLFW_KEY_F8 -> 0x77;
            case GLFW_KEY_F9 -> 0x78;
            case GLFW_KEY_F10 -> 0x79;
            case GLFW_KEY_F11 -> 0x7A;
            case GLFW_KEY_F12 -> 0x7B;
            case GLFW_KEY_KP_0 -> 0x60;
            case GLFW_KEY_KP_1 -> 0x61;
            case GLFW_KEY_KP_2 -> 0x62;
            case GLFW_KEY_KP_3 -> 0x63;
            case GLFW_KEY_KP_4 -> 0x64;
            case GLFW_KEY_KP_5 -> 0x65;
            case GLFW_KEY_KP_6 -> 0x66;
            case GLFW_KEY_KP_7 -> 0x67;
            case GLFW_KEY_KP_8 -> 0x68;
            case GLFW_KEY_KP_9 -> 0x69;
            case GLFW_KEY_KP_DECIMAL -> 0x6E;
            case GLFW_KEY_KP_DIVIDE -> 0x6F;
            case GLFW_KEY_KP_MULTIPLY -> 0x6A;
            case GLFW_KEY_KP_SUBTRACT -> 0x6D;
            case GLFW_KEY_KP_ADD -> 0x6B;
            case GLFW_KEY_KP_ENTER -> 0x0D;
            case GLFW_KEY_KP_EQUAL -> 0x0C;
            case GLFW_KEY_LEFT_SHIFT -> 0xA0;
            case GLFW_KEY_LEFT_CONTROL -> 0xA2;
            case GLFW_KEY_LEFT_ALT -> 0xA4;
            case GLFW_KEY_LEFT_SUPER -> 0x5B;
            case GLFW_KEY_RIGHT_SHIFT -> 0xA1;
            case GLFW_KEY_RIGHT_CONTROL -> 0xA3;
            case GLFW_KEY_RIGHT_ALT -> 0xA5;
            case GLFW_KEY_RIGHT_SUPER -> 0x5C;
            case GLFW_KEY_MENU -> 0x5D;
            default -> 0;
        };
    }
}
