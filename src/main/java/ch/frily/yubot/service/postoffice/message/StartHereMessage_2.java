package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.StageChannel;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;

public class StartHereMessage_2 extends DynamicMessage {

    public StartHereMessage_2() {
        useComponentsV2();

        addComponent(TextDisplay.ofFormat("""
                ## Communityfloor
                Dieser Bereich gehört euch :head_shaking_vertically:\s
                ⤷ Wenn der Server geöffnet ist könnt ihr hier über alle möglichen Themen schreiben und sprechen.
                
                %s ▸ hier könnt ihr miteinander schreiben\s
                %s ▸ hier könnt ihr euch gegenseitig nette Worte schreiben :heart_exclamation:\s
                %s ▸ hier könnt ihr euch einander vorstellen
                %s ▸ hier könnt ihr Yu Fanart aller Art reinschicken und bewundern :pencil2:
                %s ▸ hier könnt ihr eure eigenen Songtexte und Ideen posten :musical_note:
                %s ▸ hier könnt ihr zusammen je mit einem Wort eine lange Geschichte erzählen\s
                %s ▸ hier könnt ihr Memes über Yu posten
                %s ▸ hier könnt ihr euch über queere Themen austauschen und euch gegenseitig supporten :heart:
                %s ▸ hier könnt ihr mit internationalen User\\*innen kommunizieren\s
                %s ▸ hier könnt ihr andere User innen zitieren :speaking_head:\s
                %s ▸ hier könnt ihr euch über Demos austauschen
                %s ▸ hier könnt ihr Botbefehle nutzen
                %s ▸ hier könnt ihr euch über Konzerte oder Festivals, auf denen ihr Yu sehen könnt, unterhalten
                """,
                EnvKey.CHANNEL_LOBBY.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_GEGENSEITIGESPUSCHEN.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_STELLDICHVOR.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_FANART.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_LYRICLAB.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_KETTENBRIEF.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_YUMEMES.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_QUEERSPACE.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_INTERNATIONAL.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_ZITAT.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_DEMOS.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_BOTCHAT.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_YUKONZERTFESTIVALS.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER).getAsMention()
        ));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

        addComponent(TextDisplay.ofFormat("""
                ### ⪼ Foren
                %s ▸ hier könnt ihr eigene Kanäle erstellen. Diese müssen vorab vom Moderationsteam freigegeben werden
                %s ▸ hier könnt ihr dem Serverteam feedback geben :envelope:
                %s ▸ hier könnt ihr euch als Konzertbegleitung für andere anbieten, oder nach solcher fragen und euch zusammentun
                """,
                // forum
                EnvKey.CHANNEL_SPECIALINTERESTS.getAsChannel(ForumChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_FEEDBACK.getAsChannel(ForumChannel.class, EnvKey.GUILD_YUSERVER).getAsMention(),
                EnvKey.CHANNEL_KONZERTBEGLEITUNG.getAsChannel(ForumChannel.class, EnvKey.GUILD_YUSERVER).getAsMention()
        ));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

        addComponent(TextDisplay.ofFormat("""
                ### ⪼ Voice Channels
                Euch stehen mehrere Voice Channels zur Verfügung, einige davon haben eine Maximalanzahl an User\\*innen, damit diese nicht so unübersichtlich werden.
                Zusätzlich gibt es die Möglichkeit "Join to create", mit der ihr selbst einen Voice Channel erstellen könnt, indem ihr dem Voice %s beitretet. Dort könnt ihr den Namen und die maximale Anzahl der User\\*innen einstellen. Außerdem können euch andere Yu Fans Anfragen schicken, um diesen Vc´s joinen zu können. So könnt ihr euch in kleineren Gruppen zusammentun. ☎️
                
                Nicht wundern wenn von Zeit zur Zeit mal ein\\*e Moderator\\*in dem Voicechat joint und nach dem rechten sieht.
                """,
                // VCs
                EnvKey.CHANNEL_JOINTOCREATE.getAsChannel(VoiceChannel.class, EnvKey.GUILD_YUSERVER).getAsMention()
        ));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

        addComponent(TextDisplay.of("-# Das YuTeam wünscht euch viel spass! ❤️"));

    }
}
