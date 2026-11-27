package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.ImplementationMenuBuilder;
import com.xrosstools.idea.gef.actions.OpenImplementationAction;

public class OpenImplementationActionAdapter implements ActionAdapter {
    @Override
    public void getRequestParams(Action anAction, JsonObject params) {
        OpenImplementationAction action = (OpenImplementationAction) anAction;
        String implementation = action.getImplementation();
        params.addProperty(CLASS_NAME, ImplementationMenuBuilder.getClassName(implementation));
        params.addProperty(METHOD_NAME, ImplementationMenuBuilder.getMethodName(implementation));
    }
}
