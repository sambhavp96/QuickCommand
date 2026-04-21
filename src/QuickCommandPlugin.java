import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;

public class QuickCommandPlugin extends AbstractUIPlugin {

    public static final String PLUGIN_ID = "com.quickcommand";

    // Singleton instance — set in start(), cleared in stop()
    private static QuickCommandPlugin instance;

    // Shared services
    private ShellCommandRunner      runner;
    private CommandShortcodeRegistry registry;
    private ShortcodeStore          store;
    private ShortcodeParser         parser;

    @Override
    public void start(BundleContext context) throws Exception {
        super.start(context);
        instance = this;

        runner   = new ShellCommandRunner();
        store    = new ShortcodeStore();
        parser   = new ShortcodeParser();

        // Load persisted shortcodes; fall back to empty registry if anything goes wrong
        try {
            registry = store.load();
        } catch (Exception e) {
            getLog().log(new Status(IStatus.ERROR, PLUGIN_ID,
                    "Failed to load shortcodes from preferences, starting with empty registry.", e));
            registry = new CommandShortcodeRegistry();
        }
    }

    @Override
    public void stop(BundleContext context) throws Exception {
        // Persist the current registry before shutdown.
        // IPreferenceStore.setValue() does not throw — changes are flushed automatically.
        store.save(registry);

        instance = null;
        super.stop(context);
    }

    // --- Static accessor ---

    /**
     * Returns the singleton plugin instance. Will be null if the plugin
     * has not been started yet (should not happen in normal use).
     */
    public static QuickCommandPlugin getInstance() {
        return instance;
    }

    // --- Service accessors ---

    public ShellCommandRunner getRunner() {
        return runner;
    }

    public CommandShortcodeRegistry getRegistry() {
        return registry;
    }

    public ShortcodeStore getStore() {
        return store;
    }

    public ShortcodeParser getParser() {
        return parser;
    }

    /**
     * Convenience factory: creates a fresh CommandDialogModel wired up
     * with the plugin's shared services. Called by the dialog on open.
     */
    public CommandDialogModel createDialogModel() {
        return new CommandDialogModel(runner, registry, parser);
    }
}