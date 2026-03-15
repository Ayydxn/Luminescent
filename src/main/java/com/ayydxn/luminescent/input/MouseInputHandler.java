package com.ayydxn.luminescent.input;

import com.ayydxn.luminescent.core.UltralightView;
import com.ayydxn.luminescent.util.FFICalls;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.ultralight.Ultralight.*;

public class MouseInputHandler
{
    private MouseInputHandler()
    {
    }

    public static void fireMouseMoved(UltralightView view, int x, int y)
    {
        long mouseMoveEvent = FFICalls.ulCreateMouseEvent(kMouseEventType_MouseMoved, x, y, kMouseButton_None);
        ulViewFireMouseEvent(view.getHandle(), mouseMoveEvent);
        ulDestroyMouseEvent(mouseMoveEvent);
    }

    public static void fireMouseButton(UltralightView view, int x, int y, int button, boolean pressed)
    {
        int ulType = pressed ? kMouseEventType_MouseDown : kMouseEventType_MouseUp;
        int ulButton = translateButton(button);

        long mouseButtonEvent = FFICalls.ulCreateMouseEvent(ulType, x, y, ulButton);
        ulViewFireMouseEvent(view.getHandle(), mouseButtonEvent);
        ulDestroyMouseEvent(mouseButtonEvent);
    }

    public static void fireScroll(UltralightView view, double deltaX, double deltaY)
    {
        // Convert to integer pixel scroll amounts (multiply for natural scroll speed)
        int scrollX = (int) (deltaX * 20);
        int scrollY = (int) (deltaY * 20);

        long scrollEvent = FFICalls.ulCreateScrollEvent(kScrollEventType_ScrollByPixel, scrollX, scrollY);
        ulViewFireScrollEvent(view.getHandle(), scrollEvent);
        ulDestroyScrollEvent(scrollEvent);
    }

    private static int translateButton(int glfwButton)
    {
        return switch (glfwButton)
        {
            case GLFW_MOUSE_BUTTON_LEFT -> kMouseButton_Left;
            case GLFW_MOUSE_BUTTON_MIDDLE -> kMouseButton_Middle;
            case GLFW_MOUSE_BUTTON_RIGHT -> kMouseButton_Right;
            default -> kMouseButton_None;
        };
    }
}
