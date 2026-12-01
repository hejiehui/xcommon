package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;
import com.xrosstools.gef.XAction;
import com.xrosstools.idea.gef.commands.Command;

import javax.swing.*;
import java.beans.PropertyChangeListener;

public abstract class Action implements XAction {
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

    public void actionPerformed() {
        Command c = createCommand();
        if(c == null)
            return;

        executor.execute(c);
    }

    public Command createCommand() {return null;}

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
}
