package me.m56738.easyarmorstands.generator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A handwritten Markdown file with generated sections, which are surrounded by markers.
 */
final class DocsFile {
    private final Path path;
    private final String original;
    private String content;

    DocsFile(Path path) throws IOException {
        this.path = path;
        this.original = Files.readString(path).replace("\r\n", "\n");
        this.content = original;
    }

    DocsFile section(String name, Object value) {
        String startMarker = "<!-- generated:" + name + " -->\n";
        String endMarker = "<!-- /generated:" + name + " -->";
        int start = content.indexOf(startMarker);
        int end = content.indexOf(endMarker);
        if (start == -1 || end < start) {
            throw new GeneratorException(path + " doesn't contain the generated section " + name);
        }
        content = content.substring(0, start + startMarker.length()) + "\n" + value + "\n" + content.substring(end);
        return this;
    }

    boolean isOutdated() {
        return !content.equals(original);
    }

    void save() throws IOException {
        Files.writeString(path, content);
    }

    @Override
    public String toString() {
        return path.toString();
    }
}
