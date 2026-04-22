import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class CommandShortcodeRegistry {

    private final Map<String, String> entries = new LinkedHashMap<>();

    public void register(String shortcode, String command) {
        if (shortcode == null || shortcode.isBlank()) {
            throw new IllegalArgumentException("Shortcode must not be null or blank.");
        }
        if (command == null || command.isBlank()) {
            throw new IllegalArgumentException("Command must not be null or blank.");
        }
        entries.put(shortcode, command);
    }

    public String resolve(String input) {
        if (input == null)
            return null;
        if (input.isBlank())
            return input;
        return entries.getOrDefault(input, input);
    }

    public void remove(String shortcode) {
        if (shortcode == null)
            return;
        entries.remove(shortcode);
    }

    public boolean contains(String shortcode) {
        return entries.containsKey(shortcode);
    }

    public Map<String, String> getAll() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(entries));
    }

    public void clear() {
        entries.clear();
    }

    public int size() {
        return entries.size();
    }
}