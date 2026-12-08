package ch.frily.yubot.database;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public enum Table {
    TICKET("ticket", "ticketsystem", TicketColumn.class),
    TICKET_PARTICIPANT("ticket_participant", "ticketsystem", TicketParticipantColumn.class),
    TICKET_TYPE_CONTROL("ticket_type_control", "ticketsystem", TicketTypeControlColumn.class),
    ACTIVE_MOD("active_mod", "activemod", ActiveModColumn.class),
    ACTIVE_MOD_TRACKING("active_mod_tracking", "activemod", ActiveModTrackingColumn.class),
    ACTIVE_MOD_CONTROL("active_mod_control", "activemod", ActiveModControlColumn.class),
    DYNAMIC_MESSAGE("dynamic_message", "public", DynamicMessageColumn.class),
    ABSENCE("absence", "public", AbsenceColumn.class),
    SETTING("setting", "profile", SettingColumn.class),
    PROFILE("profile", "profile", ProfileColumn.class),
    PROFILE_MESSAGE("profile_message", "profile", ProfileMessageColumn.class),
    EVENT_REMINDER("event_reminder", "public", EventReminderColumn.class),
    SPECIAL_INTEREST("special_interest", "forum", SpecialInterestColumn.class),
    EPHEMERAL_MESSAGE("ephemeral_message", "public", EphemeralMessageColumn.class);

    @NotNull
    private final String table;

    @NotNull
    private final String schema;

    @NotNull
    private final Class<? extends Column> columnClass;

    /**
     * Common interface
     */
    public interface Column {
        String getColumn();
    }

    // TICKET
    @Getter
    @RequiredArgsConstructor
    public enum TicketColumn implements Column {
        ID("id"),
        NAME("name"),
        OWNER_ID("owner_id"),
        ASSIGNEE_ID("assignee_id"),
        CHANNEL_ID("channel_id"),
        TYPE("type"),
        LAST_ACTIVITY_AT("last_activity_at"),
        WELCOME_MESSAGE_ID("welcome_message_id"),
        IS_REQUEST_PENDING("is_request_pending"),
        CLOSE_REQUEST_COUNT("close_request_count"),
        STATUS("status"),
        CREATED_AT("created_at"),
        UPDATED_AT("updated_at"),
        ARCHIVED_AT("archived_at"),
        IS_REMINDER_SENT("is_reminder_sent"),
        SUMMARY("summary"),
        ARCHIVE_MESSAGE_ID("archive_message_id");
        private final String column;
    }

    // TICKET MEMBER
    @Getter
    @RequiredArgsConstructor
    public enum TicketParticipantColumn implements Column {
        TICKET_ID("ticket_id"),
        MEMBER_ID("member_id");
        private final String column;
    }

    // TICKET CONTROL
    @Getter
    @RequiredArgsConstructor
    public enum TicketTypeControlColumn implements Column {
        TYPE("type"),
        IS_LOCKED("is_locked");
        private final String column;
    }

    // DYNAMIC MESSAGES
    @Getter
    @RequiredArgsConstructor
    public enum DynamicMessageColumn implements Column {
        NAME("name"),
        CHANNEL_ID("channel_id"),
        MESSAGE_ID("message_id");
        private final String column;
    }

    // ACTIVE MOD
    @Getter
    @RequiredArgsConstructor
    public enum ActiveModColumn implements Column {
        MODERATOR_ID("moderator_id"),
        LAST_ACTIVITY_AT("last_activity_at"),
        ACTIVITY_REQUESTED_AT("activity_requested_at"),
        ACTIVITY_REQUEST_MESSAGE_ID("activity_request_message_id"),
        REQUESTED_ATTENTION_MESSAGE_ID("requested_attention_message_id");
        private final String column;
    }

    // ACTIVE MOD TRACKING
    @Getter
    @RequiredArgsConstructor
    public enum ActiveModTrackingColumn implements Column {
        MODERATOR_ID("moderator_id"),
        ACTIVE_TIME("active_time"),
        LAST_TIME_ACTIVE("last_time_active"),
        MONTH("month"),
        MISSED_ACTIVITY_REQUEST_COUNT("missed_activity_request_count"),
        TOTAL_ACTIVITY_REQUEST_COUNT("total_activity_request_count");
        private final String column;
    }

    // ACTIVEMOD CONTROL
    @Getter
    @RequiredArgsConstructor
    public enum ActiveModControlColumn implements Column {
        ALLOW_OPTIN("allow_optin");
        private final String column;
    }

    // ABSCENCE
    @Getter
    @RequiredArgsConstructor
    public enum AbsenceColumn implements Column {
        ID("id"),
        MEMBER_ID("member_id"),
        START_DATETIME("start_datetime"),
        END_DATETIME("end_datetime"),
        TYPE("type"),
        REASON("reason"),
        SEND_NOTICE("send_notice"),
        CREATED_AT("created_at"),
        UPDATED_AT("updated_at");
        private final String column;
    }

    // USER-SETTING
    @Getter
    @RequiredArgsConstructor
    public enum SettingColumn implements Column {
        MEMBER_ID("member_id"),
        ACTIVEMOD_SEND_IN_DM("activemod_send_in_dm"),
        ABSENCE_NOTICE("absence_notice"),
        ACTIVEMOD_COLOR("activemod_color");
        private final String column;
    }

    // PROFILE
    @Getter
    @RequiredArgsConstructor
    public enum ProfileColumn implements Column {
        ID("id"),
        PARENT_ID("parent_id"),
        NAME("name"),
        IS_CURRENTLY_USED("is_currently_used"),
        PROFILEPICTURE("profilepicture"),
        PROXY("proxy"),
        USE_COUNT("use_count"),;
        private final String column;
    }

    // PROFILE HISTORY
    @Getter
    @RequiredArgsConstructor
    public enum ProfileHistoryColumn implements Column {
        ID("id"),
        PROFILE_ID("profile_id"),
        PARENT_ID("parent_id"),
        PREVIOUS_NAME("previous_name"),
        NEW_NAME("new_name"),
        CREATED_AT("created_at");
        private final String column;
    }

    // PROFILE MESSAGE
    @Getter
    @RequiredArgsConstructor
    public enum ProfileMessageColumn implements Column {
        MESSAGE_ID("message_id"),
        PROFILE_ID("profile_id"),
        CHANNEL_ID("channel_id"),
        MEMBER_ID("member_id");
       private final String column;
    }

    // EVENT REMINDER
    @Getter
    @RequiredArgsConstructor
    public enum EventReminderColumn implements Column {
        ID("id"),
        IS_REMINDER_SENT("is_reminder_sent");
        private final String column;
    }

    // SPECIAL INTEREST
    @Getter
    @RequiredArgsConstructor
    public enum SpecialInterestColumn implements Column {
        ID("ID"),
        NAME("name"),
        DESCRIPTION("description"),
        REQUEST_STATUS("request_status"),
        ORIGINAL_POSTER_ID("original_poster_id"),
        POST_ID("post_id"),
        NOTIFY_OP("notify_op"),
        MODERATOR_ID("moderator_id"),
        DENY_REASON("deny_reason");
        private final String column;
    }

    // EPHEMERAL MESSAGE
    @Getter
    @RequiredArgsConstructor
    public enum EphemeralMessageColumn implements Column {
        ID("ID"),
        MESSAGE_ID("message_id"),
        CHANNEL_ID("channel_id"),
        DELETE_AT("delete_at");
        private final String column;
    }
}