package ch.frily.yubot.service.forummanager.message;

import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.service.forummanager.button.RejectSimilarInterestsBtn;
import ch.frily.yubot.service.forummanager.button.SelectSimilarInterestBtn;
import ch.frily.yubot.service.forummanager.entity.SpecialInterest;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AskSimilarInterestMessage extends DynamicMessage {

    /**
     *
     * @param registeringInterest the interest that the user wants to register
     * @param similarInterests existing interests that are similar to registeringInterest
     */
    public AskSimilarInterestMessage(SpecialInterest registeringInterest, List<SpecialInterest> similarInterests) {
        useComponentsV2();
        Objects.requireNonNull(similarInterests);
        if (similarInterests.isEmpty()) {
            throw new InvalidStateException("Liste der ähnlichen Special-Interests darf nicht leer sein.");
        }

        List<ContainerChildComponent> children = new ArrayList<>();
        if (similarInterests.size() == 1) {
            children.add(TextDisplay.ofFormat("## Meintest du \"%s\"?", similarInterests.getFirst().getName()));
            children.add(TextDisplay.ofFormat("Es existiert ein potenziell ähnliches Special-Interests. Bitte wähle aus, ob dieses existierende Interest zu deinem passt. Wenn nicht, kannst du dein Special-Interests mit dem darunterstehenden Button registrieren.", similarInterests.getFirst().getPost().getJumpUrl()));
            similarInterests.forEach(interest -> {
                children.add(createSimilarInterestSection(interest));
            });
        } else {
            children.add(TextDisplay.ofFormat("## Meintest du \"%s\",... ?", similarInterests.getFirst().getName()));
            children.add(TextDisplay.of("Es existieren %d potenzielle ähnliche Special-Interests. Bitte wähle aus, ob eins dieser existierenden Interests zu deinem passt. Wenn nicht, kannst du dein Special-Interest mit dem darunterstehenden Button registrieren."));
            similarInterests.forEach(interest -> {
                children.add(createSimilarInterestSection(interest));
            });
        }

        RejectSimilarInterestsBtn rejectSuggesionsBtn = new RejectSimilarInterestsBtn();
        rejectSuggesionsBtn.addArgument("interestId", registeringInterest.getId());
        children.add(ActionRow.of(
                rejectSuggesionsBtn.build()
        ));
        addComponent(Container.of(children));
    }

    private Section createSimilarInterestSection(SpecialInterest similarInterest) {
        SelectSimilarInterestBtn selectInterestBtn = new SelectSimilarInterestBtn();
        selectInterestBtn.addArgument("interestId", similarInterest.getId()); // uses local pseudo id to find interest from session storage
        return Section.of(
                selectInterestBtn.build(),
                TextDisplay.ofFormat("%s (%s)", similarInterest.getName(), similarInterest.getPost().getJumpUrl())
        );
    }
}
