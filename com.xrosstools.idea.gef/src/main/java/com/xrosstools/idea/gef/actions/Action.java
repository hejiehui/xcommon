package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;
import com.xrosstools.gef.lsp.JsonEditorConstants;
import com.xrosstools.idea.gef.commands.Command;

import javax.swing.*;
import java.beans.PropertyChangeListener;
import java.util.List;

public abstract class Action implements JsonEditorConstants {
    public static final Action SEPARATOR = new Action() {};

    private String text;
    private String tooltip;
    private boolean checked;
    private Icon icon;
    private CommandExecutor executor;

    @Deprecated
    public void setListener(PropertyChangeListener listener) {}

    public Action setExecutor(CommandExecutor executor) {
        this.executor = executor;
        return this;
    }

    public CommandExecutor getExecutor() {
        return executor;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getTooltip() {
        return tooltip;
    }

    public void setTooltip(String tooltip) {
        this.tooltip = tooltip;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
    }

    public boolean calculateEnabled() {
        return true;
    }

    public boolean needExtend() {return false;};

    public ActionContainer extend(JavaFacade platformFacade) {return null;}

    public Command createCommand() {return null;}

    /**
     * Do the actual logic with internal state
     */
    public void actionPerformed() {
        Command c = createCommand();
        if(c == null)
            return;

        executor.execute(c);
    }

    /**
     * Do action in Java platform
     *
     * @param platformFacade all necessary tools for Java IDE
     */
    public void actionPerformed(JavaFacade platformFacade) {actionPerformed();}

    /**
     * Do action in non-Java platform
     *
     * @param params
     * @return action result
     */
    public JsonObject actionPerformed(JsonObject params) {
        actionPerformed();
        return null;
    }

    /**
     * Get extra parameters for non-java platform to display for the action
     */
    public JsonObject getActionRequest() {
        JsonObject request = new JsonObject();

        request.addProperty(ACTION_TYPE, getActionType());
        request.addProperty(LABEL, getText());
        request.addProperty(TOOLTIP, getTooltip());
        request.addProperty(IS_SEPARATOR, this == Action.SEPARATOR);
        request.addProperty(ENABLED, calculateEnabled());

        JsonObject params = new JsonObject();
        setRequestParams(params);
        request.add(PARAMS, params);

        return request;
    }

    public void setRequestParams(JsonObject params) {}

    public String getActionType() {
        return getClass().getSimpleName();
    }

    public static void extendActions(JavaFacade facade, List<Action> actions) {
        for(int i = 0; i < actions.size(); i++) {
            Action action = actions.get(i);

            if(action.needExtend()) {
                actions.set(i, action.extend(facade));
            }
        }
    }
}
