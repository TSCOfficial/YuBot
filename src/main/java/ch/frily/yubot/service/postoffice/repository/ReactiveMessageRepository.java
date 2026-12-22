package ch.frily.yubot.service.postoffice.repository;

import ch.frily.yubot.database.DatabaseQuery;
import ch.frily.yubot.database.IRepository;
import ch.frily.yubot.database.Table;
import ch.frily.yubot.service.postoffice.ReactiveMessageData;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import lombok.extern.slf4j.Slf4j;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class ReactiveMessageRepository implements IRepository {

    @Override
    public Table getTable() {
        return Table.DYNAMIC_MESSAGE;
    }

    /**
     * Raw reference to a dynamic message.
     * <br>
     * This is used to be able to send a new dynamic message to a channel, where the specified message was deleted or is unreachable.
     * @param name registry name of the dynamic message
     * @param channelId current target channel id
     * @param messageId current target message id
     */
    public record DynamicMessageReference(String name, long channelId, long messageId) {
    }

    /**
     * Get a dynamic message reference by its registry name.
     * @param constantName the enum constant name of the reactive message from {@link ReactiveMessageList}
     * @return the reference to the dynamic message
     * @throws SQLException Database failure
     */
    public static DynamicMessageReference getDynamicMessageReference(String constantName) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.DYNAMIC_MESSAGE);
        query.select().where(Table.DynamicMessageColumn.NAME, DatabaseQuery.Operator.EQUALS, constantName);

        ResultSet resultSet = query.executeDataQuery();

        if (!resultSet.next()) {
            throw new NullPointerException("Reactive message " + constantName + " not found.");
        }

        long channelId = resultSet.getLong(Table.DynamicMessageColumn.CHANNEL_ID.getColumn());
        long messageId = resultSet.getLong(Table.DynamicMessageColumn.MESSAGE_ID.getColumn());

        return new DynamicMessageReference(constantName, channelId, messageId);
    }

    /**
     *
     * @param messageId
     * @return
     * @throws SQLException
     * @throws NullPointerException
     */
    public static DynamicMessageReference getDynamicMessageReference(long messageId) throws SQLException, NullPointerException {
        DatabaseQuery query = new DatabaseQuery(Table.DYNAMIC_MESSAGE);
        query.select().where(Table.DynamicMessageColumn.MESSAGE_ID, DatabaseQuery.Operator.EQUALS, messageId);

        ResultSet resultSet = query.executeDataQuery();

        if (!resultSet.next()) {
            throw new NullPointerException("Reactive message with id " + messageId + " not found.");
        }

        String name = resultSet.getString(Table.DynamicMessageColumn.NAME.getColumn());
        long channelId = resultSet.getLong(Table.DynamicMessageColumn.CHANNEL_ID.getColumn());

        return new DynamicMessageReference(name, channelId, messageId);
    }

    /**
     * retrieve a dynamic message by its registry name
     * @param name the registry name of the dynamic message
     * @return a {@link CompletableFuture}, consisting of the {@link ReactiveMessageData}
     * @throws SQLException Database failure
     */
    public static CompletableFuture<ReactiveMessageData> getDynamicMessage(String name) throws SQLException {
        DynamicMessageReference reference = getDynamicMessageReference(name);
        return ReactiveMessageData.retrieve(reference.name(), reference.channelId(), reference.messageId());
    }

    /**
     * Check if a reactive message is remembered
     * @param constantName the name of the reactive message, defined in {@link ReactiveMessageList}
     * @return
     * @throws SQLException
     */
    public static boolean exists(String constantName) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.DYNAMIC_MESSAGE);
        query.select(Table.DynamicMessageColumn.NAME)
                .where(Table.DynamicMessageColumn.NAME, DatabaseQuery.Operator.EQUALS, constantName);

        ResultSet resultSet = query.executeDataQuery();
        return resultSet.next();
    }

    public static void createDynamicMessage(ReactiveMessageData dynamicMessage) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.DYNAMIC_MESSAGE);
        query.insert(Table.DynamicMessageColumn.NAME, dynamicMessage.name());
        query.insert(Table.DynamicMessageColumn.CHANNEL_ID, dynamicMessage.message().getChannel().getIdLong());
        query.insert(Table.DynamicMessageColumn.MESSAGE_ID, dynamicMessage.message().getIdLong());

        query.executeQuery();
    }

    public static void deleteDynamicMessage(ReactiveMessageData dynamicMessage) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.DYNAMIC_MESSAGE);
        query.where(Table.DynamicMessageColumn.NAME, DatabaseQuery.Operator.EQUALS, dynamicMessage.name()).delete();
        query.executeQuery();
    }

    public static void updateDynamicMessage(ReactiveMessageData dynamicMessage) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.DYNAMIC_MESSAGE);
        query.update(Table.DynamicMessageColumn.CHANNEL_ID, dynamicMessage.message().getChannel().getIdLong());
        query.update(Table.DynamicMessageColumn.MESSAGE_ID, dynamicMessage.message().getIdLong());
        query.where(Table.DynamicMessageColumn.NAME, DatabaseQuery.Operator.EQUALS, dynamicMessage.name());

        query.executeQuery();
    }

    public static void upsertDynamicMessage(ReactiveMessageData dynamicMessage) throws SQLException {
        if (exists(dynamicMessage.name())) {
            updateDynamicMessage(dynamicMessage);
        } else {
            createDynamicMessage(dynamicMessage);
        }
    }
}
