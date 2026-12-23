package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

public class MentalHealthMessage_2 extends DynamicMessage {

    // Basiert auf https://ptb.discord.com/channels/1045025807065698314/1516042711273046087/1520524774067933264
    public MentalHealthMessage_2() {
        useComponentsV2();

        addComponent(Separator.createDivider(Separator.Spacing.LARGE));

        addComponent(TextDisplay.of("## \uD83C\uDDE6\uD83C\uDDF9 Österreich"));

        addComponent(TextDisplay.of("""
                ### Notfallnummern
                Europäischer Notruf: 112
                Polizei: 133
                Feuerwehr: 122
                Rettungsdienst: 144
                """));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://oe3.orf.at/kummernummer/stories/2712988/", "Ö3"),
                TextDisplay.of("""
                        ### Ö3 - Kummernummer
                        Erstanlaufstelle für Menschen in persönlichen Notlagen.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 116 123"),
                TextDisplay.of("-# Täglich von 16-24 Uhr")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.telefonseelsorge.at/", "TelefonSeelsorge AT"),
                TextDisplay.of("""
                        ### TelefonSeelsorge
                        Vertraulicher Notrufdienst für Menschen in Krisensituationen.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 142"),
                TextDisplay.of("-# Jederzeit")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.rataufdraht.at/telefonberatung/", "Rat auf Draht"),
                TextDisplay.of("""
                        ### Rat auf Draht
                        Beratung für Kinder, Jugendliche und junge Erwachsene bei allen Problemen.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 147"),
                TextDisplay.of("-# Jederzeit")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://queermed.at/", "Queermed AT"),
                TextDisplay.of("""
                        ### Queermed AT
                        Liste mit Queer-freundlichen Arztpraxen & Therapeuten.
                        """)
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.frauenhelpline.at/", "Frauenhelpline"),
                TextDisplay.of("""
                        ### Frauenhelpline gegen Gewalt
                        Beratung für gewaltbetroffene Frauen und deren Angehörige.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 0800 222 555"),
                TextDisplay.of("-# Jederzeit")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://maennernotruf.at/", "Männernotruf"),
                TextDisplay.of("""
                        ### Männernotruf
                        Beratung für Männer in Krisensituationen.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 0800 246 247"),
                TextDisplay.of("-# Jederzeit")
        ));
    }
}
