package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

public class LegalNoticeMessage extends DynamicMessage {

    // https://www.legalforge.app/blog/privacy-policy-for-discord-bot
    public LegalNoticeMessage() {
        useComponentsV2();
        addComponent(TextDisplay.of("# Datenschutzangaben"));
        addComponent(TextDisplay.of("-# Gemäss Sektion 5 der Discord Entwickler-Nutzungsbedingungen"));

        addComponent(TextDisplay.of("## Angaben zur verantwortlichen Person"));

        addComponent(TextDisplay.of("""
                Aliz Rose Frily
                
                Discord: \\@m.nt_lizzy (primär))
                E-Mail: contact@alizrose.ch
                """));

        addComponent(TextDisplay.of("## Ansprechpartner:in für datenschutzrechtlche Fragen"));
        addComponent(TextDisplay.of("Bei Fragen zum Datenschutz steht Aliz, unter den oben genannten Angaben, zur Verfügung."));

        addComponent(TextDisplay.of("## Verarbeitung personenbezogene Daten"));
        addComponent(TextDisplay.of("### Datenverarbeitung"));
        addComponent(TextDisplay.of("""
                Der YuBot entnimmt diverse Daten aus der offiziellen Discord API. Dazu gehören Daten aus Benutzerprofile (Profilbild, Profilbanner, Primäre Rollenfarbe, Nickname, Name, Discord-Account-ID, Präsenz-Status, Sprachkanal-Status, Rollen)), Nachrichten (Inhalte, Discord-Nachricht-ID, Discord-Kanal-ID, Zeitpunkt)) und Interaktionen (Slashcommands, Buttons, Modals, Contextmenus)), sowie den bei den Interaktionen angegebenen oder ausgewählten Optionen.
                Diese Daten dienen ausschliesslich für den korrekten Betrieb der vom YuBot angeboteten Funktionen.
                """));

        addComponent(TextDisplay.of("### Datenspeicherung"));
        addComponent(TextDisplay.of("""
                Der Yubot speichert bei der verarbeitung einige Daten, die ausschliesslich für den korrekten Betrieb des YuBots verwendet werden.
                Persistente Daten, die Discord selbst speichert und aus der Discord API entnommen werden können, werden lediglich als Referenz gespeichert. Es werden keine Nachrichteninhalte, Medien/Anhänge oder Ähnliches gespeichert.
                
                Gespeicherte Daten können folgende sein: Discord-Account-ID, Discord Name, Discord-Nachricht-ID, Zeitpunkt gesendeter Nachricht, Zeitpunkt bearbeiteter Nachricht, Discord-Kanal-ID. Ebenfalls werden Daten gespeichert, die durch die Benutzenden eigenständig, während Interaktionen, angegeben werden.
                Aus diesen Daten werden, für spezifische Zielgruppen, für sie Einsehbare, Aktivitätsprofile erstellt (Activemod)).
                
                Benutzende können eine Dossier ihrer gespeicherten Daten bei der Verantwortlichen Person anfragen. In diesem Dossier sind alle Daten vorhanden, welche im direkten zusammenhang mir ihrem Discord-Account zusammenhängt. Das zusammentragen der für das Dossier benötigte Daten, kann einige Tage dauern.
                """));

        addComponent(TextDisplay.of("### Datenlöschung"));
        addComponent(TextDisplay.of("""
                Benutzende können für einige Daten, die im Zusammenhang mit ihrem Discord-Account stehen, eine Löschung bei der Verantwortlichen Person beantragen. Einige Daten können aufgrund der Aufbewahrungsrechtlinie, und zur legalen Absicherung unseres Teams, nicht gelöscht werden.
                """));
        addComponent(TextDisplay.of("## Anwendbares Recht und Gerichtsstand"));
        addComponent(TextDisplay.of("Es gilt ausschliesslich Schweizer Recht. Das zuständige Regionalgericht sowie die Schlichtungsbehörde ist Emmental-Oberaargau."));

        addComponent(TextDisplay.of("## Nutzungsbestimmungen"));
        addComponent(TextDisplay.of("""
                Die Nutzung des YuBots ist nur für Personen gestattet, welche auf dem Discord-Server “Weirdos ✨️” sind und die Regeln des Discord-Servers, sowie den Discord ToS, einhalten.
                Die Nutzung der vom YuBot angebotenen Services dürfen ausschliesslich für die jeweils beschriebene bzw. angedachte Nutzung verwendet werden. Das Ausnutzen von allfälligen Sicherheitslücken, Berechtigungsfehlern, oder weiteren unbeabsichtigten Randfällen ist verboten. Jegliche Sicherheitslücke, Berechtigungsfehlern, Systemfehler oder unbeabsichtigte (Re-))Aktionen sind der Verantwortlichen Person umgehend zu melden.
                """));
        addComponent(Separator.createDivider(Separator.Spacing.LARGE));
        addComponent(TextDisplay.of("-# Vom 3. November 2026 (Stand 11. August 2026))"));
    }
}
