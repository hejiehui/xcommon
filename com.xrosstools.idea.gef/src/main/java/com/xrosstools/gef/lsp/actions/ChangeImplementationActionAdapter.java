package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.ChangeImplementationAction;

public class ChangeImplementationActionAdapter implements ActionAdapter {
    @Override
    public JsonObject actionPerformed(Action anAction, JsonObject params) {
        if(params.has(CLASS_NAME)) {
            ChangeImplementationAction action = (ChangeImplementationAction) anAction;
            action.setClassName(params.get(CLASS_NAME).getAsString());
            action.actionPerformed();
        }
        return null;
    }
}
