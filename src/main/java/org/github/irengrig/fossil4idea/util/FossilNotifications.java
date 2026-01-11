package org.github.irengrig.fossil4idea.util;

import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.MessageType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Utility class for showing notifications in the IDE.
 */
public class FossilNotifications {
    private static final String NOTIFICATION_GROUP_ID = "Fossil";

    public static void showInfo(@Nullable Project project, @NotNull String content) {
        show(project, content, NotificationType.INFORMATION);
    }

    public static void showWarning(@Nullable Project project, @NotNull String content) {
        show(project, content, NotificationType.WARNING);
    }

    public static void showError(@Nullable Project project, @NotNull String content) {
        show(project, content, NotificationType.ERROR);
    }

    public static void show(@Nullable Project project, @NotNull String content, @NotNull NotificationType type) {
        NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP_ID)
                .createNotification(content, type)
                .notify(project);
    }

    public static void show(@Nullable Project project, @NotNull String content, @NotNull MessageType type) {
        NotificationType notificationType;
        if (type == MessageType.ERROR) {
            notificationType = NotificationType.ERROR;
        } else if (type == MessageType.WARNING) {
            notificationType = NotificationType.WARNING;
        } else {
            notificationType = NotificationType.INFORMATION;
        }
        show(project, content, notificationType);
    }
}
