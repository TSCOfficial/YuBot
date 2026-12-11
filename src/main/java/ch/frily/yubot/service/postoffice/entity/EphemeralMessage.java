package ch.frily.yubot.service.postoffice.entity;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.database.IEntity;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.util.MessageUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Ephemeral messages are part of {@link DynamicMessage}. This class represents dynamic messages, that will be deleted by the system at a given time ({@link #deleteAt})
 */
public class EphemeralMessage implements IEntity {

    @Getter
    @Setter
    private String id;

    @Getter
    @Setter
    private String channelId;

    @Getter
    @Setter
    private String messageId;

    @Getter
    @Setter
    private LocalDateTime deleteAt;
}
