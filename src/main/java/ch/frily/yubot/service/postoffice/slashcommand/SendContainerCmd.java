package ch.frily.yubot.service.postoffice.slashcommand;

import ch.frily.yubot.container.ContainerContext;
import ch.frily.yubot.container.StaticContainerRegistry;
import ch.frily.yubot.exception.ThrowingConsumer;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import ch.frily.yubot.interaction.command.ISlashSubcommand;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Slf4j
public class SendContainerCmd implements ISlashSubcommand {
    @Override
    public String getName() {
        return "container";
    }

    @Override
    public String getDescription() {
        return "Sende ein container";
    }

    @Override
    public List<OptionData> getOptions() {
        return List.of(
                new OptionData(OptionType.STRING, "container", "Wähle ein container aus", true)
                        .addChoices(StaticContainerRegistry.sendable().stream().map(container -> { // replace by autocomplete
                            return new Command.Choice(humanizeEnumName(container.name()), container.name());
                        }).toList()
                        )
        );
    }

    @Override
    public void execute(@NotNull SlashCommandInteractionEvent event) {
        String containerValue = event.getOption("container").getAsString();
        List<Container> containers = StaticContainerRegistry.valueOf(containerValue)
                .getContainer(ContainerContext.of(event));

        try {
            event.getChannel()
                    .sendMessageComponents(containers).useComponentsV2()
                    .setAllowedMentions(List.of()).queue(ThrowingConsumer.wrap(event, message -> {
                        ReactiveMessageList dynamicMessage = ReactiveMessageList.fromRegistryName(containerValue);
                        if (dynamicMessage != null) {
                            dynamicMessage.remember(message);
                        }

                        event.reply("✅ Container \"" + humanizeEnumName(containerValue) + "\" erfolgreich aktualisiert.")
                                .setEphemeral(true)
                                .queue();
                    }));
        } catch (Exception e) {
            containers.forEach(container -> {
                log.info("Container '{}' couldn't be updated. Sending new message.", containerValue);
                event.getChannel().sendMessageComponents(container).useComponentsV2().queue();
            });

            event.reply("✅ Container \"" + humanizeEnumName(containerValue) + "\" erfolgreich gesendet.").setEphemeral(true).queue();
        }
    }

    private String humanizeEnumName(String enumValue) {
        return enumValue.toLowerCase().replace("_", "-");
    }
}
