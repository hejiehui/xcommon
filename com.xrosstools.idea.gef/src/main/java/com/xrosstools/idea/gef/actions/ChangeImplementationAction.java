package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.commands.Command;
import com.xrosstools.idea.gef.commands.PropertyChangeCommand;
import com.xrosstools.idea.gef.util.IPropertySource;

public class ChangeImplementationAction extends Action implements ImplementationMessages {
    private IPropertySource source;
    private String propertyName;
    private String className;

    public ChangeImplementationAction(String messageTemplate, IPropertySource source, String propertyName){
        setText(String.format(messageTemplate, propertyName));
        this.source = source;
        this.propertyName = propertyName;
    }

    public void perform(JavaFacade platformFacade) {
        String curImpl = source.getPropertyValue(propertyName) == null ? "" : source.getPropertyValue(propertyName).toString();
        className = platformFacade.assignImpl(curImpl);
        super.actionPerformed();
    }

    public Command createCommand() {
        if(className == null || className.isEmpty())
            return null;

        return new PropertyChangeCommand(source, propertyName, className);
    }

    @Override
    public JsonObject actionPerformed(JsonObject params) {
        if(params.has(CLASS_NAME)) {
            className = params.get(CLASS_NAME).getAsString();
            actionPerformed();
        }
        return null;
    }
}
