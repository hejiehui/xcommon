package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.*;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.codegen.AbstractOptionalGeneratorAction;
import com.xrosstools.idea.gef.actions.codegen.SimpleCodeGenAction;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.xrosstools.gef.lsp.LspEditorFacade.*;

public class ActionConverter {
    private static final ActionAdapter DEFAULT_ADAPTER = new ActionAdapter(){};

    private static final CodeGenActionAdapter DEFAULT_CODE_GENERATOR_ADAPTER = new CodeGenActionAdapter();
    private static final OptionalGeneratorActionAdapter DEFAULT_OPTIONAL_GENERATOR_ADAPTER = new OptionalGeneratorActionAdapter();

    private CommandExecutor executor;
    private Map<Icon, String> iconMap;
    private Map<Class<?>, ActionAdapter> actionAdapters = new ConcurrentHashMap<>();

    public void register(Class<?> actionClass, ActionAdapter adapter) {
        actionAdapters.put(actionClass, adapter);
    }

    public void initialize(CommandExecutor executor, Map<Icon, String> iconMap) {
        this.executor = executor;
        this.iconMap = iconMap;
        registerDefaultAdapters();
    }

    private void registerDefaultAdapters() {
        register(AddPredefinedPropertyAction.class, new AddPredefinedPropertyActionAdapter());
        register(ChangeMethodAction.class, new ChangeMethodActionAdapter());
        register(ChangeImplementationAction.class, new ChangeImplementationActionAdapter());
        register(InputTextCommandAction.class, new InputTextCommandActionAdapter());
        register(OpenImplementationAction.class, new OpenImplementationActionAdapter());
        register(SimpleCodeGenAction.class, new CodeGenActionAdapter());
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
        menuItem.addProperty(ACTION_TYPE, getAdapter(action.getClass()).getActionType(action));
        menuItem.addProperty(LABEL, action.getText());
        menuItem.addProperty(TOOLTIP, action.getTooltip());
        menuItem.addProperty(ICON_ID, iconMap.get(action.getIcon()));
        menuItem.addProperty(IS_SEPARATOR, action == Action.SEPARATOR);
        menuItem.addProperty(ENABLED, action.calculateEnabled());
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
        getAdapter(action.getClass()).getRequestParams(action, params);
        return params;
    }

    public JsonObject actionPerformed(Action action, JsonObject params) {
        action.setExecutor(executor);
        ActionAdapter actionAdapter = getAdapter(action.getClass());
        JsonObject actionResult = actionAdapter.actionPerformed(action, params);
        actionResult.addProperty(ACTION_TYPE, actionAdapter.getActionType(action));
        return actionResult;
    }

    private ActionAdapter getAdapter(Class<?> actionClass) {
        ActionAdapter adapter = actionAdapters.get(actionClass);
        if (adapter != null)
            return adapter;

        if (AbstractOptionalGeneratorAction.class.isAssignableFrom(actionClass))
            return DEFAULT_OPTIONAL_GENERATOR_ADAPTER;

        if (AbstractCodeGenerator.class.isAssignableFrom(actionClass))
            return DEFAULT_CODE_GENERATOR_ADAPTER;

        return DEFAULT_ADAPTER;
    }
}
