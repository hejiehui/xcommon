package com.xrosstools.idea.gef.actions;

import com.xrosstools.gef.lsp.LspEditorFacade;
import com.xrosstools.idea.gef.commands.Command;
import com.xrosstools.idea.gef.commands.CreatePropertyCommand;
import com.xrosstools.idea.gef.util.DataTypeEnum;
import com.xrosstools.idea.gef.util.PropertyEntrySource;

import java.util.Set;

/**
 * Different platform should translate this action into multiple platform specific "actions"
 */
public class AddPredefinedPropertyAction extends Action {
    private String className;
    private PropertyEntrySource properties;
    private String propertiesCategory;
    private Set<String> definedKeys;

    private String propertyName;
    private String propertyType;
    private String propertyValue;

    public AddPredefinedPropertyAction(String propertiesCategory, PropertyEntrySource properties, String implementation) {
        this.propertiesCategory = propertiesCategory;
        this.properties = properties;
        this.className = ImplementationMenuBuilder.getClassName(implementation);
        this.definedKeys = properties.keySet(propertiesCategory);
    }

    @Override
    public Command createCommand() {
        // || propertyValue == null
        if(propertyName == null || propertyType == null) return null;

        CreatePropertyCommand command = new CreatePropertyCommand(propertiesCategory, properties, DataTypeEnum.findByDisplayName(propertyType));
        command.setInputText(propertyName);
        LspEditorFacade.log("command: " + propertyName);
        return command;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public String getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Set<String> getDefinedKeys() {
        return definedKeys;
    }

    public void setDefinedKeys(Set<String> definedKeys) {
        this.definedKeys = definedKeys;
    }

    public void setPropertyValue(String propertyValue) {
        this.propertyValue = propertyValue;
    }
}
