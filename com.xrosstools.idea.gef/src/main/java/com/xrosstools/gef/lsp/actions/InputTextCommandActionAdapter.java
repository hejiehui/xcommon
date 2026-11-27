package com.xrosstools.gef.lsp.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.InputTextCommandAction;

public class InputTextCommandActionAdapter implements ActionAdapter {
    public static final String INITIAL_VALUE = "initialValue";

    @Override
    public void getRequestParams(Action anAction, JsonObject params) {
        InputTextCommandAction action = (InputTextCommandAction) anAction;
        params.addProperty(DIALOG_TITLE, action.getDialogTitle());
        params.addProperty(DIALOG_MESSAGE, action.getDialogMessage());
        params.addProperty(INITIAL_VALUE, action.getInitialValue());
    }

    @Override
    public JsonObject actionPerformed(Action anAction, JsonObject params){
        if(params.has(INPUT_VALUE)) {
            InputTextCommandAction action = (InputTextCommandAction) anAction;
            action.setInputValue(params.get(INPUT_VALUE).getAsString());
            action.actionPerformed();
        }

        return null;
    }
}
