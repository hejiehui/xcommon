package com.xrosstools.gef.lsp;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.*;
import com.xrosstools.idea.gef.actions.Action;

import javax.swing.*;
import java.util.List;
import java.util.Map;

public class ActionToJsonConverter implements JsonEditorConstants {
    private Map<Icon, String> iconMap;

    public void initialize(Map<Icon, String> iconMap) {
        this.iconMap = iconMap;
    }

    public JsonArray convert(Map<String, Action> menuItems, List<Action> actions) {
        JsonArray menu = new JsonArray();
        int i = 0;
        for (Action action : actions) {
            menu.add(convert(menuItems, String.valueOf(i++), action));
        }
        return menu;
    }

    private JsonObject convert(Map<String, Action> menuItems, String id, Action action) {
        JsonObject menuItem = action.getActionRequest();

        menuItem.addProperty(ID, id);
        menuItem.addProperty(ICON_ID, iconMap.get(action.getIcon()));

        if (action instanceof ActionContainer) {
            JsonArray subMenu = new JsonArray();
            int i = 0;
            for (Action item : ((ActionContainer) action).getSubItems()) {
                subMenu.add(convert(menuItems, id + "-" + i++, item));
            }
            menuItem.add("submenu", subMenu);
        } else {
            menuItems.put(id, action);
        }
        return menuItem;
    }
}
