package com.xrosstools.idea.gef.actions;

import com.xrosstools.idea.gef.actions.tools.SearchModelAction;

import javax.swing.*;
import java.util.List;

public interface JavaFacade {
    List<String> getPropertyKeys(String implementation);
    List<ClassMember> getMethods(String implementation);

    void showErrorDialog(String dialogTitle, String dialogMessage);
    String showInputDialog(String dialogTitle, String dialogMessage, Icon icon, String initialValue);
    List<String> showOptionsDialog(String dialogTitle, String dialogMessage, String[] options);
    void showFoundDialog(List<SearchModelAction.Entry> found);

    String assignImpl(String currentImpl);
    void openImpl(String implementation);

    String selectPackage(String packageName);
    String choseFileName(String dialogTitle, String defaultName);

    void saveJavaFile(String packageName, String fileName, String fileContent);

    void saveAsPNG();
}
