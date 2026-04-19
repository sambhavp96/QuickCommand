import java.util.Map;
import java.util.prefs.BackingStoreException;

import org.eclipse.core.runtime.preferences.IEclipsePreferences;
import org.eclipse.core.runtime.preferences.InstanceScope;

public class ShortcodeStore {

    private static final String PLUGIN_ID     = "com.quickcommand";
    private static final String KEY_PREFIX    = "shortcode.";

    public void save(CommandShortcodeRegistry registry) throws BackingStoreException {
        IEclipsePreferences prefs = getPreferences();

        for (String key : prefs.keys()) {
            if (key.startsWith(KEY_PREFIX)) {
                prefs.remove(key);
            }
        }

        for (Map.Entry<String, String> entry : registry.getAll().entrySet()) {
            prefs.put(KEY_PREFIX + entry.getKey(), entry.getValue());
        }

        prefs.flush();
    }

    public CommandShortcodeRegistry load() throws BackingStoreException {
        IEclipsePreferences prefs = getPreferences();
        CommandShortcodeRegistry registry = new CommandShortcodeRegistry();

        for (String key : prefs.keys()) {
            if (key.startsWith(KEY_PREFIX)) {
                String shortcode = key.substring(KEY_PREFIX.length());
                String command   = prefs.get(key, null);
                if (shortcode != null && !shortcode.isBlank()
                        && command != null && !command.isBlank()) {
                    registry.register(shortcode, command);
                }
            }
        }

        return registry;
    }

    public void clear() throws BackingStoreException {
        IEclipsePreferences prefs = getPreferences();
        for (String key : prefs.keys()) {
            if (key.startsWith(KEY_PREFIX)) {
                prefs.remove(key);
            }
        }
        prefs.flush();
    }

    private IEclipsePreferences getPreferences() {
        return InstanceScope.INSTANCE.getNode(PLUGIN_ID);
    }
}