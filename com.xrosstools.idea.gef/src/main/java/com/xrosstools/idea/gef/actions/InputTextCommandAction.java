package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.commands.Command;
import com.xrosstools.idea.gef.commands.InputTextCommand;

public class InputTextCommandAction extends BaseDialogAction {
    private InputTextCommand command;
    public InputTextCommandAction(String dialogTitle, String dialogMessage, String initialValue, InputTextCommand command) {
        super(dialogTitle, dialogMessage, initialValue);
        this.command = command;
    }

    @Override
    protected Command createCommand(String value) {
        command.setInputText(value);
        return command;
    }

    @Override
    public void setRequestParams(JsonObject params) {
        params.addProperty(DIALOG_TITLE, getDialogTitle());
        params.addProperty(DIALOG_MESSAGE, getDialogMessage());
        params.addProperty(INITIAL_VALUE, getInitialValue());
    }

    @Override
    public JsonObject actionPerformed(JsonObject params){
        if(params.has(INPUT_VALUE)) {
            setInputValue(params.get(INPUT_VALUE).getAsString());
            actionPerformed();
        }

        return null;
    }
}
