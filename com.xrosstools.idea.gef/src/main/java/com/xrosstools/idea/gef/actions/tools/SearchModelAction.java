package com.xrosstools.idea.gef.actions.tools;

import com.google.gson.JsonObject;
import com.xrosstools.gef.lsp.JsonEditorFacade;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.gef.GefIcons;
import com.xrosstools.gef.EditorInteraction;
import com.xrosstools.idea.gef.actions.JavaFacade;
import com.xrosstools.idea.gef.parts.AbstractTreeEditPart;
import com.xrosstools.idea.gef.util.IPropertyDescriptor;
import com.xrosstools.idea.gef.util.IPropertySource;

import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class SearchModelAction extends Action {
    public static final String ID = "search";
    public static final String NAME = "Search";
    private static final String MESSAGE = "Text";
    private static final String NODE_SEPARATOR = "/";

    private EditorInteraction editorInteraction;
    public SearchModelAction(EditorInteraction editorInteraction) {
        setText(NAME);
        setTooltip("Search in model");
        setIcon(GefIcons.SEARCH);
        this.editorInteraction = editorInteraction;
    }

    @Override
    public void actionPerformed(JavaFacade platformFacade) {
        String keyword = platformFacade.showInputDialog(NAME, MESSAGE, GefIcons.SEARCH, "");

        if (keyword == null) return;

        List<Entry> found = new ArrayList<>();
        search(keyword, found, "", editorInteraction.getTreeRoot(), false);
        if(found.isEmpty())
            platformFacade.showErrorDialog("Error", "No model found");
        else
            platformFacade.showFoundDialog(found);
    }

    public void setRequestParams(JsonObject params) {
        params.addProperty(DIALOG_TITLE, "Search");
        params.addProperty(DIALOG_MESSAGE, "Please enter keyword");
        params.addProperty(INITIAL_VALUE, "");
    }

    public JsonObject actionPerformed(JsonObject params) {
        if(!params.has(INPUT_VALUE))
            return null;

        String keyword = params.get(INPUT_VALUE).getAsString();
        JsonObject result = new JsonObject();
        List<Entry> found = new ArrayList<>();
        search(keyword, found, "", editorInteraction.getTreeRoot(), true);
        if(found.isEmpty()) {
            result.addProperty(DIALOG_TITLE, "Error");
            result.addProperty(DIALOG_MESSAGE, "No model found");
        } else {
            result.addProperty(DIALOG_TITLE, "Search result");
            result.addProperty(DIALOG_MESSAGE, "Keyword: " + keyword);
            result.add(SEARCH_RESULT, JsonEditorFacade.GSON.toJsonTree(found));
        }

        return result;
    }

    private void search(String text, List<Entry> found, String parent, AbstractTreeEditPart part, boolean byId) {
        if(part == null)
            return;

        parent += part.getText();
        Object model = part.getModel();
        if(model instanceof IPropertySource) {
            String props = matchProperties(text, (IPropertySource)model);
            if(props != null) {
                Entry entry = new Entry();
                entry.model = byId ? part.getId() : model;
                entry.name = parent + props;
                found.add(entry);
            }
        }

        parent += NODE_SEPARATOR;
        for(Object child: part.getChildren()) {
            if(child != null && child instanceof AbstractTreeEditPart)
                search(text, found, parent, (AbstractTreeEditPart)child, byId);
        }
    }

    private String matchProperties(String text, IPropertySource model) {
        List<String> props = new ArrayList<>();
        for(IPropertyDescriptor descriptor: model.getPropertyDescriptors()){
            String category = descriptor.getCategory();
            Object value = category == null ? model.getPropertyValue(descriptor.getId()) : model.getPropertyValue(category, descriptor.getId());
            if(value != null && value.toString().contains(text)) {
                String id = descriptor.getId().toString();
                if(category == null)
                    props.add(id);
                else
                    props.add(String.format("%s.%s", category, id));
            }
        }

        return props.size() == 0 ? null : props.toString();
    }

    public static class Entry {
        public String name;
        public Object model;
        public String toString() {
            return name;
        }
    }
}
