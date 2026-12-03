package com.xrosstools.gef.lsp;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.xrosstools.gef.*;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.idea.gef.commands.PropertyChangeCommand;
import com.xrosstools.idea.gef.figures.Connection;
import com.xrosstools.idea.gef.figures.Figure;
import com.xrosstools.idea.gef.parts.AbstractTreeEditPart;
import com.xrosstools.idea.gef.actions.tools.ExportPngAction;
import com.xrosstools.idea.gef.actions.tools.RedoAction;
import com.xrosstools.idea.gef.actions.tools.SearchModelAction;
import com.xrosstools.idea.gef.actions.tools.UndoAction;
import com.xrosstools.idea.gef.util.IPropertyDescriptor;
import com.xrosstools.idea.gef.util.IPropertySource;

import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.List;

// For client like VS Code, Eclipse, etc
public class JsonEditorFacade<T extends IPropertySource> implements EditorFacade<T>, JsonEditorConstants {
    private EditorInteraction<T> editorInteraction;
    private ContentProvider<T> provider;

    private final String uri;

    private Map<String, Action> paletteItems = new HashMap<>();
    private Map<String, Action> toolbarItems = new HashMap<>();
    private Map<String, Action> menuItems = new HashMap<>();

    private Map<Icon, String> iconMap;
    private Map<String, String> iconDataCache = new HashMap<>();

    private ActionConverter actionConverter;

    // 暂存数据
    private Figure rootFigure;
    private Object selectedModel;

    private Figure insertionTarget;

    private String tooltipText;
    private String modelToSave;
    private String lastMModelSaved;
    private List<Action> popupMenu;

    private JsonObject actionRequest;
    private JsonObject actionResult;

    private String curCommand;
    private String curEventType;

    public JsonEditorFacade(String uri, String content, ContentProvider<T> provider) throws Exception {
        this.uri = uri;
        this.provider = provider;
        iconMap = initIconMap();

        editorInteraction = new EditorInteraction<T>(this, provider, iconMap);
        editorInteraction.setModel(provider.convert(content));

        this.actionConverter = new ActionConverter();
        actionConverter.initialize(iconMap);
    }

