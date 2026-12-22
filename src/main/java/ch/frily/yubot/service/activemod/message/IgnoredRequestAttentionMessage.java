package ch.frily.yubot.service.activemod.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.util.Util;

import java.time.LocalDateTime;

public class IgnoredRequestAttentionMessage extends DynamicMessage {

    public IgnoredRequestAttentionMessage() {
        setDeleteAfter(60);

        setContent("""
                Es hat sich niemand gemeldet. Der Server wird nun geschlossen.
                -# *<:timer:1522290651742339122> Nachricht wird <t:%d:R> gelöscht.*
                """, Util.toEpochSeconds(LocalDateTime.now().plusSeconds(60)));
    }
}
