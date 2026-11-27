package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonObject;
import com.xrosstools.gef.lsp.LspEditorFacade;
import com.xrosstools.idea.gef.actions.AbstractCodeGenerator;
import com.xrosstools.idea.gef.actions.codegen.AbstractOptionalGeneratorAction;
import com.xrosstools.idea.gef.actions.Action;

import java.util.Arrays;
import java.util.List;

public class OptionalGeneratorActionAdapter extends CodeGenActionAdapter {
    public static final String OPTIONS = "options";
    public static final String SELECTED_OPTIONS = "selectedOptions";
    public static final String OPTIONS_DIALOG_TITLE = "optionsDialogTitle";
    public static final String OPTIONS_DIALOG_MESSAGE = "optionsDialogMessage";

    @Override
    public String getActionType(Action anAction){
        return AbstractOptionalGeneratorAction.class.getSimpleName();
    }

    @Override
    public void getRequestParams(Action anAction, JsonObject params){
        super.getRequestParams(anAction, params);
        AbstractOptionalGeneratorAction action = (AbstractOptionalGeneratorAction)anAction;
        params.add(OPTIONS, LspEditorFacade.GSON.toJsonTree(action.getOptions(action.getSource(), action.getClassType())));
        params.addProperty(OPTIONS_DIALOG_TITLE, action.getText());
        params.addProperty(OPTIONS_DIALOG_MESSAGE, action.getOptionMessage(action.getSource(), action.getClassType()));
    }

    @Override
    public JsonObject actionPerformed(Action anAction, JsonObject params){
        if(!params.has(OPTIONS))
            return null;

        List<String> selectedOptions = Arrays.asList(LspEditorFacade.GSON.fromJson(params.get(SELECTED_OPTIONS).getAsJsonArray(), String[].class));
        AbstractOptionalGeneratorAction action = (AbstractOptionalGeneratorAction)anAction;
        action.setSelectedOptions(selectedOptions);
        return super.actionPerformed(anAction, params);
    }
}
