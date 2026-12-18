package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;
import com.intellij.psi.PsiMethod;
import com.xrosstools.idea.gef.ImplementationUtil;
import com.xrosstools.idea.gef.commands.Command;
import com.xrosstools.idea.gef.commands.CreatePropertyCommand;
import com.xrosstools.idea.gef.commands.PropertyChangeCommand;
import com.xrosstools.idea.gef.util.DataTypeEnum;
import com.xrosstools.idea.gef.util.IPropertySource;

import javax.lang.model.element.Modifier;
import java.util.List;
import java.util.Set;

public class ChangeMethodAction extends Action implements ImplementationMessages {
    private IPropertySource source;
    private String propertyName;
    private String methodName;

    public ChangeMethodAction(IPropertySource source, String propertyName, String methodName, boolean isPrivate){
        setText(isPrivate ? '-' + methodName : methodName);
        this.source = source;
        this.propertyName = propertyName;
        this.methodName = methodName;
    }

    public ChangeMethodAction(IPropertySource source, String propertyName){
        this.source = source;
        this.propertyName = propertyName;
        methodName = getSelectedMethodName();
        setText(REFERENCE_METHOD_MSG + methodName);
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

    public boolean needExtend() {return true;};

    public ActionContainer extend(JavaFacade platformFacade) {
        String selectedMethodName = getSelectedMethodName();
        ActionContainer methodActions = new ActionContainer(REFERENCE_METHOD_MSG + selectedMethodName);

        methodActions.add(new ChangeMethodAction(source, propertyName, ImplementationMenuBuilder.DEFAULT_METHOD, false));
        for(ClassMember m: platformFacade.getMethods(getClassName())) {
            ChangeMethodAction action = new ChangeMethodAction(source, propertyName, m.name, m.modifier == Modifier.PRIVATE);
            action.setChecked(selectedMethodName.equals(m.name));
            methodActions .add(action);

        }

        return methodActions;
    }
}
