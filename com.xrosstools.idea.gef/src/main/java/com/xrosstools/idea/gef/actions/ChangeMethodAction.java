package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.ImplementationUtil;
import com.xrosstools.idea.gef.commands.Command;
import com.xrosstools.idea.gef.commands.PropertyChangeCommand;
import com.xrosstools.idea.gef.util.IPropertySource;

public class ChangeMethodAction extends Action {
    public static final String ANY_METHODS = "*";

    private IPropertySource source;
    private String propertyName;
    private String methodName;

    public ChangeMethodAction(IPropertySource source, String propertyName, String methodName, boolean isPrivate){
        setText(isPrivate ? '-' + methodName : methodName);
        this.source = source;
        this.propertyName = propertyName;
        this.methodName = methodName;
        setChecked(methodName.equals(ImplementationUtil.getMethodName((String)source.getPropertyValue(propertyName))));
    }

    public ChangeMethodAction(IPropertySource source, String propertyName){
        this.source = source;
        this.propertyName = propertyName;
        this.methodName = ANY_METHODS;
    }

    public Command createCommand() {
        String impl = (String)source.getPropertyValue(propertyName);
        impl = ImplementationMenuBuilder.replaceMethodName(impl, methodName);
        return new PropertyChangeCommand(source, propertyName, impl);
    }

    public String getClassName() {
        return ImplementationMenuBuilder.getClassName((String) source.getPropertyValue(propertyName));
    }

    public String getSelectedMethodName() {
        return ImplementationMenuBuilder.getMethodName((String) source.getPropertyValue(propertyName));
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    @Override
    public void setRequestParams(JsonObject params) {
        params.addProperty(CLASS_NAME, getClassName());
        params.addProperty(METHOD_NAME, getSelectedMethodName());
    }

    @Override
    public JsonObject actionPerformed(JsonObject params) {
        if(params.has(METHOD_NAME)) {
            setMethodName(params.get(METHOD_NAME).getAsString());
            actionPerformed();
        }

        return null;
    }
}
