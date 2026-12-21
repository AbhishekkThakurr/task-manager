import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads tasks as a CSV file (Week 6 project, Day 4).
 *
 * <p>One task per line under a header row:
 * {@code id,title,description,category,priority,dueDate,createdAt,completed,completedAt}.
 * Text fields are quoted when they contain a comma, a quote or a
 * newline, and a quote inside a quoted field is doubled — the usual
 * CSV rules, so titles like {@code Read "Clean Code", chapter 1}
 * survive a save/load round trip unchanged.</p>
 *
 * <p>Loading is forgiving: a malformed line is skipped and counted
 * instead of crashing the app, so one hand-edited row cannot lose
 * the whole list.</p>
 */
public final class TaskCsv {

    public static final String HEADER =
            "id,title,description,category,priority,dueDate,createdAt,completed,completedAt";

    private static final int FIELD_COUNT = 9;

    private TaskCsv() {
    }

    /** Outcome of a load: the tasks read and how many lines were skipped. */
    public record LoadResult(List<Task> tasks, int skippedLines) {
    }

    /** Writes every task to {@code file}, replacing any previous content. */
    public static void save(Path file, List<Task> tasks) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Task task : tasks) {
            lines.add(toCsvLine(task));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /**
     * Reads tasks from {@code file}. A missing file simply means no
     * saved tasks yet, so it returns an empty result.
     */
    public static LoadResult load(Path file) throws IOException {
        if (!Files.exists(file)) {
            return new LoadResult(List.of(), 0);
        }
        List<Task> tasks = new ArrayList<>();
        int skipped = 0;
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.isBlank() || line.equals(HEADER)) {
                continue;
            }
            Task task = parseLine(line);
            if (task == null) {
                skipped++;
            } else {
                tasks.add(task);
            }
        }
        return new LoadResult(tasks, skipped);
    }

    static String toCsvLine(Task task) {
        return String.join(",",
                Integer.toString(task.getId()),
                quote(task.getTitle()),
                quote(task.getDescription()),
                task.getCategory().name(),
                task.getPriority().name(),
                task.getDueDate() == null ? "" : task.getDueDate().toString(),
                task.getCreatedAt().toString(),
                Boolean.toString(task.isCompleted()),
                task.getCompletedAt() == null ? "" : task.getCompletedAt().toString());
    }

    /** Returns the task on one CSV line, or null when the line is malformed. */
    static Task parseLine(String line) {
        List<String> fields = splitCsv(line);
        if (fields == null || fields.size() != FIELD_COUNT) {
            return null;
        }
        try {
            int id = Integer.parseInt(fields.get(0).trim());
            String title = fields.get(1);
            String description = fields.get(2);
            Category category = Category.valueOf(fields.get(3).trim());
            Priority priority = Priority.valueOf(fields.get(4).trim());
            LocalDate dueDate = fields.get(5).isBlank()
                    ? null : LocalDate.parse(fields.get(5).trim());
            LocalDateTime createdAt = LocalDateTime.parse(fields.get(6).trim());
            boolean completed = Boolean.parseBoolean(fields.get(7).trim());
            LocalDateTime completedAt = fields.get(8).isBlank()
                    ? null : LocalDateTime.parse(fields.get(8).trim());
            return new Task(id, title, description, category, priority,
                    dueDate, createdAt, completed, completedAt);
        } catch (RuntimeException e) {
            return null; // bad number, date, enum or blank title — skip the line
        }
    }

    /** Quotes a field when CSV needs it, doubling any inner quotes. */
    static String quote(String field) {
        if (field == null) {
            return "";
        }
        if (field.contains(",") || field.contains("\"")
                || field.contains("\n") || field.contains("\r")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }

    /**
     * Splits one CSV line into fields, honouring quoted sections.
     * Returns null when a quoted field is never closed.
     */
    static List<String> splitCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++; // consume the second quote of the pair
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"' && current.isEmpty()) {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (inQuotes) {
            return null;
        }
        fields.add(current.toString());
        return fields;
    }
}
