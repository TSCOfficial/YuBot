package ch.frily.yubot.service.postoffice.repository;

import ch.frily.yubot.database.DatabaseQuery;
import ch.frily.yubot.database.EntityMapper;
import ch.frily.yubot.database.Table;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.entity.EphemeralMessage;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Message;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * This handles the database requests for ephemeral messages
 */
@Slf4j
public class EphemeralMessageRepository {

    public static List<EphemeralMessage> getOutdatedEphemeralMessages() throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.EPHEMERAL_MESSAGE);
        query.select();
        query.where(Table.EphemeralMessageColumn.DELETE_AT, DatabaseQuery.Operator.LESS_OR_EQUAL, OffsetDateTime.now());

        ResultSet rs = query.executeDataQuery();

        return EntityMapper.build(rs, EphemeralMessage.class);
    }

    public static void createEphemeralMessage(DynamicMessage messageStructure, Message originalMessage) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.EPHEMERAL_MESSAGE);
        query.insert(Table.EphemeralMessageColumn.ID, messageStructure.getId());
        query.insert(Table.EphemeralMessageColumn.MESSAGE_ID, originalMessage.getId());
        query.insert(Table.EphemeralMessageColumn.CHANNEL_ID, originalMessage.getChannelId());
        query.insert(Table.EphemeralMessageColumn.DELETE_AT, originalMessage.getTimeCreated().plusMinutes(messageStructure.getDeleteAfter()));

        query.executeQuery();
    }

    public static void deleteEphemeralMessage(String messageId) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.EPHEMERAL_MESSAGE);
        query.delete();
        query.where(Table.EphemeralMessageColumn.MESSAGE_ID, DatabaseQuery.Operator.EQUALS, messageId);

        query.executeQuery();
    }
}