    public void contentChanged(String content) {
        try {
            if(content.equals(lastMModelSaved))
                return;

            editorInteraction.setModel(provider.convert(content));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Map<Icon, String> initIconMap() {
        Map<Icon, String> iconMap = getDefaultIconMap();

        loadIconAsDataUri(UndoAction.ID, this.getClass());
        loadIconAsDataUri(RedoAction.ID, this.getClass());
        loadIconAsDataUri(SearchModelAction.ID, this.getClass());
        loadIconAsDataUri(ExportPngAction.ID, this.getClass());

        for (String iconId : iconMap.values()) {
            loadIconAsDataUri(iconId, getClass());
        }

        Map<Icon, String> additionalIconMap = provider.getIconMap();
        if (additionalIconMap.isEmpty()) return iconMap;

        for (String iconId : additionalIconMap.values()) {
            loadIconAsDataUri(iconId, provider.getClass());
        }

        iconMap.putAll(additionalIconMap);
        return iconMap;
    }

    private JsonArray initPalette() {
        return actionConverter.convert(paletteItems, provider.getPaletteItems());
    }

    private JsonArray initToolbar() {
        JsonArray toolbar = new JsonArray();
        List<Action> tools = new ArrayList<>(provider.getToolbarItems());
        tools.add(new UndoAction(editorInteraction));
        tools.add(new RedoAction(editorInteraction));
//        toolbar.add(ControlItem.convert(toolbarItems, new SearchModelAction(editorInteraction)));
//        toolbar.add(convert(new ExportPngAction(this)));
        return actionConverter.convert(toolbarItems, tools);

    }

    private JsonObject initialize() {
        updateSelectedModel(editorInteraction.getModel());
        updateRootFigure(editorInteraction.getRoot().getFigure());

        JsonObject response = getLastResponse();
        if (response == null) {
            response = new JsonObject();
        }
        response.addProperty("uri", uri);

        response.add(PALETTE, initPalette());
        response.add(TOOLBAR, initToolbar());
        response.add("icons", buildIconMap());

        return response;
    }

    /**
     * 构建 iconId -> data URI 的映射。
     */
    private JsonObject buildIconMap() {
        JsonObject icons = new JsonObject();

        for (String iconId : iconMap.values()) {
            icons.addProperty(iconId, iconDataCache.get(iconId));
        }

        return icons;
    }

    private Map<Icon, String> getDefaultIconMap() {
        Map<Icon, String> iconMap = new HashMap<>();

        iconMap.put(GefIcons.Undo, UndoAction.ID);
        iconMap.put(GefIcons.Redo, RedoAction.ID);
        iconMap.put(GefIcons.SEARCH, SearchModelAction.ID);
        iconMap.put(GefIcons.EXPORT_PNG, ExportPngAction.ID);

        return iconMap;
    }

    public synchronized JsonObject execute(String command, JsonObject parameters) {
        try {
            curCommand = command;
            switch (command) {
                case INITIALIZE:
                    return initialize();
                case SELECT_MODEL:
                    selectModel(parameters.get(ID).getAsString());
                    break;
                case SELECT_TREE_NODE:
                    selectTreeNode(parameters.get(ID).getAsString());
                    break;
                case SELECT_PALETTE:
                    performAction(paletteItems, parameters.get(ID).getAsString(), getParams(parameters));
                    break;
                case SELECT_TOOL:
                    performAction(toolbarItems, parameters.get(ID).getAsString(), getParams(parameters));
                    break;
                case SELECT_CONTEXT_MENU:
                    performAction(menuItems, parameters.get(ID).getAsString(), getParams(parameters));
                    break;
                case PERFORM_ACTION:
                    performAction(parameters.get(ID).getAsString(), getParams(parameters));
                    break;
                case GET_TREE_NODE_CONTEXT_MENU:
                    getTreeNodeContextMenu(parameters.get(ID).getAsString());
                    break;
                case UPDATE_PROPERTY:
                    updateProperty(
                            parameters.get(CATEGORY) == null ? null : parameters.get(CATEGORY).getAsString(),
                            parameters.get(ID).getAsString(),
                            parameters.get(VALUE).getAsString());
                    break;
                case HANDLE_INPUT_EVENT:
                    handleInputEvent(parameters.get("eventType").getAsString(), parameters.get("data").getAsJsonObject());
                    break;
                default:
                    throw new IllegalArgumentException("Unknown command: " + command);
            }
            return getLastResponse();
        } catch (Throwable e) {
            log(e.getMessage());
            e.printStackTrace(System.err);
            throw e;
        }
    }

    private void handleInputEvent(String eventType, JsonObject data) {
        curEventType = eventType;
        switch (eventType) {
            case MOUSE_PRESSED:
                editorInteraction.mousePressed(toMouseEventData(data));
                break;
            case MOUSE_RELEASED:
                editorInteraction.mouseReleased(toMouseEventData(data));
                break;
            case MOUSE_CLICKED:
                actionRequest = editorInteraction.mouseClicked(toMouseEventData(data));
                break;
            case MOUSE_MOVED:
                editorInteraction.mouseMoved(toMouseEventData(data));
                break;
            case MOUSE_DRAGGED:
                editorInteraction.mouseDragged(toMouseEventData(data));
                break;
            case MOUSE_ENTERED:
                editorInteraction.mouseEntered(toMouseEventData(data));
                break;
            case MOUSE_EXITED:
                editorInteraction.mouseExited(toMouseEventData(data));
                break;
            case MOUSE_WHEEL:
                editorInteraction.mouseWheelMoved(toMouseEventData(data));
                break;
            case KEY_PRESSED:
                editorInteraction.keyPressed(toKeyEventData(data));
                break;
            case KEY_RELEASED:
                editorInteraction.keyReleased(toKeyEventData(data));
                break;
            case KEY_TYPED:
                editorInteraction.keyTyped(toKeyEventData(data));
                break;
            default:
                log("eventType == null");
        }
    }

    private void selectModel(String id) {
        Object model = editorInteraction.getRoot().findEditPartById(id).getModel();
        editorInteraction.selectModel(model);
    }

    private void selectTreeNode(String id) {
        log("selectTreeNode: " + id);
        Object model = editorInteraction.getTreeRoot().findEditPartById(id).getModel();
        editorInteraction.selectTreeModel(model);
    }

    private void performAction(String id, JsonObject params) {
        if(editorInteraction.getLastSelected().getPart() != null && !editorInteraction.getLastSelected().getPart().getId().equals(id))
            actionResult = editorInteraction.getLastSelected().getPart().actionPerformed(params);
    }

    private void performAction(Map<String, Action> actionMap, String id, JsonObject params) {
        if(actionMap.containsKey(id)) {
            Action action = actionMap.get(id);
            action.setExecutor(editorInteraction);
            actionResult = action.actionPerformed(params);
            if (actionResult != null)
                actionResult.addProperty(ACTION_TYPE, action.getActionType());
        }
    }

    private static JsonObject getParams(JsonObject parameters) {
        return parameters.get(PARAMS) == null ? new JsonObject() : parameters.get(PARAMS).getAsJsonObject();
    }

    private void getTreeNodeContextMenu(String id) {
        AbstractTreeEditPart treePart = (AbstractTreeEditPart) editorInteraction.getTreeRoot().findEditPartById(id);
        showContextMenu(-1, -1, editorInteraction.getOutlineContextMenuItems(treePart));
    }

    private void updateProperty(String cat, String id, String valueText) {
        IPropertyDescriptor descriptor = cat == null ? ((IPropertySource)selectedModel).getPropertyDescriptor(id) : ((IPropertySource)selectedModel).getPropertyDescriptor(cat, id);
        Object value = descriptor.convertToProperty(valueText);

        log("updateProperty: " + cat + "/" + id + " /" + value) ;
        PropertyChangeCommand cmd = cat == null ?
                new PropertyChangeCommand((IPropertySource) selectedModel, id, value) :
                new PropertyChangeCommand((IPropertySource) selectedModel, cat, id, value);
        editorInteraction.execute(cmd);
    }

    @Override
    public synchronized void setToolTipText(String tooltip) {
        this.tooltipText = tooltip;
    }

    @Override
    public synchronized void updateRootFigure(Figure rootFigure) {
//        log("updateRootFigure: " + rootFigure.getId());
//        this.rootFigure = rootFigure;
    }

    @Override
    public synchronized void updateSelectedFigure(Figure selectedFigure) {
//        this.rootFigure = editorInteraction.getRoot().getFigure();
    }

    @Override
    public synchronized void updateSelectedModel(Object model) {
        this.selectedModel = model;
    }

    @Override
    public synchronized void updateFeedbackFigure(Figure feedbackFigure) {
    }

    public synchronized void refreshVisual() {
//        log("refreshVisual");
    }

    public synchronized JsonObject getLastResponse() {
        // 构建完整响应 JSON
        JsonObject response = new JsonObject();
        response.addProperty(URI, uri);

        // 根图形（完整图形树）
        if (showRootFigure()) {
            response.add(GRAPHIC_MODEL, getRootFigure());
        }

        // Tree outline
        response.add(OUTLINE_MODEL, GSON.toJsonTree(convert(editorInteraction.getTreeRoot())));

        // 选中的图形（可选）
        response.add(SELECTED_FIGURE, getSelected());

        // 选中的业务模型（用于属性面板）
        if (selectedModel instanceof IPropertySource) {
            response.add(SELECTED_MODEL, GSON.toJsonTree(PropertyItem.convert((IPropertySource) selectedModel)).getAsJsonArray());
        }

        getFeedback(response);

        // Tooltip（可选）
        if (tooltipText != null) {
            response.addProperty(TOOLTIP, tooltipText);
        }

        // Context Menu
        if (popupMenu != null) {
            response.add(POPUP_MENU, actionConverter.convert(menuItems, popupMenu));
        }

        // Model content
        if (modelToSave != null) {
            response.addProperty(MODEL_CONTENT, modelToSave);
        }

        if (actionRequest != null) {
            response.add(ACTION_REQUEST, actionRequest);
        }

        if (actionResult != null) {
            response.add(ACTION_RESULT, actionResult);
        }

        // 清空暂存（避免重复发送旧数据）
        clearCache();

        return response;
    }

    private boolean showRootFigure() {
        if (curCommand != null && !curCommand.equalsIgnoreCase(HANDLE_INPUT_EVENT))
            return true;

        boolean result = !(curEventType == null ||
                curEventType.equalsIgnoreCase(MOUSE_MOVED) ||
                curEventType.equalsIgnoreCase(MOUSE_ENTERED) ||
                curEventType.equalsIgnoreCase(MOUSE_EXITED) ||
                curEventType.equalsIgnoreCase(MOUSE_WHEEL));
//        if (result) {
//            log("curEventType: " + curEventType);
//        }
        return result;
    }

    private JsonObject getRootFigure() {
        rootFigure = editorInteraction.getRoot().getFigure();
        Dimension size = rootFigure.getPreferredSize();
        rootFigure.setSize(size);
        size.height += 100;
        return rootFigure.getGraphicModel();
    }

    private void getFeedback(JsonObject response) {
        if (!isFeedback) return;

        response.addProperty("selectableSource", editorInteraction.getLastSelectableSource() == null ? null : editorInteraction.getLastSelectableSource().getId());
        response.addProperty("selectableTarget", editorInteraction.getLastSelectableTarget() == null ? null : editorInteraction.getLastSelectableTarget().getId());

        if (editorInteraction.getLastHover() != null) {
            insertionTarget = editorInteraction.getLastHover();
            response.addProperty("insertionTarget", insertionTarget == null ? null : insertionTarget.getId());
//            log("insertionTarget");
            if (insertionTarget != null && editorInteraction.getInsertionPoint() != null) {
                JsonObject location = new JsonObject();
                Point insertionPoint = editorInteraction.getInsertionPoint();
                location.addProperty("x", insertionPoint.getX());
                location.addProperty("y", insertionPoint.getY());
                response.add("insertionPoint", location);
//                log("insertionPoint");
            }
        }
    }

    private JsonObject getSelected() {
        Figure lastSelected = editorInteraction.getLastSelected();
        if (lastSelected == null)
            return null;

        if (lastSelected instanceof Connection) {
            log("Connection");
            return lastSelected.getGraphicModel();
        }

        if (lastSelected.getMoveFeedbackLocation() != null) {
            JsonObject selected = new JsonObject();
            selected.addProperty("id", lastSelected.getId());

            JsonObject feedbackLocation = new JsonObject();
            Point moveFeedbackLocation = lastSelected.getMoveFeedbackLocation();
            feedbackLocation.addProperty("x", moveFeedbackLocation.x);
            feedbackLocation.addProperty("y", moveFeedbackLocation.y);
            selected.add("moveFeedbackLocation", feedbackLocation);

            log("selected");
            return selected;
        }

        return null;
    }

    @Override
    public synchronized void save(T model) {
        try {
            modelToSave = provider.convert(model);
            lastMModelSaved = modelToSave;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized void showContextMenu(int x, int y, List<Action> actions) {
        this.popupMenu = actions;
        menuItems.clear();
    }

    /**
     * 清除暂存数据（在 refreshVisual 中调用，避免重复发送）
     */
    private void clearCache() {
        curEventType = null;
        curCommand = null;
        tooltipText = null;
        rootFigure = null;
//        selectedModel  = null;
        modelToSave = null;
        popupMenu = null;
        actionResult = null;
        actionRequest = null;
    }

    // 如果需要保存模型，可以提供一个外部注入的保存函数
    // private void saveModel(String uri, Object model) { ... }
    // TODO simplify the data mapping
    private MouseEventData toMouseEventData(JsonObject data) {
        MouseEventData e = new MouseEventData();
        e.setId(getEventId(data.get("type").getAsString()));
        e.setX(data.get("x").getAsInt());
        e.setY(data.get("y").getAsInt());
        e.setClickCount(data.get("clickCount").getAsInt());
        e.setButton(data.get("button").getAsInt());
        e.setModifiersEx(data.get("modifiersEx").getAsInt());
        e.setPopupTrigger(data.get("popupTrigger").getAsBoolean());
        e.setWhen(data.get("when").getAsLong());
        return e;
    }

    private KeyEventData toKeyEventData(JsonObject data) {
        KeyEventData e = new KeyEventData();
        e.setId(getEventId(data.get("type").getAsString()));
        e.setKeyCode(data.get("keyCode").getAsInt());
        e.setKeyChar(data.get("keyChar").getAsString().charAt(0));
        e.setModifiersEx(data.get("modifiersEx").getAsInt());
        e.setWhen(data.get("when").getAsLong());
        e.setKey(data.get("key").getAsString().toLowerCase());
        return e;
    }

    private int getEventId(String type) {
        switch (type) {
            case MOUSE_PRESSED:
                return MouseEventData.MOUSE_PRESSED;
            case MOUSE_RELEASED:
                return MouseEventData.MOUSE_RELEASED;
            case MOUSE_CLICKED:
                return MouseEventData.MOUSE_CLICKED;
            case MOUSE_MOVED:
                return MouseEventData.MOUSE_MOVED;
            case MOUSE_DRAGGED:
                return MouseEventData.MOUSE_DRAGGED;
            case MOUSE_ENTERED:
                return MouseEventData.MOUSE_ENTERED;
            case MOUSE_EXITED:
                return MouseEventData.MOUSE_EXITED;
            case MOUSE_WHEEL:
                return MouseEventData.MOUSE_WHEEL;
            case KEY_PRESSED:
                return KeyEventData.KEY_PRESSED;
            case KEY_RELEASED:
                return KeyEventData.KEY_RELEASED;
            case KEY_TYPED:
                return KeyEventData.KEY_TYPED;
            default:
                return -1;
        }
    }

    private void loadIconAsDataUri(String iconId, Class<?> clazz) {
        if (iconDataCache.containsKey(iconId)) return;

        String dataUri = null;
        String path = "/icons/" + iconId + ".png";
        try (InputStream is = clazz.getResourceAsStream(path)) {
            byte[] bytes = readAllBytes(is);
            dataUri = "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            System.err.println("=== icon load failed: " + path + " -> " + e.getMessage());
        }

        iconDataCache.put(iconId, dataUri);
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(8192);
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        return baos.toByteArray();
    }

    static class PropertyItem {
        String category;
        String id;
        String label;
        Object value;
        boolean hasOptions;
        String[] options;
        boolean isIndexValue;

        public static List<PropertyItem> convert(IPropertySource propertySource) {
            List<PropertyItem> items = new ArrayList<>();
            for (IPropertyDescriptor descriptor : propertySource.getPropertyDescriptors()) {
                PropertyItem item = new PropertyItem();

                item.category = descriptor.getCategory();
                item.id = descriptor.getId().toString();
                item.label = descriptor.getLabel();
                Object value = item.category == null ? propertySource.getPropertyValue(item.id) : propertySource.getPropertyValue(item.category, item.id);
                item.value = descriptor.getDisplayText(value);

                item.hasOptions = descriptor.hasOptions();
                item.options = descriptor.getDisplayOptions();
                items.add(item);
            }

            return items;
        }
    }

    static class TreeItem {
        String id;
        String label;
        String iconId;
        List<TreeItem> children = new ArrayList<>();
    }

    private TreeItem convert(AbstractTreeEditPart treeNode) {
        TreeItem item = new TreeItem();
        item.id = treeNode.getId();
        item.label = treeNode.getText();
        item.iconId = iconMap.get(treeNode.getImage());

        for (Object child : treeNode.getChildren()) {
            item.children.add(convert((AbstractTreeEditPart) child));
        }
        return item;
    }

    public static void log(String message) {
        if (message != null && !message.startsWith("setToolTipText"))
            System.err.println(message);
    }

    private final boolean isFeedback = false;
}