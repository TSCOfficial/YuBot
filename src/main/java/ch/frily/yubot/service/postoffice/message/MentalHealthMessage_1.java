package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

public class MentalHealthMessage_1 extends DynamicMessage {

    // Basiert auf https://ptb.discord.com/channels/1045025807065698314/1516042711273046087/1520524774067933264
    public MentalHealthMessage_1() {
        useComponentsV2();

        addComponent(TextDisplay.of("# Seelensorge und Beratungsstellen"));
        addComponent(TextDisplay.of("Hier findest du eine Liste an verschiedenen Seelensorge-Hotlines und Webseiten, oder Beratungsstellen."));
        addComponent(TextDisplay.of("-# Unser Awareness-Team versucht deren bestes zu geben, um dir zu helfen - du kannst sie direkt in <#1435267124888338432> kontaktieren. Unser Team ist jedoch nicht darauf trainiert."));

        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));

        addComponent(TextDisplay.of("## \uD83C\uDDE9\uD83C\uDDEA Deutschland"));
        addComponent(TextDisplay.of("""
                ### Notfallnummern
                Europäischer Notruf: 112
                Polizei: 110
                Rettungsdienst & Feuerwehr: 112
                Ärzte: 116117
                """));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.nummergegenkummer.de/", "Nummer gegen Kummer"),
                TextDisplay.of("""
                        ### Nummer gegen Kummer
                        Kostenlose, anonyme Beratung für Kinder und Jugendliche bei allen Sorgen und Problemen.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 116111 oder 0800 111 0 333"),
                TextDisplay.of("-# Montag bis Samstag, 14-20 Uhr")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.telefonseelsorge.de/", "TelefonSeelsorge DE"),
                TextDisplay.of("""
                        ### TelefonSeelsorge
                        Seelsorge und Krisenberatung für Menschen jeden Alters - telefonisch, per Chat oder E-Mail.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 0800 111 0 111 oder 0800 111 0 222"),
                TextDisplay.of("-# Jederzeit")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.anrufen-hilft.de/", "Anrufen Hilft"),
                TextDisplay.of("""
                        ### Anrufen Hilft
                        Hilfe bei sexuellem Missbrauch.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 0800 22 55 530"),
                TextDisplay.of("-# Mo., Mi., Fr. 9-14 Uhr & Di. Do. 15-20 Uhr")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.hilfetelefon.de/", "Hilfetelefon"),
                TextDisplay.of("""
                        ### Hilfetelefon
                        Beratung für von Gewalt betroffene Frauen und deren Angehörige.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 08000 116 016"),
                TextDisplay.of("-# Jederzeit")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://queermed-deutschland.de/", "Queermed DE"),
                TextDisplay.of("""
                        ### Queermed DE
                        Liste mit Queer-freundlichen Arztpraxen & Therapeuten.
                        """)
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://krisenchat.de/", "krisenchat"),
                TextDisplay.of("""
                        ### Krisenchat
                        Chat-Beratung für Kinder, Jugendliche & junge Erwachsene (bis 25).
                        """),
                TextDisplay.of("<:phone:1526301451733696752> WhatsApp/SMS: +49 1573 5998143"),
                TextDisplay.of("-# Jederzeit")
        ));
    }
}
