package com.xrosstools.idea.gef.actions;

import com.xrosstools.gef.EditorInteraction;

public class CreateConnectionAction extends Action {
    private Class connectionClass;
    private EditorInteraction editorInteraction;

    public CreateConnectionAction(EditorInteraction editorInteraction, Class connectionClass) {
        this.editorInteraction = editorInteraction;
        this.connectionClass = connectionClass;
    }

    @Override
    public void actionPerformed() {
        try {
            Object conn = connectionClass.newInstance();
            editorInteraction.createConnection(conn);
        } catch (InstantiationException | IllegalAccessException e1) {
            throw new IllegalArgumentException(connectionClass.getCanonicalName());
        }
    }
}
