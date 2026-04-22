import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.handlers.HandlerUtil;

public class OpenQuickCommandHandler extends AbstractHandler {

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindowChecked(event);
        String workingDirectory = null;

        ISelection selection = HandlerUtil.getCurrentSelection(event);
        if (selection instanceof IStructuredSelection) {
            Object firstElement = ((IStructuredSelection) selection).getFirstElement();
            IProject project = null;

            if (firstElement instanceof IResource) {
                project = ((IResource) firstElement).getProject();
            }
            else if (firstElement instanceof IAdaptable) {
                IResource resource = ((IAdaptable) firstElement).getAdapter(IResource.class);
                if (resource != null) {
                    project = resource.getProject();
                }
                else {
                    project = ((IAdaptable) firstElement).getAdapter(IProject.class);
                }
            }

            if (project != null && project.getLocation() != null) {
                workingDirectory = project.getLocation().toOSString();
            }
        }

        CommandDialogModel model = QuickCommandPlugin.getInstance().createDialogModel();
        if (workingDirectory != null) {
            model.setWorkingDirectory(workingDirectory);
        }

        QuickCommandDialog dialog = new QuickCommandDialog(window.getShell(), model);
        dialog.open();

        return null;
    }
}
