package com.xrosstools.gef.lsp;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;

public class IconLoader {
    public static void loadIconAsDataUri(Map<String, String> iconDataCache, String iconId, Class<?> clazz) {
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
}
