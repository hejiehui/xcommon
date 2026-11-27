package com.xrosstools.idea.gef;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.vfs.VirtualFile;
import com.xrosstools.gef.GefIcons;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.gef.ContentChangeListener;
import com.xrosstools.idea.gef.util.IPropertySource;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashMap;

public abstract class AbstractPanelContentProvider<T extends IPropertySource> implements PanelContentProvider<T>, PropertyChangeListener {
    private VirtualFile virtualFile;
    private EditorPanel<T> editorPanel;

    public AbstractPanelContentProvider(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
    }

    public VirtualFile getFile() {
        return virtualFile;
    }

     public <K extends ContentChangeListener> K register(K listener) {
        editorPanel.register(listener);
        return listener;
    }

    @Override
    public void setEditorPanel(EditorPanel<T> editorPanel) {
        this.editorPanel = editorPanel;
    }

    @Override
    public EditorPanel<T> getEditorPanel() {
        return editorPanel;
    }

    @Override
    public ContextMenuProvider getContextMenuProvider() {
        return ContextMenuProvider.DEFAULT_PROVIDER;
    }

    @Override
    public ContextMenuProvider getOutlineContextMenuProvider() {
        return ContextMenuProvider.DEFAULT_PROVIDER;
    }

    @Override
    public void preBuildRoot(){}

    @Override
    public void postBuildRoot(){}

    //TODO to be removed in the future
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
    }

    public void createConnection(Object connModel){
        editorPanel.createConnection(connModel);
    }

    public void createModel(Object model){
        editorPanel.createModel(model);
    }

    /**
     * This is just an adapter method for backward compatible of xdecision and xstate editor.
     * It will be removed from future release
     */
    @Override
    public ActionGroup createToolbar() {
        DefaultActionGroup actionGroup = new DefaultActionGroup();
        JToolBar  toolbar = new JToolBar ();
        toolbar.setFloatable(false);
        buildToolbar(toolbar);

        for(Component c: toolbar.getComponents()){
            if(c instanceof JButton) {
                JButton b = (JButton)c;
                actionGroup.add(createToolbarAction((Action) b.getActionListeners()[0], b.getIcon(), b.getToolTipText()));
            }

            if(c instanceof JToolBar.Separator) {
                actionGroup.addSeparator();
            }
        }
        return actionGroup;
    }

    /**
     * This method is moved up from old PanelContentProvider for backward compatible of xdecision and xstate editor.
     * It will be removed from future release
     */
    @Deprecated
    public void buildToolbar(JToolBar toolbar) {}

    public AnAction createToolbarAction(Action action, Icon icon, String tooltip) {
        attachExecutor(action);
        return new AnActionAdapter(tooltip, tooltip, icon, action);
    }

    @Deprecated
    public JButton createToolbarButton(Action action, Icon icon, String tooltip) {
        JButton btn = new JButton(icon);
        btn.setToolTipText(tooltip);
        btn.setContentAreaFilled(false);
        btn.addActionListener(attachExecutor(action));
        btn.setSize(new Dimension(32, 32));
        btn.setPreferredSize(new Dimension(32, 32));
        return btn;
    }

    public JButton createPaletteButton(Action action, Icon icon, String tooltip) {
        JButton btn = new JButton(tooltip, icon);
        btn.setContentAreaFilled(false);
        btn.addActionListener(attachExecutor(action));
        return btn;
    }

    public ActionListener attachExecutor(Action action) {
        if(action instanceof Action)
            ((Action)action).setExecutor(editorPanel.getEditorInteraction());
        return e -> action.actionPerformed();
    }

    private HashMap<String, Icon> iconMap = new HashMap<>();
    public Icon getIconById(String id) {
        if(iconMap.containsKey(id)) return iconMap.get(id);

        Icon icon = GefIcons.getIcon(id, this.getClass());
        iconMap.put(id, icon);
        return icon;
    }
}
