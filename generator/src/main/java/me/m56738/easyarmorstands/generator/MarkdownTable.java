package me.m56738.easyarmorstands.generator;

import java.util.ArrayList;
import java.util.List;

public final class MarkdownTable {
    private final List<List<String>> rows = new ArrayList<>();

    public MarkdownTable(String... header) {
        rows.add(List.of(header));
    }

    public static String code(String value) {
        return "`" + value + "`";
    }

    public static String codeOrEmpty(String value) {
        return value.isEmpty() ? "*empty*" : code(value);
    }

    public void row(String... cells) {
        if (cells.length != rows.getFirst().size()) {
            throw new IllegalArgumentException("Wrong number of cells");
        }
        List<String> row = new ArrayList<>();
        for (String cell : cells) {
            row.add(cell.replace("|", "\\|"));
        }
        rows.add(row);
    }

    @Override
    public String toString() {
        int[] widths = new int[rows.getFirst().size()];
        for (List<String> row : rows) {
            for (int i = 0; i < widths.length; i++) {
                widths[i] = Math.max(widths[i], row.get(i).length());
            }
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < rows.size(); i++) {
            for (int j = 0; j < widths.length; j++) {
                String cell = rows.get(i).get(j);
                builder.append("| ").append(cell).repeat(' ', widths[j] - cell.length() + 1);
            }
            builder.append("|\n");
            if (i == 0) {
                for (int width : widths) {
                    builder.append('|').repeat('-', width + 2);
                }
                builder.append("|\n");
            }
        }
        return builder.toString();
    }
}
