package ch.frily.yubot.service.postoffice.entity;

import ch.frily.yubot.database.IEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * This represents a dynamic message object from the database
 * <p>
 *     This class is part of the {@link ch.frily.yubot.service.postoffice.DynamicMessage}.
 * </p>
 */
public class ReactiveMessage implements IEntity {
    /** a unique name to resolve the dynamic message*/
    @Getter
    @Setter
    private String name;

    @Getter
    @Setter
    private String channelId;

    @Getter
    @Setter
    private String messageId;
}
