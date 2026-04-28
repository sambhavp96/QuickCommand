import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.swt.widgets.Shell;

public class OpenQuickCommandHandler extends AbstractHandler {

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        try {
            IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindowChecked(event);
            String workingDirectory = null;

            ISelection selection = HandlerUtil.getCurrentSelection(event);
            if (selection instanceof IStructuredSelection) {
                Object firstElement = ((IStructuredSelection) selection).getFirstElement();
                IProject project = null;

                if (firstElement instanceof IResource) {
                    project = ((IResource) firstElement).getProject();
                } else if (firstElement instanceof IAdaptable) {
                    IResource resource = ((IAdaptable) firstElement).getAdapter(IResource.class);
                    if (resource != null) {
                        project = resource.getProject();
                    } else {
                        project = ((IAdaptable) firstElement).getAdapter(IProject.class);
                    }
                }

                if (project != null && project.getLocation() != null) {
                    workingDirectory = project.getLocation().toOSString();
                }
            }

            if (workingDirectory == null) {
                IEditorPart editor = HandlerUtil.getActiveEditor(event);
                if (editor != null) {
                    IEditorInput input = editor.getEditorInput();
                    if (input != null) {
                        IResource resource = input.getAdapter(IResource.class);
                        if (resource != null) {
                            workingDirectory = resource.getProject().getLocation().toOSString();
                        }
                    }
                }
            }

            if (workingDirectory == null) {
                workingDirectory = ResourcesPlugin.getWorkspace().getRoot().getLocation().toOSString();
            }

            CommandDialogModel model = QuickCommandPlugin.getInstance().createDialogModel();
            if (workingDirectory != null) {
                model.setWorkingDirectory(workingDirectory);
            }

            QuickCommandDialog dialog = new QuickCommandDialog(window.getShell(), model);
            dialog.open();

            return null;
        } catch (Throwable t) {
            Shell shell = HandlerUtil.getActiveShell(event);
            if (shell != null) {
                org.eclipse.jface.dialogs.MessageDialog.openError(shell, "QuickCommand Error", "Error executing: " + t.getMessage() + "\nType: " + t.getClass().getName());
            }
            throw new ExecutionException("Failed to open QuickCommand", t);
        }
    }
}
