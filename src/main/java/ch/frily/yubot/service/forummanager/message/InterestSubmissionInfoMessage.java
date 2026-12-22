package ch.frily.yubot.service.forummanager.message;

import ch.frily.yubot.service.forummanager.button.SubmitNewInterestBtn;
import ch.frily.yubot.service.forummanager.entity.SpecialInterest;
import ch.frily.yubot.service.forummanager.repository.SpecialInterestRepository;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InterestSubmissionInfoMessage extends DynamicMessage {

    public InterestSubmissionInfoMessage() {

        setReactiveMessage(ReactiveMessageList.INTEREST_FORUM_DASHBOARD);
        useComponentsV2();

        List<ContainerChildComponent> children = new ArrayList<>();
        children.add(TextDisplay.of("# Special-Interests Forum - Neues Interests einsenden"));

        children.add(TextDisplay.of("In diesem Forum kann man in den verschiedenen Posts über die entsprechenden Themen quatschen. Falls es ein Thema noch nicht gibt, kannst du es hier einsenden."));

        children.add(TextDisplay.of("### Wie sende ich ein neues Special-Interest ein?"));
        children.add(TextDisplay.of("""
                Du kannst jederzeit ein neues Interest einsenden, indem du auf den darunterstehenden Button klickst. Du wirst durch die Einsendung geführt. Hier ist der Verlauf im Überblick:
                1. Namen angeben
                   -# Gib deinem Interest einen Namen. Dieser wird anschliessend auch als Post-Name im Interestforum verwendet.
                2. Beschreibung angeben
                   -# Gib deinem Interest eine Beschreibung. Diese wird ebenfalls als erste Nachricht bzw. als Postbeschreibung verwendet.
                3. Benachrichtigung erhalten?
                   -# Du kannst auswählen, ob du bei Änderungen deiner Einsendung, über DM, Benachrichtigt werden möchtest. (Standard: Aktiv)
                4. Freigabe durch Moderator:innen
                   -# Das Moderationsteam wird deine Einsendung anschliessend überprüfen und entsprechend Freigeben, oder ablehnen.
                """));
        children.add(TextDisplay.of("Bitte beachte, dass deine Einsendung den Serverregeln entspricht und nicht bereits ein ähnliches Special-Interest existiert."));

        try {
            children.addAll(preparePendingSubmissions());
        } catch (SQLException _) {}

        children.add(Separator.createInvisible(Separator.Spacing.SMALL));


        children.add(ActionRow.of(
                new SubmitNewInterestBtn().build()
                )
        );

        addComponent(Container.of(children));
    }

    private List<ContainerChildComponent> preparePendingSubmissions() throws SQLException {
        List<SpecialInterest> pendingInterests = SpecialInterestRepository.getInterests(SpecialInterest.RequestStatus.PENDING);
        List<String> preparedInterestNames = pendingInterests.stream().map(interest -> String.format("- \"%s\"", interest.getName())).toList();

        List<ContainerChildComponent> children = new ArrayList<>();
        if (!pendingInterests.isEmpty()) {
            children.add(Separator.createDivider(Separator.Spacing.LARGE));
            children.add(TextDisplay.ofFormat("### Ausstehende Interestfreigaben (%d)", pendingInterests.size()));
            children.add(TextDisplay.ofFormat("""
                    Folgende Special-Interests wurden eingesendet, befinden sich aber noch in Überprüfung:
                    %s
                    """, String.join("\n", preparedInterestNames)));
            children.add(Separator.createInvisible(Separator.Spacing.SMALL));
        }
        return children;
    }
}
