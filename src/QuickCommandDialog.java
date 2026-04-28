import org.eclipse.jface.dialogs.PopupDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyAdapter;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import java.util.Map;

public class QuickCommandDialog extends PopupDialog {

    private static final int DIALOG_WIDTH = 600;
    private static final int OUTPUT_HEIGHT = 200;

    private final CommandDialogModel model;

    private Text inputField;
    private Text outputArea;
    private Label hintLabel;
    private Label dirLabel;

    public QuickCommandDialog(Shell parent, CommandDialogModel model) {
        super(parent, PopupDialog.INFOPOPUPRESIZE_SHELLSTYLE, true, true, true, false, false, null, null);
        this.model = model;
    }

    @Override
    protected Control createDialogArea(Composite parent) {
        Composite container = (Composite) super.createDialogArea(parent);
        container.setLayout(new GridLayout(1, false));

        createInputRow(container);
        createHintLabel(container);
        createSeparator(container);
        createOutputArea(container);

        return container;
    }

    private void createInputRow(Composite parent) {
        Composite row = new Composite(parent, SWT.NONE);
        row.setLayout(new GridLayout(2, false));
        row.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        Label prompt = new Label(row, SWT.NONE);
        prompt.setText(">");

        inputField = new Text(row, SWT.SINGLE | SWT.BORDER);
        inputField.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        inputField.setMessage("Type a command or shortcode...");

        inputField.addModifyListener(e -> onInputChanged(inputField.getText()));

        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.keyCode == SWT.CR || e.keyCode == SWT.KEYPAD_CR) {
                    onSubmit();
                }
                else if (e.keyCode == SWT.ESC) {
                    close();
                }
            }
        });
    }

    private void createHintLabel(Composite parent) {
        hintLabel = new Label(parent, SWT.NONE);
        hintLabel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        hintLabel.setText("");
        hintLabel.setForeground(parent.getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
    }

    private void createSeparator(Composite parent) {
        Label separator = new Label(parent, SWT.HORIZONTAL | SWT.SEPARATOR);
        separator.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
    }

    private void createOutputArea(Composite parent) {
        dirLabel = new Label(parent, SWT.NONE);
        dirLabel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        String workingDir = model.getWorkingDirectory();
        dirLabel.setText("Directory: " + (workingDir != null ? workingDir : "(unknown)"));
        dirLabel.setForeground(parent.getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));

        outputArea = new Text(parent, SWT.MULTI | SWT.READ_ONLY | SWT.V_SCROLL | SWT.H_SCROLL | SWT.BORDER);
        GridData gd = new GridData(SWT.FILL, SWT.FILL, true, true);
        gd.heightHint = OUTPUT_HEIGHT;
        outputArea.setLayoutData(gd);
    }

    private void onInputChanged(String text) {
        model.setInput(text);
    }
 
    private void onSubmit() {
        if (model.isRunning()) return;
 
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
 
        if (text.startsWith("alias ")) {
            handleAliasRegistration(text);
        } else if (text.equals("aliases") || text.equals("alias")) {
            handleListAliases();
        } else {
            handleRunCommand(text);
        }
    }
 
    private void handleAliasRegistration(String text) {
        String assignment = text.substring(6).trim();
        int eqIndex = assignment.indexOf('=');
 
        if (eqIndex <= 0) {
            outputArea.setText("Invalid alias syntax. Use: alias <shortcode>=<command>");
            return;
        }
 
        String shortcode = assignment.substring(0, eqIndex).trim();
        String command = assignment.substring(eqIndex + 1).trim();
 
        if (shortcode.isEmpty() || command.isEmpty()) {
            outputArea.setText("Invalid alias syntax. Use: alias <shortcode>=<command>");
            return;
        }
 
        QuickCommandPlugin.getInstance().getRegistry().register(shortcode, command);
        outputArea.setText("Saved shortcode: " + shortcode + " -> " + command);
        inputField.setText("");
    }
 
    private void handleListAliases() {
        Map<String, String> allAliases = QuickCommandPlugin.getInstance().getRegistry().getAll();
        StringBuilder sb = new StringBuilder();
        sb.append("Registered Aliases:\n");
 
        if (allAliases.isEmpty()) {
            sb.append("  (No aliases registered yet.)\n");
        } else {
            for (Map.Entry<String, String> entry : allAliases.entrySet()) {
                sb.append("  ").append(entry.getKey()).append(" -> ").append(entry.getValue()).append("\n");
            }
        }
 
        outputArea.setText(sb.toString());
        inputField.setText("");
    }
 
    private void handleRunCommand(String text) {
        outputArea.setText("Running...\n");
        inputField.setEnabled(false);
        model.setRunning(true);
 
        Display display = getShell().getDisplay();
        String commandToRun = QuickCommandPlugin.getInstance().getRegistry().resolve(text);
        String workingDir = model.getWorkingDirectory();
 
        new Thread(() -> {
            String result = QuickCommandPlugin.getInstance().getRunner().run(commandToRun, workingDir);
            display.asyncExec(() -> onCommandFinished(result));
        }).start();
    }
 
    private void onCommandFinished(String result) {
        model.setRunning(false);
        if (!outputArea.isDisposed()) {
            outputArea.setText(result);
        }
        if (!inputField.isDisposed()) {
            inputField.setText("");
            inputField.setEnabled(true);
            inputField.setFocus();
        }
    }
    
    @Override
    protected Point getInitialSize() {
        return new Point(DIALOG_WIDTH, OUTPUT_HEIGHT + 100);
    }

    @Override
    protected Point getInitialLocation(Point initialSize) {
        Shell parent = getParentShell();
        Point parentLoc = parent.getLocation();
        Point parentSize = parent.getSize();
        int x = parentLoc.x + (parentSize.x - initialSize.x) / 2;
        int y = parentLoc.y + (parentSize.y / 4);
        return new Point(x, y);
    }

    @Override
    protected void setTabOrder(Composite composite) {
        inputField.setFocus();
    }

}