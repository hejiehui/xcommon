package com.xrosstools.gef.lsp;

import com.google.gson.Gson;

public interface JsonEditorConstants {
    Gson GSON = new Gson();

    // Command list
    String INITIALIZE = "initialize";
    String HANDLE_INPUT_EVENT = "handleInputEvent";
    String SELECT_MODEL = "selectModel";
    String SELECT_TREE_NODE = "selectTreeNode";
    String SELECT_PALETTE = "selectPalette";
    String SELECT_TOOL = "selectTool";
    String SELECT_CONTEXT_MENU = "selectContextMenu";
    String PERFORM_ACTION = "performAction";
    String GET_TREE_NODE_CONTEXT_MENU = "getTreeNodeContextMenu";
    String UPDATE_PROPERTY = "updateProperty";

    String[] COMMANDS = new String[]{
            INITIALIZE,
            HANDLE_INPUT_EVENT,
            SELECT_MODEL, SELECT_TREE_NODE,
            SELECT_PALETTE, SELECT_TOOL, SELECT_CONTEXT_MENU, GET_TREE_NODE_CONTEXT_MENU,
            UPDATE_PROPERTY};

    // Event list
    String MOUSE_PRESSED = "MOUSE_PRESSED";
    String MOUSE_RELEASED = "MOUSE_RELEASED";
    String MOUSE_CLICKED = "MOUSE_CLICKED";
    String MOUSE_MOVED = "MOUSE_MOVED";
    String MOUSE_DRAGGED = "MOUSE_DRAGGED";
    String MOUSE_ENTERED = "MOUSE_ENTERED";
    String MOUSE_EXITED = "MOUSE_EXITED";
    String MOUSE_WHEEL = "MOUSE_WHEEL";
    String KEY_PRESSED = "KEY_PRESSED";
    String KEY_RELEASED = "KEY_RELEASED";
    String KEY_TYPED = "KEY_TYPED";

    // JSON keys for response
    String URI = "uri";
    String PALETTE = "palette";
    String TOOLBAR = "toolbar";
    String POPUP_MENU = "popupMenu";
    String MODEL_CONTENT = "modelContent";
    String ACTION_REQUEST = "actionRequest";
    String ACTION_RESULT = "actionResult";
    String GRAPHIC_MODEL = "graphicModel";
    String SELECTED_MODEL = "selectedModel";
    String OUTLINE_MODEL = "outlineModel";
    String SELECTED_FIGURE = "selectedFigure";

    // JSON keys for actions
    String ID = "id";
    String ACTION_TYPE = "actionType";
    String PARAMS = "params";

    String CATEGORY = "category";
    String VALUE = "value";
    String VALUES = "values";
    String LABEL = "label";
    String TOOLTIP = "tooltip";
    String ICON_ID = "iconId";
    String CHECKED = "checked";
    String SUB_ITEMS = "subItems";
    String IS_SEPARATOR = "isSeparator";
    String ENABLED = "enabled";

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

    String CONFIGURABLE_TYPES = "configurableTypes";
    String DEFINED_KEYS = "definedKeys";
    String TYPE_NAME = "typeName";
    String KEY_NAME = "keyName";

    String INITIAL_VALUE = "initialValue";
    String OPTIONS = "options";
    String SELECTED_OPTIONS = "selectedOptions";
    String OPTIONS_DIALOG_TITLE = "optionsDialogTitle";
    String OPTIONS_DIALOG_MESSAGE = "optionsDialogMessage";

    String SEARCH_RESULT = "searchResult";
}
