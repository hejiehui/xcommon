package com.xrosstools.idea.gef.actions;

import com.xrosstools.idea.gef.commands.Command;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeListener;

public abstract class Action {//implements ActionListener {
    public static final Action SEPARATOR = new Action() {
        public void actionPerformed(ActionEvent e) {}
    };

    private String text;
    private String tooltip;
    private boolean checked;
    private Icon icon;
    private CommandExecutor executor;

    @Deprecated
    public void setListener(PropertyChangeListener listener) {}

    public void setExecutor(CommandExecutor executor) {
        this.executor = executor;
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

    public void perform(JavaFacade platformFacade) {}

    public Command createCommand() {return null;}
}
