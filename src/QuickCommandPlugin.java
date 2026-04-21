import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;

public class QuickCommandPlugin extends AbstractUIPlugin {

    public static final String PLUGIN_ID = "com.quickcommand";

    private static QuickCommandPlugin instance;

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
        store.save(registry);

        instance = null;
        super.stop(context);
    }

    public static QuickCommandPlugin getInstance() {
        return instance;
    }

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

    public CommandDialogModel createDialogModel() {
        return new CommandDialogModel(runner, registry, parser);
    }
}