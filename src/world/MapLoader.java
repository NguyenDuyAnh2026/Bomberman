package world;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Đọc bản đồ từ resources, có hỗ trợ chạy trực tiếp trong IDE. */
public final class MapLoader {
    private MapLoader() {
    }

    public static char[][] loadMap(String mapPath) {
        String resourcePath = mapPath.replace('\\', '/');
        if (resourcePath.startsWith("resources/")) {
            resourcePath = resourcePath.substring("resources/".length());
        }
        if (resourcePath.startsWith("/")) {
            resourcePath = resourcePath.substring(1);
        }

        InputStream stream = MapLoader.class.getClassLoader()
                .getResourceAsStream(resourcePath);

        // Fallback khi chạy trực tiếp từ thư mục project, không qua Maven.
        if (stream == null) {
            File file = new File("resources", resourcePath);
            if (!file.isFile()) {
                throw new IllegalArgumentException(
                        "Không tìm thấy bản đồ: " + resourcePath
                        + ". Hãy kiểm tra thư mục resources/map.");
            }
            try {
                stream = Files.newInputStream(file.toPath());
            } catch (IOException e) {
                throw new IllegalStateException("Không đọc được bản đồ: " + file, e);
            }
        }

        List<char[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isEmpty()) {
                    rows.add(line.toCharArray());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc bản đồ: " + resourcePath, e);
        }

        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Bản đồ rỗng: " + resourcePath);
        }

        int width = rows.get(0).length;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).length != width) {
                throw new IllegalArgumentException(
                        "Bản đồ không đồng đều số cột tại dòng " + (i + 1)
                        + ": " + resourcePath);
            }
        }
        return rows.toArray(new char[0][]);
    }
}
