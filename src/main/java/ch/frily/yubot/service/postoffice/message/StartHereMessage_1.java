package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.StageChannel;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;

public class StartHereMessage_1 extends DynamicMessage {
    
    public StartHereMessage_1() {
        useComponentsV2();

        addComponent(TextDisplay.ofFormat("# Willkommen bei %s!", EnvKey.GUILD_YUSERVER.getAsGuild().getName()));
        addComponent(TextDisplay.of("""
                Heyyy ihr Süßen und schön, dass ihr da seid! 🤞
                Weirdos soll ein Safe Space sein, an dem ihr euch wohlfühlen und genauso sein könnt, wie ihr seid. Macht es euch gemütlich, lernt neue Menschen kennen und genießt gemeinsam die Zeit auf unserem Server!
                """));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

        addComponent(TextDisplay.of("""
                ## Regeln und Server Team
                Damit dieser Ort für alle sicher und angenehm bleibt, gibt es natürlich ein paar Grundregeln zu beachten. Bitte schaut dafür im Server Guide bei den Regeln vorbei und lest sie euch in Ruhe durch.
                
                Direkt darunter findet ihr außerdem eine Übersicht über unser Server-Team. Dort könnt ihr sehen, aus welchen tollen Leuten unser Team besteht.
                """));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

        addComponent(TextDisplay.ofFormat("""
                ## Support & Awareness
                Wenn ihr Unterstützung benötigt, ist der %s eure erste Anlaufstelle.
                
                Fühlt ihr euch gerade nicht gut, braucht jemanden zum Reden oder möchtet euch mit einer Person aus unserem Awareness-Team austauschen, könnt ihr dort ein Awareness-Ticket öffnen. Unser Team ist immer gerne für euch da! ❤️
                
                Bei Fragen, Problemen oder wenn ihr einen möglichen Regelverstoß melden möchtet, könnt ihr stattdessen ein Support-Ticket erstellen. Nachdem ihr „Support“ ausgewählt habt, könnt ihr im nächsten Schritt das passende Thema für euer Anliegen wählen.
                """, EnvKey.CHANNEL_SUPPORT.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention()));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

        addComponent(TextDisplay.ofFormat("""
                ## Öffnung des Servers
                Der Server ist nur geöffnet, solange ausreichend Teammitglieder\\*innen anwesend sind, die sich um euch und mögliche Anliegen kümmern können. Ob der server geöffnet oder geschlossen ist, seht ihr anhand von %s.
                
                Sollte der Server zwischenzeitlich geschlossen sein, könnt ihr euch trotzdem in %s die Zeit vertreiben und gemeinsam versuchen, bis ins Unendliche zu zählen. 1️⃣6️⃣1️⃣
                Bitte achtet auch dort weiterhin auf die geltenden Regeln.
                """, EnvKey.CHANNEL_SERVERGESCHLOSSEN.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_COUNTING.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention()));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

        addComponent(TextDisplay.ofFormat("""
                ## Events
                Da wir diesen Ort gemeinsam mit Leben füllen möchten, dürfen natürlich auch Events nicht fehlen! ✨
                
                Unsere größeren Events finden auf der %s statt. Dort könnt ihr beitreten, zuhören und gemeinsam an Events teilnehmen, die von einer Person aus unserem Team moderiert werden.
                
                Für kleinere Aktionen können außerdem zeitweise separate Text- oder Voice-Channels erstellt werden. Dort könnt ihr euch austauschen, mitmachen und gemeinsam eine schöne Zeit verbringen. ☎️
                """, EnvKey.CHANNEL_LIVESTAGE.getAsChannel(StageChannel.class, EnvKey.GUILD_YUSERVER).getAsMention()));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

    }
}
