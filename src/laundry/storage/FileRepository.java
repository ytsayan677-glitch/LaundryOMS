package laundry.storage;

import laundry.exception.StorageException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Base class for the flat-file (pipe separated text) storage used by this project.
 * Records are kept in a {@link LinkedHashMap} in memory and written back after each change.
 */
public abstract class FileRepository<T> implements Repository<T> {
    private static final String SEP = "|";

    private final Path file;
    private final Map<String, T> data = new LinkedHashMap<>();

    protected FileRepository(Path file) {
        this.file = file;
    }

    protected abstract String idOf(T entity);

    protected abstract String[] toRow(T entity);

    protected abstract T fromRow(String[] row);

    /** Must be called once by each subclass constructor. */
    protected final void load() {
        data.clear();
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            if (!Files.exists(file)) {
                Files.createFile(file);
                return;
            }
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] raw = line.split("\\|", -1);
                String[] row = new String[raw.length];
                for (int i = 0; i < raw.length; i++) row[i] = unescape(raw[i]);
                try {
                    T t = fromRow(row);
                    data.put(idOf(t), t);
                } catch (RuntimeException badRow) {
                    System.err.println("Skipping corrupt record in " + file.getFileName() + ": " + line);
                }
            }
        } catch (IOException e) {
            throw new StorageException("Unable to read " + file, e);
        }
    }

    private void persist() {
        List<String> lines = new ArrayList<>();
        for (T t : data.values()) {
            String[] row = toRow(t);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < row.length; i++) {
                if (i > 0) sb.append(SEP);
                sb.append(escape(row[i]));
            }
            lines.add(sb.toString());
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException("Unable to write " + file, e);
        }
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public void save(T entity) {
        data.put(idOf(entity), entity);
        persist();
    }

    @Override
    public boolean delete(String id) {
        boolean removed = data.remove(id) != null;
        if (removed) persist();
        return removed;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("|", "\\p").replace("\r", "").replace("\n", "\\n");
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                sb.append(n == 'p' ? '|' : n == 'n' ? '\n' : n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
