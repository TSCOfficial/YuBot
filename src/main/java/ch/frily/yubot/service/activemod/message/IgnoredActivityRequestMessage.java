package ch.frily.yubot.service.activemod.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.activemod.ActiveMod;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.button.DeleteMessageBtn;
import net.dv8tion.jda.api.components.actionrow.ActionRow;

public class IgnoredActivityRequestMessage extends DynamicMessage {

    public IgnoredActivityRequestMessage(ActiveMod activeMod) {
        long lastActivity = activeMod.lastActivityAt().atZone(EnvKey.TIMEZONE.getAsZoneId()).toEpochSecond();
        setDeleteAfter(60);
        setContent("""
                ❌ %s hat die Aktivitätsbestätigungsanfrage ignoriert.
                -# Zuletzt erkannte Aktivität war um <t:%d:T> (<t:%d:R>).
                """, activeMod.member().getAsMention(), lastActivity, lastActivity);
    }
}
