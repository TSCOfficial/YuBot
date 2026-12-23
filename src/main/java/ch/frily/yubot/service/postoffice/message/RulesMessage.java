package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.utils.FileUpload;

import java.util.ArrayList;
import java.util.List;

public class RulesMessage extends DynamicMessage {
    
    public RulesMessage() {
        useComponentsV2();

        List<ContainerChildComponent> children = new ArrayList<>();
        
        children.add(MediaGallery.of(MediaGalleryItem.fromFile(
                FileUpload.fromData(getClass().getResourceAsStream("/img/regelwerk-header.png"), "regelwerk-header.png"))));
        children.add(TextDisplay.of(String.format("## Serverregeln von %s", EnvKey.GUILD_YUSERVER.getAsGuild().getName())));
        children.add(TextDisplay.of("-# *Vom 15. Juni 2026 (Stand 22. Dezember 2026)*"));

        children.add(TextDisplay.of(String.format("Dies sind die allgemein gültigen Regeln des öffentlichen Community-Servers: \"%s\". Sie sind entsprechend des Reglements verbindlich für alle Mitglieder des Discord-Servers.", EnvKey.GUILD_YUSERVER.getAsGuild().getName())));
        children.add(Separator.createInvisible(Separator.Spacing.LARGE));

        children.add(TextDisplay.of("### Inhaltsverzeichnis"));
        children.add(TextDisplay.of("""
                - §1 Zielsetzung
                - §2 Rechte und Pflichten einer Mitgliedschaft
                - §3 Recht des Anderen
                - §3a Rückmeldungen
                - §4 Inhalte für Erwachsene
                - §4a Jugendschutz
                - §5 Voicechats
                - §6 Spam
                - §6bis Echtgeldhandel
                - §6a Bewerbung anderer Discord Server
                - §6b Gruppierungen und Zugehörigkeitsmerkmale
                - §7 Umgang mit Regelbrüchen
                - §7a Strafumgehung
                - §7b Einspruchsrecht
                - §8 Server-Staff
                - §8a Server-Team Erkennungsmerkmale
                - §8b Entscheidungsverfahren
                - §9 Vergabe und Entzug erweiterter Rechte
                - §10 Datenschutzgrundverordnung (DSGVO)
                - §11 Zusätzliche Werke
                """));

        children.add(Section.of(Button.link("https://doc.einfachyu.de/share/3od59b6uhi/p/serverregeln-hhcK6YDHIr", "Serverregeln"),
                TextDisplay.of("**Sieh dir unsere Serverregeln direkt auf unserem DocMost an.**")
        ));

        children.add(Separator.createInvisible(Separator.Spacing.SMALL));

        children.add(Separator.createDivider(Separator.Spacing.LARGE));

        children.add(TextDisplay.of("-# Die Serverleitung behält sich das Recht vor, diese Regeln jederzeit, auch ohne Ankündigung, zu ändern. Solange man Mitglied dieses Servers ist, gelten die Regeln als aktzeptiert."));

        addComponent(Container.of(children));
    }
}
