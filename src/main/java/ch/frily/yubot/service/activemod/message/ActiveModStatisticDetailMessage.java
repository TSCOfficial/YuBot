package ch.frily.yubot.service.activemod.message;

import ch.frily.yubot.service.activemod.ActiveModStatisticChart;
import ch.frily.yubot.service.activemod.ActiveModTracking;
import ch.frily.yubot.service.activemod.button.ActiveModStatisticGoToHomeBtn;
import ch.frily.yubot.service.activemod.select.ActiveModTrackingDetailSelect;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.util.MessageUtil;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class ActiveModStatisticDetailMessage extends DynamicMessage {

    /**
     *
     * @param member The member to show the details for
     * @param activeModTrackingMap All data to be able to provide differences to other members
     */
    public ActiveModStatisticDetailMessage(Member member, Map<Member, List<ActiveModTracking>> activeModTrackingMap) {
        useComponentsV2();
        
        List<ActiveModTracking> activeModTrackings = activeModTrackingMap.get(member);
        
        List<ContainerChildComponent> children = new ArrayList<>();

        String activeTag = Util.isActiveMod(member) ? "<:active1:1527044015927721984><:active2:1527044016942616748><:active3:1527044018276536403>" : "";
        children.add(TextDisplay.ofFormat("# Statistik von %s %s", member.getEffectiveName(), activeTag));

        if (activeModTrackings.isEmpty()) {
            children.add(TextDisplay.of("Keine Daten vorhanden."));
        } else {
            activeModTrackings.sort(Comparator.comparing(ActiveModTracking::month)); // sort by month
            int totalModActiveTime = activeModTrackings.stream().mapToInt(ActiveModTracking::activeTime).sum();
            children.add(TextDisplay.ofFormat("**Totale aktive Zeit:** %s", Util.calcDuration(totalModActiveTime)));

            int totalActiveTimeOfAll = activeModTrackingMap.values().stream().flatMap(List::stream).mapToInt(ActiveModTracking::activeTime).sum();
            children.add(TextDisplay.ofFormat("**Totaler Beitrag:** %.0f%%", Util.calcPercentage(activeModTrackings.stream().mapToInt(ActiveModTracking::activeTime).sum(), totalActiveTimeOfAll)));

            children.add(Separator.createDivider(Separator.Spacing.LARGE));

            int index = 0;
            // this is used to be able to retrieve the correct data of the previous months while allowing a correct display of these data.
            // Both (view and data list) are january-december and get reversed at the end
            List<ContainerChildComponent> trackingViews = new java.util.ArrayList<>();
            for (ActiveModTracking activeModTracking : activeModTrackings) {
                if (index > 20) { // prevent container from being too long
                    break;
                }
                List<ActiveModTracking> thisMonthsActiveModTrackings = activeModTrackingMap.values().stream().flatMap(List::stream).toList()
                        .stream().filter(tracking -> tracking.month().equals(activeModTracking.month())).toList();


                int thisMonthsTotalActiveTime = thisMonthsActiveModTrackings.stream().mapToInt(ActiveModTracking::activeTime).sum();

                String differenceLastMonth = "";
                YearMonth lastMonth = activeModTracking.month().minusMonths(1);
                ActiveModTracking lastMonthTracking = activeModTrackings.stream()
                        .filter(tracking -> tracking.month().equals(lastMonth))
                        .findFirst()
                        .orElse(null);
                if (lastMonthTracking != null) {
                    String tendency = ActiveModTracking.calculateTendency(
                            activeModTracking.activeTime(), lastMonthTracking.activeTime(),
                            activeModTracking.month(), LocalDate.now());
                    differenceLastMonth = String.format("Vergleich zum %s: %s",
                            MessageUtil.translateMonth(lastMonthTracking.month().getMonth()).toLowerCase(), tendency);
                }



                StringBuilder monthDetail = new StringBuilder();
                monthDetail.append(String.format("### %s %d", MessageUtil.translateMonth(activeModTracking.month().getMonth()), activeModTracking.month().getYear())).append("\n");
                int activeTimePerDay = Math.round((float) activeModTracking.activeTime() / activeModTracking.month().lengthOfMonth());
                if (activeModTracking.month().equals(YearMonth.now())) {
                    activeTimePerDay = Math.round((float) activeModTracking.activeTime() / LocalDate.now().getDayOfMonth());
                }
                monthDetail.append(String.format("Aktive Zeit: %s (∅ %s/Tag)", Util.calcDuration(activeModTracking.activeTime()), Util.calcDuration(activeTimePerDay))).append("\n");
                if (!differenceLastMonth.isEmpty()) {
                    monthDetail.append(String.format("-# *%s*", differenceLastMonth)).append("\n");
                }
                monthDetail.append(String.format("Beitrag: %.0f%%", Util.calcPercentage(activeModTracking.activeTime(), thisMonthsTotalActiveTime)));

                trackingViews.add(TextDisplay.of(monthDetail.toString()));

                index++;
            }

            children.addAll(trackingViews.reversed());

            children.add(Separator.createInvisible(Separator.Spacing.SMALL));
            children.add(TextDisplay.ofFormat("-# %d / %d Monate werden angezeigt", index, activeModTrackings.size()));

        }

        children.add(MediaGallery.of(
                MediaGalleryItem.fromFile(new ActiveModStatisticChart().generateChart(activeModTrackingMap, member))
        ));


        children.add(Separator.createDivider(Separator.Spacing.LARGE));

        ActiveModTrackingDetailSelect detailSelect = new ActiveModTrackingDetailSelect();
        detailSelect.setActiveModTrackingMap(activeModTrackingMap);
        detailSelect.setSelectedMember(member);

        children.add(
                ActionRow.of(
                        detailSelect.build()
                )
        );
        children.add(
                ActionRow.of(
                        new ActiveModStatisticGoToHomeBtn().build()
                )
        );

        addComponent(Container.of(children));
    }
}
