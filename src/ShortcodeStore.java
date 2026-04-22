import org.eclipse.jface.preference.IPreferenceStore;

import java.util.Map;

public class ShortcodeStore {

    private static final String INDEX_KEY = "shortcode.__index";
    private static final String CMD_PREFIX = "shortcode.cmd.";
    private static final String INDEX_SEP = ",";

    public void save(CommandShortcodeRegistry registry) {
        IPreferenceStore store = getStore();
        Map<String, String> all = registry.getAll();

        String index = String.join(INDEX_SEP, all.keySet());
        store.setValue(INDEX_KEY, index);

        for (Map.Entry<String, String> entry : all.entrySet()) {
            store.setValue(CMD_PREFIX + entry.getKey(), entry.getValue());
        }
    }

    public CommandShortcodeRegistry load() {
        IPreferenceStore store = getStore();
        CommandShortcodeRegistry registry = new CommandShortcodeRegistry();

        String index = store.getString(INDEX_KEY);
        if (index == null || index.isBlank()) {
            return registry; // nothing saved yet
        }

        for (String shortcode : index.split(INDEX_SEP)) {
            shortcode = shortcode.trim();
            if (shortcode.isBlank())
                continue;

            String command = store.getString(CMD_PREFIX + shortcode);
            if (command != null && !command.isBlank()) {
                registry.register(shortcode, command);
            }
        }

        return registry;
    }

    public void clear() {
        IPreferenceStore store = getStore();

        String index = store.getString(INDEX_KEY);
        if (index != null && !index.isBlank()) {
            for (String shortcode : index.split(INDEX_SEP)) {
                shortcode = shortcode.trim();
                if (!shortcode.isBlank()) {
                    store.setToDefault(CMD_PREFIX + shortcode);
                }
            }
        }

        store.setToDefault(INDEX_KEY);
    }

    // --- Private helpers ---

    private IPreferenceStore getStore() {
        return QuickCommandPlugin.getInstance().getPreferenceStore();
    }
}