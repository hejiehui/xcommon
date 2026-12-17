package com.xrosstools.idea.gef.actions;

import com.google.gson.JsonObject;
import com.xrosstools.idea.gef.commands.Command;

public abstract class AbstractCodeGenerator extends Action {
    private static final String JAVA = ".java";
    private final String title;
    private String packageName;
    private String className;

    public AbstractCodeGenerator(String title) {
        this.title = title;
    }

    public abstract String getContent(String packageName, String fileName);

    public String getTitle() {
        return title;
    }

    public String getDefaultPackage() {
        return null;
    }

    public String getDefaultFileName() {
        return null;
    }

    /**
     * Allow subclass shows and collect additional information
     * @return if continue processing
     */
    public boolean additionalOptions(JavaFacade platformFacade) {return true;}

    public Command createCommand() {
        return createCommand(String.format("%s.%s", packageName, className));
    }

    public Command createCommand(String fullClassName) {
        return null;
    }

    @Override
    public void actionPerformed(JavaFacade platformFacade) {
        // ----- 第1步：显示包选择对话框（只选包，不调用 getDirectories）-----
        String selectedPackage = platformFacade.selectPackage(getDefaultPackage());
        if (selectedPackage == null) return;  // 用户取消

        // ----- 第2步：显示文件名输入对话框 -----
        String inputFileName = platformFacade.choseFileName(title, getDefaultFileName());

        if (inputFileName == null || inputFileName.isEmpty()) return;
        final String fileName = inputFileName.endsWith(JAVA) ? inputFileName : inputFileName + JAVA;

        // ----- 第3步：显示其他需选项的对话框-----
        if(!additionalOptions(platformFacade)) return;

        // ----- 第4步：生成内容、检查文件等）-----
        className = fileName.replace(JAVA, "");
        String fileContent = getContent(packageName, className);
        platformFacade.saveJavaFile(packageName, fileName, fileContent);
    }

    public boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    @Override
    public String getActionType(){
        return AbstractCodeGenerator.class.getSimpleName();
    }

    @Override
    public void setRequestParams(JsonObject params){
        params.addProperty(DEFAULT_FILE_NAME, getDefaultFileName());
        params.addProperty(DEFAULT_PACKAGE_NAME, getDefaultPackage());
        params.addProperty(DIALOG_TITLE, getTitle());
    }

    @Override
    public JsonObject actionPerformed(JsonObject params){
        if(!(params.has(CLASS_NAME) && params.has(PACKAGE_NAME)))
            return null;

        packageName = params.get(PACKAGE_NAME).getAsString();
        className = params.get(CLASS_NAME).getAsString();

        String content = getContent(packageName, className);
        actionPerformed();
        params.addProperty(GENERATED_CONTENT, content);
        return params;
    }


}
