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

public class QuickCommandDialog extends PopupDialog {

    private static final int DIALOG_WIDTH  = 600;
    private static final int OUTPUT_HEIGHT = 200;

    private final CommandDialogModel model;

    private Text  inputField;
    private Text  outputArea;
    private Label hintLabel;

    public QuickCommandDialog(Shell parent, CommandDialogModel model) {
        super(
            parent,
            PopupDialog.INFOPOPUPRESIZE_SHELLSTYLE,
            true,
            true,
            true,
            false,
            false,
            null,
            null
        );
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
                } else if (e.keyCode == SWT.ESC) {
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
        outputArea = new Text(parent,
                SWT.MULTI | SWT.READ_ONLY | SWT.V_SCROLL | SWT.H_SCROLL | SWT.BORDER);
        GridData gd = new GridData(SWT.FILL, SWT.FILL, true, true);
        gd.heightHint = OUTPUT_HEIGHT;
        outputArea.setLayoutData(gd);

        outputArea.setFont(
            new org.eclipse.jface.resource.JFaceResources.getTextFont()
        );
    }

    private void onInputChanged(String text) {
        model.setInput(text);
        String preview = model.previewResolvedCommand();

        if (!preview.equals(text) && !preview.isBlank()) {
            hintLabel.setText("will run: " + preview);
        } else {
            hintLabel.setText("");
        }
    }


    private void onSubmit() {
        if (model.isRunning()) return;

        outputArea.setText("");
        inputField.setEnabled(false);

        Display display = getShell().getDisplay();

        model.resolveAndRun(new OutputCallback() {
            @Override
            public void onOutput(String line) {
                display.asyncExec(() -> {
                    if (!outputArea.isDisposed()) {
                        outputArea.append(line + "\n");
                    }
                });
            }

            @Override
            public void onComplete(int exitCode) {
                display.asyncExec(() -> {
                    if (!inputField.isDisposed()) {
                        inputField.setEnabled(true);
                        inputField.setFocus();

                        String status = exitCode == 0
                                ? "✓ Done (exit 0)"
                                : "✗ Exited with code " + exitCode;
                        hintLabel.setText(status);

                        Color statusColor = exitCode == 0
                                ? display.getSystemColor(SWT.COLOR_DARK_GREEN)
                                : display.getSystemColor(SWT.COLOR_RED);
                        hintLabel.setForeground(statusColor);
                    }
                });
            }
        });
    }

    @Override
    protected Point getInitialSize() {
        return new Point(DIALOG_WIDTH, OUTPUT_HEIGHT + 100);
    }

    @Override
    protected Point getInitialLocation(Point initialSize) {
        Shell parent = getParentShell();
        Point parentLoc  = parent.getLocation();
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