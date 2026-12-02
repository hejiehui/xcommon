package com.xrosstools.idea.gef.actions;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CodeGenHelper {
    public static final String RESOURCES_MARK = "/resources/";

    public static StringBuffer getTemplate(String filePath, Class helperClass){
        StringBuffer codeBuf = new StringBuffer();

        BufferedReader reader = new BufferedReader(new InputStreamReader(helperClass.getResourceAsStream(filePath)));
        String line;
        try {
            while((line = reader.readLine()) != null)
                codeBuf.append(line).append('\n');
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
            try {
                reader.close();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        }
        return codeBuf;
    }

    public static void appendDesc(StringBuffer buf, String template, String desc) {
        if(desc != null && desc.length() > 0) {
            buf.append(String.format(template, desc));
        }
    }

    public static void replace(StringBuffer codeBuf, String replacementMark, String replacement){
        int start;
        while((start = codeBuf.indexOf(replacementMark)) >= 0) {
            codeBuf.replace(start, start + replacementMark.length(), replacement);
        }
    }

    public static String toConstantName(String label) {
        label = label.toUpperCase();
        return label.contains(" ") ? label.replace(' ', '_') : label;
    }

    public static String toClassName(String label) {
        label = label.replace('_', ' ');

        StringBuffer clazz = new StringBuffer();
        for(String s: label.split(" ")) {
            clazz.append(capitalize(s));
        }
        return clazz.toString();
    }

    public static String fileToClassName(String name) {
        return toClassName(name.replace('_', ' '));
    }

    public static String capitalize(String label) {
        char[] charArray = label.toCharArray();
        if (charArray.length > 0) {
            charArray[0] = Character.toUpperCase(charArray[0]);
        }
        return new String(charArray);
    }

    public static String getValue(String value) {
        return value == null? "" : value;
    }


    public static String getFileName(String uri) {
        String fullFileName;
        try {
            fullFileName = Paths.get(new URI(uri)).getFileName().toString();
        } catch (Exception e) {
            System.err.println("Failed to parse URI, fallback to string split: " + e.getMessage());
            String[] parts = uri.split("/");
            fullFileName = parts[parts.length - 1];
        }

        int dotIndex = fullFileName.lastIndexOf('.');
        return dotIndex > 0 ? fullFileName.substring(0, dotIndex) : fullFileName;
    }

    public static String getModelPath(String uri) {
        String fullPath;
        try {
            Path path = Paths.get(new URI(uri));
            fullPath = path.toString().replace("\\", "/");
        } catch (Exception e) {
            // 在极端情况下的兜底（直接作为字符串处理）
            fullPath = uri.replace("\\", "/");
        }
        int index = fullPath.lastIndexOf(RESOURCES_MARK);
        if (index != -1)
            return fullPath.substring(index + RESOURCES_MARK.length());

        throw new IllegalArgumentException("Failed to parse URI, no " + RESOURCES_MARK + " is found in URI " + uri );
    }
}
