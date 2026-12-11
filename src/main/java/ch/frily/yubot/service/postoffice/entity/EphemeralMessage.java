package ch.frily.yubot.service.postoffice.entity;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.database.IEntity;
import ch.frily.yubot.exception.InvalidStateException;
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

@Slf4j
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

//    @Override
//    public Object customMapping(Field field, Object value) {
//        switch (field.getName()) {
//            case "channel" -> {
//                GuildChannel guildChannelById = EnvKey.GUILD_YUSERVER.getAsGuild().getGuildChannelById(value.toString());
//                return MessageUtil.getMessageChannelFromGuild(guildChannelById);
//            }
//            case "message" -> {
//                if (Objects.isNull(channel)) {
//                    throw new InvalidStateException("Can not fetch message from an unset channel");
//                }
//                Message message = channel.retrieveMessageById(value.toString()).complete();
//                log.info(String.valueOf(message));
//                return message;
//            }
//            default -> {
//                throw new InvalidStateException(String.format("Could not resolve customMapper for field: %s", field.getName()));
//            }
//        }
//    }
}
