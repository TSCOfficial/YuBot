package ch.frily.yubot.service.postoffice.schedule;

import ch.frily.yubot.service.postoffice.MessageManager;
import ch.frily.yubot.scheduler.IScheduler;

import java.sql.SQLException;

public class MessageDeletionSchedule implements IScheduler {

    private static MessageDeletionSchedule instance;

    public static MessageDeletionSchedule getInstance() {
        if (instance == null) {
            instance = new MessageDeletionSchedule();
        }
        return instance;
    }

    @Override
    public String cronExpression() {
        return "* * * * *";
    }

    @Override
    public void execute() throws SQLException {
        MessageManager.getInstance().deletePendingScheduledMessages();
    }
}
