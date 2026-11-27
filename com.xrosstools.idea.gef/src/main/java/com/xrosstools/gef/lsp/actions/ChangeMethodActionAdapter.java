package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.ChangeMethodAction;

public class ChangeMethodActionAdapter  implements ActionAdapter {
    @Override
    public void getRequestParams(Action anAction, JsonObject params) {
        ChangeMethodAction action = (ChangeMethodAction)anAction;
        params.addProperty(CLASS_NAME, action.getClassName());
        params.addProperty(METHOD_NAME, action.getSelectedMethodName());
    }

    @Override
    public JsonObject actionPerformed(Action anAction, JsonObject params) {
        if(params.has(METHOD_NAME)) {
            ChangeMethodAction action = (ChangeMethodAction)anAction;
            action.setMethodName(params.get(METHOD_NAME).getAsString());
            action.actionPerformed();
        }

        return null;
    }
}
