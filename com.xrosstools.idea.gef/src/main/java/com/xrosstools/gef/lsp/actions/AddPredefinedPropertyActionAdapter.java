package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonObject;
import com.xrosstools.gef.lsp.LspEditorFacade;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.AddPredefinedPropertyAction;
import com.xrosstools.idea.gef.util.DataTypeEnum;

public class AddPredefinedPropertyActionAdapter implements ActionAdapter {
    public static final String CONFIGURABLE_TYPES = "configurableTypes";
    public static final String DEFINED_KEYS = "definedKeys";
    public static final String TYPE_NAME = "typeName";
    public static final String KEY_NAME = "keyName";

    @Override
    public void getRequestParams(Action anAction, JsonObject params) {
        AddPredefinedPropertyAction action = (AddPredefinedPropertyAction)anAction;
        params.addProperty(CLASS_NAME, action.getClassName());
        params.add(DEFINED_KEYS, LspEditorFacade.GSON.toJsonTree(action.getDefinedKeys()));
        params.add(CONFIGURABLE_TYPES, LspEditorFacade.GSON.toJsonTree(DataTypeEnum.CONFIGURABLE_NAMES));
    }

    @Override
    public JsonObject actionPerformed(Action anAction, JsonObject params) {
        if(params.has(TYPE_NAME) && params.has(KEY_NAME)) {// && params.has(INPUT_VALUE)
            AddPredefinedPropertyAction action = (AddPredefinedPropertyAction) anAction;
            String typeName = params.get(TYPE_NAME).getAsString();
            String keyName = params.get(KEY_NAME).getAsString();
            //String value = params.get(INPUT_VALUE).getAsString();

            action.setPropertyType(typeName);
            action.setPropertyName(keyName);

            action.actionPerformed();
        }
        return null;
    }
}
