package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;

public class OpenImplementationAction extends Action implements ImplementationMessages {
    private String implementation;

    public OpenImplementationAction(String propertyName, String implementation){
        setText(String.format(OPEN_ACTION_MSG, propertyName));
        this.implementation = implementation;
    }

    @Override
    public void actionPerformed(JavaFacade platformFacade) {
        platformFacade.openImpl(implementation);
    }

    @Override
    public void setRequestParams(JsonObject params) {
        params.addProperty(CLASS_NAME, ImplementationMenuBuilder.getClassName(implementation));
        params.addProperty(METHOD_NAME, ImplementationMenuBuilder.getMethodName(implementation));
    }
}
