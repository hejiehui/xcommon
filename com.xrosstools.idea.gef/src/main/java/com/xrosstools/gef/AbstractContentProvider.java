package com.xrosstools.gef;

import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.actions.CreateConnectionAction;
import com.xrosstools.idea.gef.actions.CreateModelAction;
import com.xrosstools.idea.gef.parts.AbstractTreeEditPart;
import com.xrosstools.idea.gef.parts.EditPart;
import com.xrosstools.idea.gef.util.IPropertySource;

import javax.swing.*;
import java.util.Collections;
import java.util.List;

public abstract class AbstractContentProvider<T extends IPropertySource> implements ContentProvider<T> {
    private EditorInteraction<T> editorInteraction;

    private ContextActionBuilder<T> contextActionBuilder;
    private ContextActionBuilder<T> outlineContextActionBuilder;

    public ContextActionBuilder<T> createContextActionBuilder() {
        return new ContextActionBuilder<>();
    }

    public ContextActionBuilder<T> createOutlineContextActionBuilder() {
        return new ContextActionBuilder<>();
    }

    @Override
    public void setEditorInteraction(EditorInteraction<T> editorInteraction){
        this.editorInteraction = editorInteraction;
    }

    @Override
    public EditorInteraction<T> getEditorInteraction(){
        return editorInteraction;
    }

    public Action createConnectionAction(String name, final Class<?> connectionClass, Icon icon) {
        Action createAction = new CreateConnectionAction(editorInteraction, connectionClass);
        createAction.setText(name);
        createAction.setTooltip("Create " + name);
        createAction.setIcon(icon);
        return createAction;
    }

    public Action createModelAction(String name, final Class<?> modelClass, Icon icon) {
        Action createAction = new CreateModelAction(editorInteraction, modelClass);
        createAction.setText(name);
        createAction.setTooltip("Create " + name);
        createAction.setIcon(icon);
        return createAction;
    }

    @Override
    public List<Action> getToolbarActions() {
        return Collections.emptyList();
    }

    public List<Action> getContextActions(EditPart editPart) {
        if (contextActionBuilder == null) {
            contextActionBuilder = createContextActionBuilder();
            editorInteraction.register(contextActionBuilder);
        }

        return contextActionBuilder.buildContextActions(editPart);
    }

    public List<Action> getOutlineContextActions(AbstractTreeEditPart editPart) {
        if (outlineContextActionBuilder == null) {
            outlineContextActionBuilder = createOutlineContextActionBuilder();
            editorInteraction.register(outlineContextActionBuilder);
        }

        return outlineContextActionBuilder.buildContextActions(editPart);
    }

    public <K extends ContentChangeListener<T>> K register(K listener) {
        editorInteraction.register(listener);
        return listener;
    }
}
