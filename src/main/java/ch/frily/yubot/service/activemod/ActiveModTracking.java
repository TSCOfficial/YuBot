package ch.frily.yubot.service.activemod;

import net.dv8tion.jda.api.entities.Member;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

public record ActiveModTracking(
        Member moderator,
        int activeTime,
        LocalDateTime lastTimeActive,
        YearMonth month,
        int missedActivityRequestCount,
        int totalActivityRequestCount
        ) {

        public static String calculateTendency(int currentMonthMinutes, int lastMonthMinutes, YearMonth currentMonth, LocalDate today) {
                if (lastMonthMinutes == 0) {
                        return "📈 Neu";
                }

                int currentMonthDays = currentMonth.equals(YearMonth.from(today))
                        ? today.getDayOfMonth()
                        : currentMonth.lengthOfMonth();
                int lastMonthDays = currentMonth.minusMonths(1).lengthOfMonth();
                double relativeChange = ((double) currentMonthMinutes / currentMonthDays)
                        / ((double) lastMonthMinutes / lastMonthDays) - 1;
                long percentage = Math.round(relativeChange * 100);

                if (percentage > 0) {
                        return String.format("📈 +%d%%", percentage);
                }
                if (percentage < 0) {
                        return String.format("📉 %d%%", percentage);
                }
                return "➡️ 0%";
        }
}
