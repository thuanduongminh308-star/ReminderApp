import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.scene.control.Alert;
import javafx.animation.Animation;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.application.Platform;

public class ReminderService {

    private TaskDao dao;
    private Map<Integer, Long> lastNotificationTimes = new HashMap<>();
    private Map<Integer, Long> dismissedReminders = new HashMap<>();
    private static final long REMINDER_INTERVAL = 5 * 60 * 1000L;
    private Timeline timeline;

    public ReminderService(TaskDao dao) {
        this.dao = dao;
    }

    public void startChecking() {
        checkReminders();

        KeyFrame keyFrame = new KeyFrame(
            Duration.seconds(5),
            event -> checkReminders()
        );

        timeline = new Timeline(keyFrame);
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    private void checkReminders() {
        List<Task> tasks = dao.getAllTasks();
        long currentTime = System.currentTimeMillis();

        for (Task task : tasks) {
            if (task.getCompleted()) {
                continue;
            }

            long reminderTime = task.getReminderTime();
            Long dismissedTime = dismissedReminders.get(task.getID());

            if (dismissedTime != null &&
                dismissedTime.longValue() == reminderTime) {
                continue;
            }

            // Kiểm tra đã đến thời điểm nhắc chưa (cho phép trễ tối đa 1 phút)
            if (currentTime >= reminderTime &&
                currentTime <= task.getDueTime() + 60000L) {

                Long lastNotificationTime =
                    lastNotificationTimes.get(task.getID());

                if (lastNotificationTime == null ||
                    currentTime - lastNotificationTime >= REMINDER_INTERVAL) {

                    lastNotificationTimes.put(task.getID(), currentTime);

                    Platform.runLater(() -> {
                        ButtonType dismissButton = new ButtonType(
                            "Dismiss",
                            ButtonBar.ButtonData.OK_DONE
                        );

                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Task Reminder");
                        alert.setHeaderText("Task Reminder");
                        alert.setContentText(
                            "It's time to work on: " + task.getTitle()
                        );
                        alert.getButtonTypes().setAll(dismissButton);

                        alert.showAndWait().ifPresent(response -> {
                            if (response == dismissButton) {
                                dismissedReminders.put(
                                    task.getID(),
                                    reminderTime
                                );
                            }
                        });
                    });
                }
            }
        }
    }

    // Dừng việc thực thi
    public void stopChecking() {
        if (timeline != null) {
            timeline.stop();
        }
    }
}