package com.xrosstools.gef.lsp;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.*;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.util.DataTypeEnum;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.xrosstools.gef.lsp.LspEditorFacade.*;

public class ActionConverter {
    public static final String CLASS_NAME = "className";
    public static final String INPUT_VALUE = "inputValue";

    private CommandExecutor executor;
    private Map<Icon, String> iconMap;
    private static final Map<Class<?>, ActionAdapter> actionAdapters = new ConcurrentHashMap<>();

    static {
        actionAdapters.put(AddPredefinedPropertyAction.class, new AddPredefinedPropertyActionAdapter());
        actionAdapters.put(ChangeMethodAction.class, new ChangeMethodActionAdapter());
        actionAdapters.put(ChangeImplementationAction.class, new ChangeImplementationActionAdapter());
    }

    public ActionConverter(CommandExecutor executor, Map<Icon, String> iconMap) {
        this.executor = executor;
        this.iconMap = iconMap;
    }

    public JsonArray convertContextMenu(Map<String, Action> menuItems, List<Action> actions) {
        JsonArray menu = new JsonArray();
        log("actions: " + actions.size());
        int i = 0;
        for (Action action : actions) {
            menu.add(convertContextMenu(menuItems, String.valueOf(i++), action));
        }
        return menu;
    }

    private JsonObject convertContextMenu(Map<String, Action> menuItems, String id, Action action) {
        JsonObject menuItem = new JsonObject();

        menuItem.addProperty(ID, id);
        menuItem.addProperty(TYPE, action.getClass().getSimpleName());
        menuItem.addProperty(LABEL, action.getText());
        menuItem.addProperty(TOOLTIP, action.getTooltip());
        menuItem.addProperty(ICON_ID, iconMap.get(action.getIcon()));
        menuItem.addProperty(IS_SEPARATOR, action == Action.SEPARATOR);
        menuItem.add(PARAMS, getParams(action));

        if (action instanceof ActionContainer) {
            JsonArray subMenu = new JsonArray();
            int i = 0;
            for (Action item : ((ActionContainer) action).getSubItems()) {
                subMenu.add(convertContextMenu(menuItems, id + "-" + i++, item));
            }
            menuItem.add("submenu", subMenu);
        } else {
            menuItems.put(id, action);
        }
        return menuItem;
    }

    private JsonObject getParams(Action action) {
        JsonObject params = new JsonObject();
        if(actionAdapters.containsKey(action.getClass())) {
            actionAdapters.get(action.getClass()).getRequestParams(action, params);
        }
        return params;
    }

    public void actionPerformed(Action action, JsonObject params) {
        if(actionAdapters.containsKey(action.getClass())) {
            LspEditorFacade.log("Response: " + params);
            actionAdapters.get(action.getClass()).setResponseParams(action, params);
        }

        action.setExecutor(executor);
        action.actionPerformed(null);
    }

    private static interface ActionAdapter {
        default void getRequestParams(Action anAction, JsonObject params){}
        default void setResponseParams(Action anAction, JsonObject params){}
    }

    private static class BaseDialogActionAdapter implements ActionAdapter {
        public static final String DIALOG_TITLE = "dialogTitle";
        public static final String DIALOG_MESSAGE = "dialogMessage";
        public static final String INITIAL_VALUE = "initialValue";

        @Override
        public void getRequestParams(Action anAction, JsonObject params) {
            BaseDialogAction action = (BaseDialogAction) anAction;
            params.addProperty(DIALOG_TITLE, action.getDialogTitle());
            params.addProperty(DIALOG_MESSAGE, action.getDialogMessage());
            params.addProperty(INITIAL_VALUE, action.getInitialValue());
        }

        @Override
        public void setResponseParams(Action anAction, JsonObject params) {
            if(!params.has(INPUT_VALUE))
                return;

            BaseDialogAction action = (BaseDialogAction) anAction;
            action.setInputValue(params.get(INPUT_VALUE).getAsString());
        }
    }

    private static class AddPredefinedPropertyActionAdapter implements ActionAdapter{
        public static final String CONFIGURABLE_TYPES = "configurableTypes";
        public static final String DEFINED_KEYS = "definedKeys";
        public static final String TYPE_NAME = "typeName";
        public static final String KEY_NAME = "keyName";

        @Override
        public void getRequestParams(Action anAction, JsonObject params) {
            AddPredefinedPropertyAction action = (AddPredefinedPropertyAction)anAction;
            params.addProperty(CLASS_NAME, action.getClassName());
            params.add(DEFINED_KEYS, LspEditorFacade.GSON.toJsonTree(action.getDefinedKeys()));
            params.add(CONFIGURABLE_TYPES, LspEditorFacade.GSON.toJsonTree(DataTypeEnum.CONFIGURABLE_NAMES));
        }

        @Override
        public void setResponseParams(Action anAction, JsonObject params) {
            if(!(params.has(TYPE_NAME) && params.has(KEY_NAME)))// && params.has(INPUT_VALUE)
                return;

            AddPredefinedPropertyAction action = (AddPredefinedPropertyAction)anAction;
            String typeName = params.get(TYPE_NAME).getAsString();
            String keyName = params.get(KEY_NAME).getAsString();
            //String value = params.get(INPUT_VALUE).getAsString();

            action.setPropertyType(typeName);
            action.setPropertyName(keyName);
            //action.setPropertyValue(value);
        }
    }

    private static class ChangeMethodActionAdapter implements ActionAdapter {
        public static final String SELECTED_METHOD_NAME = "methodName";
        public static final String METHOD_NAME = "methodName";

        @Override
        public void getRequestParams(Action anAction, JsonObject params) {
            ChangeMethodAction action = (ChangeMethodAction)anAction;
            params.addProperty(CLASS_NAME, action.getClassName());
            params.addProperty(SELECTED_METHOD_NAME, action.getSelectedMethodName());
        }

        @Override
        public void setResponseParams(Action anAction, JsonObject params) {
            if(!params.has(METHOD_NAME))
                return;

            ChangeMethodAction action = (ChangeMethodAction)anAction;
            action.setMethodName(params.get(METHOD_NAME).getAsString());
        }
    }

    private static class ChangeImplementationActionAdapter implements ActionAdapter {
        @Override
        public void setResponseParams(Action anAction, JsonObject params) {
            if(!params.has(CLASS_NAME))
                return;

            ChangeImplementationAction action = (ChangeImplementationAction)anAction;
            action.setClassName(params.get(CLASS_NAME).getAsString());
        }
    }
}
