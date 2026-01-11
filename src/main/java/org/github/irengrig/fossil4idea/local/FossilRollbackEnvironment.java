package org.github.irengrig.fossil4idea.local;

import com.intellij.openapi.vcs.FilePath;
import com.intellij.openapi.vcs.VcsException;
import com.intellij.openapi.vcs.changes.Change;
import com.intellij.openapi.vcs.rollback.RollbackEnvironment;
import com.intellij.openapi.vcs.rollback.RollbackProgressListener;
import com.intellij.openapi.vfs.VirtualFile;
import org.github.irengrig.fossil4idea.FossilVcs;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles rollback (revert) operations for Fossil VCS.
 */
public class FossilRollbackEnvironment implements RollbackEnvironment {
    private final FossilVcs myFossilVcs;

    public FossilRollbackEnvironment(final FossilVcs fossilVcs) {
        myFossilVcs = fossilVcs;
    }

    @NotNull
    @Override
    public String getRollbackOperationName() {
        return "Revert";
    }

    @Override
    public void rollbackChanges(List<? extends Change> changes,
                                List<VcsException> vcsExceptions,
                                RollbackProgressListener listener) {
        try {
            LocalUtil.rollbackChanges(myFossilVcs.getProject(), new ArrayList<>(changes), listener);
        } catch (VcsException e) {
            vcsExceptions.add(e);
        }
    }

    @Override
    public void rollbackMissingFileDeletion(List<? extends FilePath> files,
                                            List<? super VcsException> exceptions,
                                            RollbackProgressListener listener) {
        try {
            LocalUtil.rollbackLocallyDeletedChanges(myFossilVcs.getProject(), new ArrayList<>(files), listener);
        } catch (VcsException e) {
            exceptions.add(e);
        }
    }

    @Override
    public void rollbackModifiedWithoutCheckout(List<? extends VirtualFile> files,
                                                List<? super VcsException> exceptions,
                                                RollbackProgressListener listener) {
        // Not applicable to Fossil
    }
}
