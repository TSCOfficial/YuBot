package ch.frily.yubot.service.activemod;

import ch.frily.yubot.service.activemod.repository.ActiveModControlRepository;
import ch.frily.yubot.service.activemod.repository.ActiveModRepository;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.exception.PermissionDeniedException;
import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.postoffice.DynamicMessageList;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;

import javax.annotation.Nullable;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

/**
 *
 * @param member the activemod
 * @param lastActivityAt when the activemod proved their activity the last time
 * @param activityRequestedAt when the activity request was sent (null if none were sent)
 * @param activityRequestMessageId the id of the activity request message, to be able to delete/modify (null if none were sent)
 * @param requestedAttentionMessageId the id of the request attention message, to be able to delete/modify (null if none were sent)
 */
public record ActiveMod(
        Member member,
        LocalDateTime lastActivityAt,
        @Nullable LocalDateTime activityRequestedAt,
        @Nullable Long activityRequestMessageId,
        @Nullable Long requestedAttentionMessageId) {

    /**
     * Gives the moderator the active-mod role or updates their activity if they already have the activemod-role.
     * @param member The active-moderator
     * @return A completed future with either
     * @throws SQLException
     */
    public static CompletableFuture<String> registerModerator(Member member) throws SQLException {
        if (!ActiveModControlRepository.isOptInAllowed()) {
            return CompletableFuture.failedFuture(
                    new PermissionDeniedException("Die Opt-in-Funktion wurde deaktiviert", "Du kannst dich momentan nicht Opt-in stellen.")
            );
        }
        if (member.getOnlineStatus() == OnlineStatus.OFFLINE) {
            return CompletableFuture.failedFuture(
                    new InvalidStateException("Du musst als <:status_online:1543868572609159239> Online, <:status_idle:1543868571443265557> Idle oder <:status_dnd:1543868569513623683> Do not disturb markiert sein, um Opt-in zu sein.", "Wenn du <:statusoffline:1543871842186567750> offline bist, sehen dich die Leute nicht.")
            );
        }

        Role activeMod = EnvKey.ROLE_ACTIVEMOD.getAsRole();
        if (member.getRoles().contains(activeMod)) {
            ActiveModRepository.updateModeratorActivity(member);
            DynamicMessageList.ACTIVE_MOD_DASHBOARD.update();
            return CompletableFuture.completedFuture("✅ Du hast deine Aktivität erfolgreich bestätigt.");
        }
        Guild guild = EnvKey.GUILD_YUSERVER.getAsGuild();
        return guild.addRoleToMember(member, activeMod).submit().thenApply(_ -> {

            try {
                Closure.deleteRequestedAttentionMessages();
                int activeModCount = Closure.getActiveMods().size();
                String countInfo = "Es sind nun **" + activeModCount + "** aktive Moderator\\*innen.";
                if (activeModCount == 1) {
                    countInfo = "Du moderierst den server momentan alleine.";
                }

                return "✅ Du wurdest als aktive\\*r moderator\\*in markiert.\n-# " + countInfo;

            } catch (Exception e) {
                return ExceptionHandler.fail(e);
            }
        });
    }
}
