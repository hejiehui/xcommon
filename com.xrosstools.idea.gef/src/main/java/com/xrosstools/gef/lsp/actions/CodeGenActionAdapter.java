package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.AbstractCodeGenerator;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.codegen.SimpleCodeGenAction;

public class CodeGenActionAdapter implements ActionAdapter {
    @Override
    public String getActionType(Action anAction){
        return AbstractCodeGenerator.class.getSimpleName();
    }

    @Override
    public void getRequestParams(Action anAction, JsonObject params){
        AbstractCodeGenerator action = (AbstractCodeGenerator)anAction;
        params.addProperty(DEFAULT_FILE_NAME, action.getDefaultFileName());
        params.addProperty(DEFAULT_PACKAGE_NAME, action.getDefaultPackage());
        params.addProperty(DIALOG_TITLE, action.getTitle());
    }

    @Override
    public JsonObject actionPerformed(Action anAction, JsonObject params){
        if(!(params.has(CLASS_NAME) && params.has(PACKAGE_NAME)))
            return null;

        String packageName = params.get(PACKAGE_NAME).getAsString();
        String className = params.get(CLASS_NAME).getAsString();
        AbstractCodeGenerator action = (AbstractCodeGenerator) anAction;
        action.setPackageName(packageName);
        action.setClassName(className);

        String content = action.getContent(packageName, className);
        action.actionPerformed();
        params.addProperty(GENERATED_CONTENT, content);
        return params;
    }
}
