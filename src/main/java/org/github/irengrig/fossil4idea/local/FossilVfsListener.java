package org.github.irengrig.fossil4idea.local;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.io.FileUtil;
import com.intellij.openapi.vcs.FilePath;
import com.intellij.openapi.vcs.ProjectLevelVcsManager;
import com.intellij.openapi.vcs.VcsException;
import com.intellij.openapi.vfs.LocalFileOperationsHandler;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.ThrowableConsumer;
import com.intellij.vcsUtil.VcsUtil;
import org.github.irengrig.fossil4idea.FossilVcs;
import org.github.irengrig.fossil4idea.checkin.AddUtil;
import org.github.irengrig.fossil4idea.util.FossilUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.Collections;

/**
 * Listens to VFS operations and schedules appropriate Fossil commands.
 */
public class FossilVfsListener implements LocalFileOperationsHandler, Disposable {
    private final Project myProject;

    public FossilVfsListener(@NotNull Project project) {
        myProject = project;
        LocalFileSystem.getInstance().registerAuxiliaryFileOperationsHandler(this);
    }

    @Override
    public void dispose() {
        LocalFileSystem.getInstance().unregisterAuxiliaryFileOperationsHandler(this);
    }

    private boolean isUnderFossil(@Nullable VirtualFile file) {
        if (file == null) return false;
        FossilVcs vcs = FossilVcs.getInstance(myProject);
        if (vcs == null) return false;
        return ProjectLevelVcsManager.getInstance(myProject).getVcsFor(file) == vcs;
    }

    @Override
    public boolean delete(@NotNull VirtualFile file) throws IOException {
        if (!isUnderFossil(file)) return false;
        try {
            AddUtil.deleteImpl(myProject, Collections.singletonList(new File(file.getPath())));
        } catch (VcsException e) {
            throw new IOException(e);
        }
        return false; // Let the default handler do the actual deletion
    }

    @Override
    public boolean move(@NotNull VirtualFile file, @NotNull VirtualFile toDir) throws IOException {
        if (!isUnderFossil(file)) return false;
        try {
            File oldPath = new File(file.getPath());
            File newParent = new File(toDir.getPath());
            new MoveWorker(myProject).doMove(oldPath, newParent);
        } catch (VcsException e) {
            throw new IOException(e);
        }
        return false;
    }

    @Nullable
    @Override
    public File copy(@NotNull VirtualFile file, @NotNull VirtualFile toDir, @NotNull String copyName) throws IOException {
        // Fossil doesn't track copies, just let the file be copied and then we'll add it
        return null;
    }

    @Override
    public boolean rename(@NotNull VirtualFile file, @NotNull String newName) throws IOException {
        if (!isUnderFossil(file)) return false;
        try {
            File oldPath = new File(file.getPath());
            File newPath = new File(oldPath.getParentFile(), newName);
            new MoveWorker(myProject).doRename(oldPath, newPath);
        } catch (VcsException e) {
            throw new IOException(e);
        }
        return false;
    }

    @Override
    public boolean createFile(@NotNull VirtualFile dir, @NotNull String name) throws IOException {
        return false; // Don't intercept file creation
    }

    @Override
    public boolean createDirectory(@NotNull VirtualFile dir, @NotNull String name) throws IOException {
        return false; // Fossil doesn't version directories
    }

    @Override
    public void afterDone(ThrowableConsumer<? super LocalFileOperationsHandler, ? extends IOException> invoker) {
        // Nothing to do after operations complete
    }
}
