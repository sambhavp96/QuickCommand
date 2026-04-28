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
            String workingDirectory = resolveWorkingDirectory(event);

            CommandDialogModel model = QuickCommandPlugin.getInstance().createDialogModel();
            model.setWorkingDirectory(workingDirectory);

            QuickCommandDialog dialog = new QuickCommandDialog(window.getShell(), model);
            dialog.open();

            return null;
        } catch (Throwable t) {
            showError(event, t);
            throw new ExecutionException("Failed to open QuickCommand", t);
        }
    }

    private String resolveWorkingDirectory(ExecutionEvent event) {
        String directory = resolveFromSelection(event);
        if (directory != null) return directory;

        directory = resolveFromEditor(event);
        if (directory != null) return directory;

        return resolveFromWorkspaceRoot();
    }

    private String resolveFromSelection(ExecutionEvent event) {
        ISelection selection = HandlerUtil.getCurrentSelection(event);
        if (!(selection instanceof IStructuredSelection)) return null;

        Object firstElement = ((IStructuredSelection) selection).getFirstElement();
        IProject project = extractProject(firstElement);

        if (project != null && project.getLocation() != null) {
            return project.getLocation().toOSString();
        }
        return null;
    }

    private IProject extractProject(Object element) {
        if (element instanceof IResource) {
            return ((IResource) element).getProject();
        }
        if (element instanceof IAdaptable) {
            IResource resource = ((IAdaptable) element).getAdapter(IResource.class);
            if (resource != null) return resource.getProject();
            return ((IAdaptable) element).getAdapter(IProject.class);
        }
        return null;
    }

    private String resolveFromEditor(ExecutionEvent event) {
        IEditorPart editor = HandlerUtil.getActiveEditor(event);
        if (editor == null) return null;

        IEditorInput input = editor.getEditorInput();
        if (input == null) return null;

        IResource resource = input.getAdapter(IResource.class);
        if (resource == null) return null;

        return resource.getProject().getLocation().toOSString();
    }

    private String resolveFromWorkspaceRoot() {
        return ResourcesPlugin.getWorkspace().getRoot().getLocation().toOSString();
    }

    private void showError(ExecutionEvent event, Throwable t) {
        Shell shell = HandlerUtil.getActiveShell(event);
        if (shell != null) {
            org.eclipse.jface.dialogs.MessageDialog.openError(
                shell,
                "QuickCommand Error",
                "Error executing: " + t.getMessage() + "\nType: " + t.getClass().getName()
            );
        }
    }
}