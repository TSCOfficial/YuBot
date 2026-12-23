package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

public class MentalHealthMessage_3 extends DynamicMessage {

    // Basiert auf https://ptb.discord.com/channels/1045025807065698314/1516042711273046087/1520524774067933264
    public MentalHealthMessage_3() {
        useComponentsV2();

        addComponent(Separator.createDivider(Separator.Spacing.LARGE));

        addComponent(TextDisplay.of("## \uD83C\uDDE8\uD83C\uDDED Schweiz"));

        addComponent(TextDisplay.of("""
                ### Notfallnummern
                Europäischer Notruf: 112
                Polizei: 117
                Feuerwehr: 128
                Rettungsdienst: 144
                Vergiftung: 145
                """));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.143.ch/", "Dargebotene Hand"),
                TextDisplay.of("""
                        ### Die Dargebotene Hand
                        Sorgentelefon für Menschen in schwierigen Lebenslagen - unabhängig von Alter und Thema.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 143"),
                TextDisplay.of("-# Jederzeit")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.147.ch/", "Pro Juventute"),
                TextDisplay.of("""
                        ### Pro Juventute
                        Beratung und Nothilfe für Kinder und Jugendliche.
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 147"),
                TextDisplay.of("-# Jederzeit")
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://mycheckpoint.ch/", "Checkpoint"),
                TextDisplay.of("""
                        ### Checkpoint
                        Gesundheitszentrum für die LGBTQ-Community.
                        """)
        ));
        addComponent(Separator.createInvisible(Separator.Spacing.LARGE));
        addComponent(Section.of(
                Button.link("https://www.opferhilfe-schweiz.ch/de/", "Opferhilfe Schweiz"),
                TextDisplay.of("""
                        ### Opferhilfe Schweiz
                        Für Betroffene von Gewalt (und Angehörige).
                        """),
                TextDisplay.of("<:phone:1526301451733696752> 142"),
                TextDisplay.of("-# Jederzeit - keine Notrufnummer, bei akuter Gefahr 117/144 wählen")
        ));
    }
}
