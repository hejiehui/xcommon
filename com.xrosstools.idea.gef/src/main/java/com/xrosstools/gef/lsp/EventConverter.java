package com.xrosstools.gef.lsp;

import com.google.gson.JsonObject;
import com.xrosstools.gef.KeyEventData;
import com.xrosstools.gef.MouseEventData;

public class EventConverter implements JsonEditorConstants {
    // TODO simplify the data mapping
    public static MouseEventData toMouseEventData(JsonObject data) {
        MouseEventData e = new MouseEventData();
        e.setId(getEventId(data.get("type").getAsString()));
        e.setX(data.get("x").getAsInt());
        e.setY(data.get("y").getAsInt());
        e.setClickCount(data.get("clickCount").getAsInt());
        e.setButton(data.get("button").getAsInt());
        e.setModifiersEx(data.get("modifiersEx").getAsInt());
        e.setPopupTrigger(data.get("popupTrigger").getAsBoolean());
        e.setWhen(data.get("when").getAsLong());
        return e;
    }

    public static KeyEventData toKeyEventData(JsonObject data) {
        KeyEventData e = new KeyEventData();
        e.setId(getEventId(data.get("type").getAsString()));
        e.setKeyCode(data.get("keyCode").getAsInt());
        e.setKeyChar(data.get("keyChar").getAsString().charAt(0));
        e.setModifiersEx(data.get("modifiersEx").getAsInt());
        e.setWhen(data.get("when").getAsLong());
        e.setKey(data.get("key").getAsString().toLowerCase());
        return e;
    }

    private static int getEventId(String type) {
        switch (type) {
            case MOUSE_PRESSED:
                return MouseEventData.MOUSE_PRESSED;
            case MOUSE_RELEASED:
                return MouseEventData.MOUSE_RELEASED;
            case MOUSE_CLICKED:
                return MouseEventData.MOUSE_CLICKED;
            case MOUSE_MOVED:
                return MouseEventData.MOUSE_MOVED;
            case MOUSE_DRAGGED:
                return MouseEventData.MOUSE_DRAGGED;
            case MOUSE_ENTERED:
                return MouseEventData.MOUSE_ENTERED;
            case MOUSE_EXITED:
                return MouseEventData.MOUSE_EXITED;
            case MOUSE_WHEEL:
                return MouseEventData.MOUSE_WHEEL;
            case KEY_PRESSED:
                return KeyEventData.KEY_PRESSED;
            case KEY_RELEASED:
                return KeyEventData.KEY_RELEASED;
            case KEY_TYPED:
                return KeyEventData.KEY_TYPED;
            default:
                return -1;
        }
    }
}
