package ch.frily.yubot.service.absence.entity;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.database.IEntity;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.service.absence.AbsenceType;
import lombok.Getter;
import lombok.Setter;
import net.dv8tion.jda.api.entities.Member;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

public class Absence implements IEntity {
    @Getter
    @Setter
    private Integer id;

    @Getter
    @Setter
    private Member member;

    @Getter
    @Setter
    private LocalDateTime startDatetime;

    @Getter
    @Setter
    private LocalDateTime endDatetime;

    @Getter
    @Setter
    private AbsenceType type;

    @Getter
    @Setter
    private String reason;

    @Getter
    @Setter
    private boolean sendNotice;

    @Getter
    @Setter
    private LocalDateTime createdAt;

    @Getter
    @Setter
    private LocalDateTime updatedAt;

    public Absence() {
    }

    public Absence(Integer id, Member member, LocalDateTime startDatetime, LocalDateTime endDatetime, AbsenceType type, String reason, boolean sendNotice, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.member = member;
        this.startDatetime = startDatetime;
        this.endDatetime = endDatetime;
        this.type = type;
        this.reason = reason;
        this.sendNotice = sendNotice;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @Override
    public Object customMapping(Field field, Object value) {
        return switch (field.getName()) {
            case "member" -> {
                yield EnvKey.GUILD_YUSERVER.getAsGuild().getMemberById(value.toString());
            }
            case "fromDateTime", "toDateTime", "createdAt", "updatedAt" -> {
                yield LocalDateTime.parse(value.toString());
            }
            case "type" -> {
                yield AbsenceType.valueOf(value.toString());
            }
            default -> throw new InvalidStateException("Field %s couldn't be mapped ".formatted(field.getName()));
        };
    }
}
