package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.ServerTeam;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import ch.frily.yubot.service.ticket.TicketType;
import ch.frily.yubot.service.ticket.TicketTypeGroup;
import ch.frily.yubot.service.ticket.repository.TicketTypeControlRepository;
import ch.frily.yubot.util.MessageUtil;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;

import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static ch.frily.yubot.util.Util.getUsersByRole;

public class TeamlistMessage extends DynamicMessage {

    public TeamlistMessage() {
        setReactiveMessage(ReactiveMessageList.TEAMLIST);

        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setTitle(getTitle());
        embedBuilder.setColor(getColor());
        getFields().forEach(embedBuilder::addField);

        embedBuilder.setImage("attachment://" + TeamOrganigram.FILE_NAME);
        embedBuilder.setTimestamp(LocalDateTime.now());
        addEmbed(embedBuilder.build());
    }

    /**
     * The organigram is generated when the message is actually sent, not on instantiation.
     * Listing all messages (e.g. for the send modal) would otherwise download every avatar.
     */
    @Override
    protected MessageCreateData buildCreateData(List<MessageTopLevelComponent> messageComponents) {
        setFiles(List.of(TeamOrganigram.generate()));
        return super.buildCreateData(messageComponents);
    }

    public String getTitle() {
        Role teamRole = EnvKey.ROLE_YUTEAM.getAsRole();
        List<Member> teamMembers = teamRole == null ? List.of() : getUsersByRole(teamRole);
        Guild guild = EnvKey.GUILD_YUSERVER.getAsGuild();
        String guildName = guild == null ? "YuServer" : guild.getName();
        return String.format("%s's Team *(%s)*", guildName, teamMembers.size());
    }

    public Color getColor() {
        return new ch.frily.yubot.util.Color("#7699a9").get();
    }

    public List<MessageEmbed.Field> getFields() {
        List<MessageEmbed.Field> fields = new ArrayList<>();
        Arrays.stream(ServerTeam.values()).filter(ServerTeam::isEffectiveTeam).toList().forEach(team -> fields.add(generateFieldByRole(team.getName(), team.getRoles())));

        Role activeModRole = EnvKey.ROLE_ACTIVEMOD.getAsRole();
        List<Member> activeMods = activeModRole == null ? List.of() : getUsersByRole(activeModRole);

        if (activeMods.isEmpty()) {
            fields.add(new MessageEmbed.Field(
                    "Aktive Moderation *(0)*",
                    String.format("%s\n*Nicht besetzt*", activeModRole.getAsMention()),
                    false)
            );
        } else {
            fields.add(new MessageEmbed.Field(
                    String.format("Aktive Moderation *(%s)*", activeMods.size()),
                    activeModRole.getAsMention() + "\n" +
                            activeMods.stream().map(mod -> MessageUtil.escapeMarkdown(mod.getEffectiveName())).collect(Collectors.joining(", ")),
                    false)
            );
        }

        List<TicketType> openedTypes = Arrays.stream(TicketType.values()).filter(type -> {
            try {
                if (type.getGroup() != TicketTypeGroup.BEWERBUNG) return false;
                return !TicketTypeControlRepository.isTypeLocked(type);
            } catch (Exception e) {
                return false;
            }
        }).toList();

        List<Role> mappedTypes = openedTypes.stream().map(type -> switch (type) {
            case BEWERBUNG_CONNECTION ->  EnvKey.ROLE_CONNECTOR.getAsRole();
            case BEWERBUNG_MODERATION ->  EnvKey.ROLE_MODERATOR.getAsRole();
            case BEWERBUNG_EVENT ->  EnvKey.ROLE_EVENT.getAsRole();
            case BEWERBUNG_AWARENESS ->  EnvKey.ROLE_AWARENESS.getAsRole();
            default -> null;
        }).filter(Objects::nonNull).toList();

        if (!mappedTypes.isEmpty()) {
            fields.add(new MessageEmbed.Field(
                    "Wir suchen Teammitglieder*innen ✨",
                    String.format("Bist du daran Interessiert %s zu werden? Bewerbe dich in %s",
                            mappedTypes.stream().map(Role::getAsMention).collect(Collectors.joining(", ")),
                            EnvKey.CHANNEL_SUPPORT.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention()), false
            ));
        }


        return fields;
    }

    private MessageEmbed.Field generateFieldByRole(String name, List<Role> roles){
        String userList = "*Nicht besetzt*";
        int userCount = 0;
        List<Member> teammembers = new ArrayList<>();

        roles.forEach(role -> {
            teammembers.addAll(Util.getUsersByRole(role));
        });
        if (!teammembers.isEmpty()) {
            userList = teammembers.stream().map(member -> MessageUtil.escapeMarkdown(member.getEffectiveName())).collect(Collectors.joining("\n"));
            userCount = teammembers.size();
        }
        String roleMentions = String.join(", ", roles.stream().map(Role::getAsMention).toList());
        return new MessageEmbed.Field(
                String.format("%s *(%s)*", MessageUtil.extractText(name), userCount),
                roleMentions + "\n" + userList,
                true
        );
    }
}
