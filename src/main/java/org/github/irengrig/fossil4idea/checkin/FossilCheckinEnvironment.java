package org.github.irengrig.fossil4idea.checkin;

import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.util.PopupUtil;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vcs.CheckinProjectPanel;
import com.intellij.openapi.vcs.FilePath;
import com.intellij.openapi.vcs.VcsException;
import com.intellij.openapi.vcs.changes.Change;
import com.intellij.openapi.vcs.changes.ChangeList;
import com.intellij.openapi.vcs.changes.ChangesUtil;
import com.intellij.openapi.vcs.checkin.CheckinEnvironment;
import com.intellij.openapi.vcs.ui.RefreshableOnComponent;
import com.intellij.openapi.vfs.VirtualFile;
import org.github.irengrig.fossil4idea.util.FossilUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.github.irengrig.fossil4idea.FossilVcs;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * Handles checkin (commit) operations for Fossil VCS.
 */
public class FossilCheckinEnvironment implements CheckinEnvironment {
    private final FossilVcs myFossilVcs;
    private boolean myPush;

    public FossilCheckinEnvironment(final FossilVcs fossilVcs) {
        myFossilVcs = fossilVcs;
    }

    @Nullable
    @Override
    public String getDefaultMessageFor(final FilePath[] filesToCheckin) {
        return null;
    }

    @Nullable
    @Override
    public String getHelpId() {
        return null;
    }

    @Override
    public String getCheckinOperationName() {
        return "Commit";
    }

    @Nullable
    @Override
    public List<VcsException> commit(@NotNull List<? extends Change> changes, @NotNull String preparedComment) {
        return commitImpl(changes, preparedComment, null);
    }

    @Nullable
    public List<VcsException> commit(@NotNull List<? extends Change> changes,
                                     @NotNull String preparedComment,
                                     @NotNull Function<Object, Object> parametersHolder,
                                     @Nullable Set<? super String> feedback) {
        return commitImpl(changes, preparedComment, feedback);
    }

    private List<VcsException> commitImpl(List<? extends Change> changes, String preparedComment, Set<? super String> feedback) {
        final boolean wasToPush = myPush;
        myPush = false;
        final CheckinUtil checkinUtil = new CheckinUtil(myFossilVcs.getProject());
        final List<File> files = ChangesUtil.getIoFilesFromChanges(changes);
        final List<VcsException> exceptions = new ArrayList<>();
        try {
            final List<String> hashes = checkinUtil.checkin(files, preparedComment);
            if (hashes != null && !hashes.isEmpty()) {
                String message = createMessage(hashes);
                if (feedback == null) {
                    PopupUtil.showBalloonForActiveComponent(message, MessageType.INFO);
                } else {
                    feedback.add(message);
                }
                if (wasToPush) {
                    checkinUtil.push();
                }
            }
        } catch (VcsException e) {
            exceptions.add(e);
        }
        return exceptions;
    }

    private String createMessage(final List<String> hashes) {
        return "Fossil: committed: " + StringUtil.join(hashes, ",");
    }

    @Nullable
    @Override
    public List<VcsException> scheduleMissingFileForDeletion(@NotNull List<? extends FilePath> files) {
        final List<VcsException> result = new ArrayList<>();
        try {
            AddUtil.deleteImpl(myFossilVcs.getProject(), FossilUtils.convert(files, FossilUtils.FILE_PATH_FILE_CONVERTOR));
        } catch (VcsException e) {
            result.add(e);
        }
        return result;
    }

    @Nullable
    @Override
    public List<VcsException> scheduleUnversionedFilesForAddition(@NotNull List<? extends VirtualFile> files) {
        final List<VcsException> result = new ArrayList<>();
        try {
            AddUtil.scheduleForAddition(myFossilVcs.getProject(), FossilUtils.convert(files, vf -> new File(vf.getPath())));
        } catch (VcsException e) {
            result.add(e);
        }
        return result;
    }

    @Override
    public boolean keepChangeListAfterCommit(final ChangeList changeList) {
        return false;
    }

    @Override
    public boolean isRefreshAfterCommitNeeded() {
        return false;
    }

    public void setPush() {
        myPush = true;
    }
}
