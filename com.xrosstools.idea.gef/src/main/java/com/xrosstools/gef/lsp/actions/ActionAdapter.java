package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.Action;

public interface ActionAdapter {
    String DIALOG_TITLE = "dialogTitle";
    String DIALOG_MESSAGE = "dialogMessage";

    String PACKAGE_NAME = "packageName";
    String CLASS_NAME = "className";
    String METHOD_NAME = "methodName";
    String INPUT_VALUE = "inputValue";
    String GENERATED_CONTENT = "generatedContent";
    String DEFAULT_NAME = "defaultName";

    String DEFAULT_FILE_NAME = "defaultFileName";
    String DEFAULT_PACKAGE_NAME = "defaultPackageName";

    default String getActionType(Action anAction){ return anAction.getClass().getSimpleName(); }

    default void getRequestParams(Action anAction, JsonObject params){}

    default JsonObject actionPerformed(Action anAction, JsonObject params){
        anAction.actionPerformed();
        return null;
    }
}
