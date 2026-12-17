package com.xrosstools.idea.gef;

import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.xrosstools.idea.gef.actions.Action;
import com.xrosstools.gef.ContentProvider;
import com.xrosstools.idea.gef.actions.CommandExecutor;
import com.xrosstools.idea.gef.actions.JavaFacade;
import com.xrosstools.idea.gef.parts.EditPartFactory;
import com.xrosstools.idea.gef.util.IPropertySource;

import javax.swing.*;
import java.awt.event.ActionListener;

public class PanelContentProviderAdapter<T extends IPropertySource> extends AbstractPanelContentProvider<T> {
    private EditorPanel<T> editorPanel;
    private CommandExecutor commandExecutor;

    private JavaFacade javaFacade;
    private ContentProvider<T> contentProvider;
    private Project project;
    private T diagram;

    public PanelContentProviderAdapter(Project project, VirtualFile virtualFile, ContentProvider<T> contentProvider) {
        super(virtualFile);
        this.project = project;
        this.contentProvider = contentProvider;
    }

    @Override
    public void setEditorPanel(EditorPanel<T> editorPanel) {
        this.editorPanel = editorPanel;
        commandExecutor = editorPanel.getEditorInteraction();
        javaFacade = new IdeaPlatformFacade(project, editorPanel);
    }

    @Override
    public T getContent() throws Exception {
        Document document = FileDocumentManager.getInstance().getDocument(getFile());

        diagram = contentProvider.convert(document.getText());
        //diagramChanged();
        return diagram;
    }

    @Override
    public void saveContent() throws Exception {
        String contentStr = contentProvider.convert(diagram);
        getFile().setBinaryContent(contentStr.getBytes(getFile().getCharset()));
    }

    @Override
    public void buildPalette(JPanel palette) {
        for (Action action : contentProvider.getPaletteActions()) {
            palette.add(createPaletteButton(action));
        }
    }

    public JButton createPaletteButton(Action action) {
        action.setExecutor(commandExecutor);
        JButton btn = new JButton(action.getTooltip(), action.getIcon());
        btn.setContentAreaFilled(false);
        btn.addActionListener(e -> action.actionPerformed(javaFacade));
        return btn;
    }

    @Override
    public ActionGroup createToolbar() {
        DefaultActionGroup actionGroup = new DefaultActionGroup();
        for (Action action : contentProvider.getToolbarActions()) {
            if(action == Action.SEPARATOR) {
                actionGroup.addSeparator();
            }

            actionGroup.add(createToolbarAction(action, action.getIcon(), action.getTooltip()));
        }
        return actionGroup;
    }

    @Override
    public ContextMenuProvider getContextMenuProvider() {
        // edit panel won't use it
        return null;
    }

    @Override
    public ContextMenuProvider getOutlineContextMenuProvider() {
        return null;
    }

    // TODO check instance consistent
    @Override
    public EditPartFactory createEditPartFactory() {
        return contentProvider.createEditPartFactory();
    }

    @Override
    public EditPartFactory createTreePartFactory() {
        return contentProvider.createTreePartFactory();
    }
}
