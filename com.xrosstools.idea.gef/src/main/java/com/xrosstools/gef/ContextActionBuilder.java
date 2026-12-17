package com.xrosstools.gef;

import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.CommandAction;
import com.xrosstools.idea.gef.commands.Command;
import com.xrosstools.idea.gef.util.IPropertySource;

import java.util.ArrayList;
import java.util.List;

public class ContextActionBuilder<T extends IPropertySource> implements ContentChangeListener<T> {
    public List<Action> buildContextActions(Object selected) {
        return new ArrayList<>();
    }

    @Override
    public void contentChanged(T content) {
    }

    public static void addSeparator(List<Action> menu) {
        menu.add(Action.SEPARATOR);
    }

    public static Action createAction(String text, boolean checked, Command command) {
        return new CommandAction(text, checked, command);
    }
}
