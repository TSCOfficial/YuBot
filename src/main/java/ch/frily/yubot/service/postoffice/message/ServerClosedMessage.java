package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.button.AddServeropenRoleBtn;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.thumbnail.Thumbnail;
import net.dv8tion.jda.api.entities.emoji.Emoji;

import java.util.ArrayList;
import java.util.List;

public class ServerClosedMessage extends DynamicMessage {

    public ServerClosedMessage(){
        useComponentsV2();

        List<ContainerChildComponent> children = new ArrayList<>();
        children.add(Section.of(
                Thumbnail.fromUrl(EnvKey.GUILD_YUSERVER.getAsGuild().getIconUrl()),
                TextDisplay.of("## 🔒 Server geschlossen"),
                TextDisplay.of("Der Server ist momentan geschlossen. Während der Server geschlossen ist, hast du kein Zugriff auf Community channels.")
        ));

        children.add(Separator.createInvisible(Separator.Spacing.SMALL));

        children.add(TextDisplay.of("In der zwischenzeit kannst du dir Yu's Inhalte anschauen:"));
        children.add(ActionRow.of(
                Button.of(ButtonStyle.LINK, "https://open.spotify.com/intl-de/artist/3fePw6n7ygV222wnREArp6?si=bO9Y61msSLShf46qbsDPtQ", "Spotify", Emoji.fromCustom("spotify", 1513868764209348669L, false)),
                Button.of(ButtonStyle.LINK, "https://www.instagram.com/einfachyu/", "Instagram", Emoji.fromCustom("instagram", 1513868079711649805L, false)),
                Button.of(ButtonStyle.LINK, "https://tiktok.com/@einfachyu", "Tiktok", Emoji.fromCustom("tiktok", 1514163991331475526L, false)),
                Button.of(ButtonStyle.LINK, "https://www.youtube.com/channel/UC-aJNxT5dDuRZrc8MTNo5ag", "YouTube", Emoji.fromCustom("youtube", 1513868081653354666L, false))
        ));
        children.add(ActionRow.of(
                Button.of(ButtonStyle.LINK, "https://www.twitch.tv/einfachyu", "Twitch", Emoji.fromCustom("twitch", 1513866550615085196L, false)),
                Button.of(ButtonStyle.LINK, "https://losr.de", "Losr Shop", Emoji.fromCustom("shopping", 1533531377641984030L, false))
        ));

        children.add(Separator.createInvisible(Separator.Spacing.LARGE));

        children.add(Section.of(
                new AddServeropenRoleBtn().build(),
                TextDisplay.of("**Willst du benachrichtigt werden, wenn der Server wieder öffnet?**"),
                TextDisplay.of(String.format("Klicke auf den Button um die %s-Rolle zu erhalten.", EnvKey.ROLE_EROEFFNUNGSPING.getAsRole().getAsMention()))
        ));

        children.add(Separator.createDivider(Separator.Spacing.LARGE));
        children.add(TextDisplay.of("-# **Wieso ist der Server geschlossen?**"));
        children.add(TextDisplay.of("-# Zum Schutz des Safespaces, und damit auch der Community, schliesst sich der Server automatisch, sobald es keine aktive Moderator*innen mehr gibt."));

        addComponent(Container.of(children));
    }
}
