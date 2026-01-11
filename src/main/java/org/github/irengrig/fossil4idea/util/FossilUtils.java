package org.github.irengrig.fossil4idea.util;

import com.intellij.openapi.vcs.FilePath;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.vcsUtil.VcsUtil;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created by irengrig on 23.11.2014.
 */
public class FossilUtils {
    public static final Function<FilePath, File> FILE_PATH_FILE_CONVERTOR = FilePath::getIOFile;

    public static <T> List<T> ensureList(@NotNull final Collection<T> coll) {
        return coll instanceof List ? (List<T>) coll : new ArrayList<T>(coll);
    }

    /**
     * Converts a collection using a provided function.
     */
    public static <T, R> List<R> convert(@NotNull Collection<? extends T> collection, @NotNull Function<T, R> converter) {
        return collection.stream().map(converter).collect(Collectors.toList());
    }

    /**
     * Converts VirtualFiles to FilePaths.
     */
    public static List<FilePath> vf2fp(@NotNull Collection<VirtualFile> files) {
        return files.stream().map(VcsUtil::getFilePath).collect(Collectors.toList());
    }

    /**
     * Splits a collection into batches of the specified size.
     */
    public static <T> List<List<T>> split(@NotNull List<T> list, int batchSize) {
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            batches.add(list.subList(i, Math.min(i + batchSize, list.size())));
        }
        return batches;
    }
}
