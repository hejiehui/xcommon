package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;
import com.xrosstools.gef.lsp.JsonEditorFacade;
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
        return command;
    }

    @Override
    public void setRequestParams(JsonObject params) {
        params.addProperty(CLASS_NAME, className);
        params.add(DEFINED_KEYS, JsonEditorFacade.GSON.toJsonTree(definedKeys));
        params.add(CONFIGURABLE_TYPES, JsonEditorFacade.GSON.toJsonTree(DataTypeEnum.CONFIGURABLE_NAMES));
    }

    @Override
    public JsonObject actionPerformed(JsonObject params) {
        if(params.has(TYPE_NAME) && params.has(KEY_NAME)) {// && params.has(INPUT_VALUE)
            propertyType = params.get(TYPE_NAME).getAsString();
            propertyName = params.get(KEY_NAME).getAsString();
            //String value = params.get(INPUT_VALUE).getAsString();

            actionPerformed();
        }
        return null;
    }
}
