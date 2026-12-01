package com.xrosstools.gef;

import com.google.gson.JsonObject;
import com.xrosstools.gef.lsp.JsonEditorConstants;
import com.xrosstools.idea.gef.actions.JavaFacade;

/**
 * Cross-platform action
 */
public interface XAction extends JsonEditorConstants {
    /**
     * Do the actual logic with internal state
     */
    default void actionPerformed() {};

    /**
     * Do action in Java platform
     *
     * @param platformFacade all necessary tools for Java IDE
     */
    default void performAction(JavaFacade platformFacade) {actionPerformed();}

    /**
     * Get extra parameters for non-java platform to display for the action
     */
    default JsonObject getActionRequest(){return null;}

    /**
     * Extract and update internal state
     *
     * @param params
     * @return action result
     */
    default JsonObject actionPerformed(JsonObject params) {
        actionPerformed();
        return null;
    }
}
