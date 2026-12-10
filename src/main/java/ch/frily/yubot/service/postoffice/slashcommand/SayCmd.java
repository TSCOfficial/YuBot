package ch.frily.yubot.service.postoffice.slashcommand;

import ch.frily.yubot.interaction.command.ISlashSubcommand;
import ch.frily.yubot.EnvKey;
import ch.frily.yubot.message.MessageManager;
import ch.frily.yubot.service.postoffice.message.SayMessage;
import ch.frily.yubot.service.postoffice.modal.SendEditMessageModal;
import ch.frily.yubot.util.Util;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@Slf4j
public class SayCmd implements ISlashSubcommand {
    @Override
    public String getName() {
        return "say";
    }

    @Override
    public String getDescription() {
        return "Sende etwas über den YuBot";
    }

//    @Override
//    public List<OptionData> getOptions() {
//        return List.of(
//                new OptionData(OptionType.STRING, "text", "Der Text den du senden möchtest.", true),
//                new OptionData(OptionType.INTEGER, "delete-after", "Löscht die Nachricht nach angegebener Zeit (personalisierte Zeitangabe: In Minuten)", false, true)
//        );
//    }
//
//    @Override
//    public Map<String, List<Command.Choice>> getAutocomplete(CommandAutoCompleteInteractionEvent event) {
//        return Map.of(
//                "delete-after", List.of(
//                        new Command.Choice("1min", 1),
//                        new Command.Choice("2min", 2),
//                        new Command.Choice("5min", 5),
//                        new Command.Choice("10min", 10),
//                        new Command.Choice("15min", 15),
//                        new Command.Choice("30min", 30),
//                        new Command.Choice("1h", 60),
//                        new Command.Choice("2h", 120)
//                )
//        );
//    }

    @Override
    public List<Role> getAllowedRoles() {
        return Stream.of(
                EnvKey.ROLE_SERVERLEITUNG
        ).map(EnvKey::getAsRole).toList();
    }

    @Override
    public void execute(@NonNull SlashCommandInteractionEvent event) throws SQLException {
        SendEditMessageModal modal = new SendEditMessageModal();
        event.replyModal(modal.build()).queue();
//        OptionMapping textOption = Objects.requireNonNull(event.getOption("text"));
//        String text =  textOption.getAsString();
//        Integer deleteAfter = event.getOption("delete-after") != null ? event.getOption("delete-after").getAsInt() : 0;
//
//        SayMessage sayMessage = new SayMessage();
//        sayMessage.setContent(text);
//
//        event.getChannel().sendMessage(sayMessage.getAsCreateData()).queue(message -> {
//            MessageManager.getInstance().registerEphemeralMessage(sayMessage, message);
//            String deleteAfterInfo = "";
//            if (deleteAfter > 0) {
//                message.delete().queueAfter(deleteAfter, TimeUnit.SECONDS);
//                deleteAfterInfo = String.format(" und wird in %s gelöscht.", Util.calcDurationSeconds(deleteAfter));
//            }
//            event.reply(String.format("✅ Die Nachricht wurde erfolgreich gesendet%s", deleteAfterInfo.isBlank() ? "." : deleteAfterInfo)).setEphemeral(true).queue();
//        });
    }
}
