package ch.frily.yubot.service.forummanager.message;

import ch.frily.yubot.service.forummanager.InterestForumManager;
import ch.frily.yubot.service.forummanager.button.AcceptInterestSubmissionBtn;
import ch.frily.yubot.service.forummanager.button.DenyInterestSubmissionBtn;
import ch.frily.yubot.service.forummanager.button.EditAndAcceptInterestSubmissionBtn;
import ch.frily.yubot.service.forummanager.entity.SpecialInterest;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NewInterestSubmittedMessage extends DynamicMessage {

    public NewInterestSubmittedMessage(Member member, SpecialInterest interest) {

        useComponentsV2();
        setAllowedMentions();

        List<ContainerChildComponent> children = new ArrayList<>();

        children.add(TextDisplay.of("## 📬 Neues Special-Interest eingesendet"));
        children.add(TextDisplay.ofFormat("""
                %s (%s) hat das Interest **%s** eingesendet.
                """, member.getAsMention(), member.getEffectiveName(), interest.getName()));
        children.add(TextDisplay.ofFormat("""
                ### Beschreibung
                "%s"
                """, interest.getDescription()));


        try {
            prepareSimilarInterests(interest);
        } catch (SQLException _) {}

        children.add(TextDisplay.ofFormat("-# <t:%d:s> (<t:%d:R>)", Util.toEpochSeconds(LocalDateTime.now()), Util.toEpochSeconds(LocalDateTime.now())));

        children.add(Separator.createDivider(Separator.Spacing.LARGE));
        children.add(TextDisplay.of("""
                -# Bearbeite die Einsendung, wenn es Tippfehler oder weitere kleinigkeiten gibt.
                -# Lehne die Einsendung ab, wenn das Thema bereits existiert, oder gegen die Serverregeln verstösst.
                """));

        AcceptInterestSubmissionBtn acceptBtn = new AcceptInterestSubmissionBtn();
        acceptBtn.addArgument("interestId", interest.getId());
        EditAndAcceptInterestSubmissionBtn editBtn = new EditAndAcceptInterestSubmissionBtn();
        editBtn.addArgument("interestId", interest.getId());
        DenyInterestSubmissionBtn denyBtn = new DenyInterestSubmissionBtn();
        denyBtn.addArgument("interestId", interest.getId());

        children.add(ActionRow.of(
                acceptBtn.build(), editBtn.build(), denyBtn.build()
        ));

        addComponent(Container.of(children));
    }

    private List<ContainerChildComponent> prepareSimilarInterests(SpecialInterest interest) throws SQLException {
        List<ContainerChildComponent> children = new ArrayList<>();
        List<SpecialInterest> similarInterests = InterestForumManager.getSimilarInterests(interest.getName(), 0.5);
        if (!similarInterests.isEmpty()) {
            children.add(TextDisplay.of("### Potenziell ähnliche Special-Interests"));
            for (SpecialInterest similarInterest : similarInterests) {
                children.add(TextDisplay.ofFormat("""
                    - "%s" (%s)
                    """, similarInterest.getName(), similarInterest.getPost().getJumpUrl()));
            }
        }
        return children;
    }
}
