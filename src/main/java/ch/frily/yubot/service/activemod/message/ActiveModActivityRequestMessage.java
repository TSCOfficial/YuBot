package ch.frily.yubot.service.activemod.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.activemod.ActiveMod;
import ch.frily.yubot.service.activemod.Closure;
import ch.frily.yubot.service.activemod.button.ActiveModActivityProveBtn;
import ch.frily.yubot.service.activemod.button.ActiveModOptOutBtn;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.profile.repository.SettingRepository;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.entities.Role;

import java.awt.*;
import java.time.Instant;

public class ActiveModActivityRequestMessage extends DynamicMessage {

    private final ActiveMod activeMod;
    private final long epochTime;
    private final Role activeModRole;
    private final int activeModCount;

    public ActiveModActivityRequestMessage(ActiveMod activeMod) {
        this.activeMod = activeMod;
        this.epochTime = activeMod.lastActivityAt().atZone(EnvKey.TIMEZONE.getAsZoneId()).toEpochSecond();
        this.activeModRole = EnvKey.ROLE_ACTIVEMOD.getAsRole();
        this.activeModCount = Closure.getActiveMods().size() - 1; // mod-count without this mod

        setContent(activeMod.member().getAsMention());

        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(ch.frily.yubot.util.Color.RED);
        embed.setDescription(getDescription());

        addEmbed(embed.build());

        ActiveModOptOutBtn optOutBtn = new ActiveModOptOutBtn();
        optOutBtn.setDeleteMsgOnOptOut(true);
        ActionRow actionrow = ActionRow.of(new ActiveModActivityProveBtn().build(), optOutBtn.build());
        addComponent(actionrow);
    }

    public String getDescription() {
        boolean activeModSendInDm;
        try {
            activeModSendInDm = SettingRepository.getSettingsOrThrow(activeMod.member()).activeModSendInDm();
        } catch (Exception e) {
            activeModSendInDm = false;
        }
        StringBuilder builder = new StringBuilder();
        builder.append(String.format("## %s, bestätige deine Anwesenheit\n", activeMod.member().getEffectiveName()));
        builder.append(String.format("Deine letzte Aktivität war um <t:%d:T> (<t:%d:R>). Bitte bestätige deine Anwesenheit.\n", epochTime, epochTime));
        builder.append("Du kannst dich auch direkt opt-outen, falls du keine Kapazität mehr hast.\n");

        builder.append("\n");

        if (activeModCount > 1) {
            builder.append(String.format("Es sind noch **%d** weitere Moderatoren*innen aktiv (exkl. du).\n", activeModCount));
        } else if (activeModCount == 1) {
            builder.append("Es ist nur noch **1** weitere*r Moderator\\*in aktiv (exkl. du).\n");
        } else {
            builder.append("⚠️ Es sind **keine** weiteren Moderatoren\\*innen aktiv ausser du. Falls du nicht bestätigst oder keine Kapazität mehr hast, wird der Server geschlossen.\n");
        }

        builder.append(
                String.format("-# Du hast %d Minuten Zeit um deine Anwesenheit zu bestätigen. Falls du nicht bestätigst, wird dir die %s-Rolle automatisch entfernt.",
                        Closure.getMAX_NORMAL_ACTIVITY_REQUEST_RESPONSE_TIME(), activeModSendInDm ? "ActiveMod" : activeModRole
                )
        );

        return builder.toString();
    }
}
