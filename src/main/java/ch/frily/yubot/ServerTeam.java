package ch.frily.yubot;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Role;

import java.util.*;

public enum ServerTeam {
    OWNER(
            "\uD83D\uDC51 Yu",
            "Yu, Inhaber*in des Servers",
            List.of(EnvKey.ROLE_OWNER.getAsRole()),
            true
    ),
    SERVER_LEITUNG(
            "⚙\uFE0F Server-Leitung",
            "Die Serverleitung (Leitungs-ticket)",
            List.of(
                    EnvKey.ROLE_SERVERLEITUNG.getAsRole()
            ),
            true
    ),
    ORGANISATION(
            "\uD83E\uDE9B Organisation",
            "Leitungen & Stellvertretungen aller Fachbereiche",
            List.of(
                    EnvKey.ROLE_ORGA.getAsRole()
            ),
            false
    ),
    MODERATION_LEITUNG(
            "\uD83D\uDEE0\uFE0F Moderator*innen-Leitung",
            "Die Moderations-Leitung und Stellvertretung",
            List.of(
                    EnvKey.ROLE_MODLEITUNG.getAsRole(),
                    EnvKey.ROLE_STVMODLEITUNG.getAsRole()
            ),
            true
    ),
    MODERATION_TEAM(
            "⚒\uFE0F Moderator*innen",
            "Das Moderations-Team",
            List.of(
                    EnvKey.ROLE_MODERATOR.getAsRole()
            ),
            true
    ),
    AWARENESS_LEITUNG(
            "\uD83C\uDF3F Awareness-Leitung",
            "Die Awareness-Leitung und Stellvertretung",
            List.of(
                    EnvKey.ROLE_AWARENESSLEITUNG.getAsRole(),
                    EnvKey.ROLE_STVAWARENESSLEITUNG.getAsRole()
            ),
            true
    ),
    AWARENESS_TEAM(
            "\uD83D\uDC9A Awareness-Team",
            "Das Awareness-Team",
            List.of(
                    EnvKey.ROLE_AWARENESS.getAsRole()
            ),
            true
    ),
    EVENT_LEITUNG(
            "\uD83C\uDF89 Event-Leitung",
            "Die Event-Leitung und Stellvertretung",
            List.of(
                    EnvKey.ROLE_EVENTLEITUNG.getAsRole(),
                    EnvKey.ROLE_STVEVENTLEITUNG.getAsRole()
            ),
            true
    ),
    EVENT_TEAM(
            "\uD83C\uDF8A Event-Team",
            "Das Event-Team",
            List.of(
                    EnvKey.ROLE_EVENT.getAsRole()
            ),
            true
    ),
    EVENT_HELPER(
            "\uD83C\uDF8A Event-Helfer*innen",
            "Die Event-Helferlein",
            List.of(
                    EnvKey.ROLE_EVENTHELPER.getAsRole()
            ),
            true
    ),
    CONNECTOR_LEITUNG(
            "🧵 Connector*innen-Leitung",
            "Die Connection-Leitung und Stellvertretung",
            List.of(
                    EnvKey.ROLE_CONNECTORLEITUNG.getAsRole(),
                    EnvKey.ROLE_STVCONNECTORLEITUNG.getAsRole()
            ),
            true
    ),
    CONNECTOR_TEAM(
            "🧵 Connector*innen",
            "Das Connection-Team",
            List.of(
                EnvKey.ROLE_CONNECTOR.getAsRole()
            ),
            true
    ),
    DEVELOPMENT_LEITUNG(
            "💻 Development-Leitung",
            "Die Entwicklungs-Leitung",
            List.of(
                    EnvKey.ROLE_DEVLEITUNG.getAsRole()
            ),
            true
    ),
    DEVELOPMENT_TEAM(
            "💻 Development-Team",
            "Das Entwicklungs-team",
            List.of(
                    EnvKey.ROLE_DEVELOPER.getAsRole()
            ),
            true
    ),
    DESIGN_TEAM(
            "🎨 Design",
            "Das Design-Team",
            List.of(
                    EnvKey.ROLE_DESIGN.getAsRole()
            ),
            true
    ),
    SOCIALMEDIA_LEITUNG(
            "\uD83D\uDCF1 SocialMedia-Leitung",
            "Die SocialMedia-Leitung",
            List.of(
                    EnvKey.ROLE_SOCIALMEDIALEITUNG.getAsRole()
            ),
            true
    ),
    SOCIALMEDIA_TEAM(
            "\uD83D\uDCF1 SocialMedia-Team",
            "Das SocialMedia-Team",
            List.of(
                    EnvKey.ROLE_SOCIALMEDIATEAM.getAsRole()
            ),
            true
    );

    @Getter
    final String name;

    /**
     * Description of the team
     * <p>
     *     May not be longer than 100 characters
     * </p>
     */
    @Getter
    final String description;

    @Getter
    final List<Role> roles;

    /** Whether its an actual team (true), or rather a group of roles with the same goal (false) */
    @Getter
    final boolean effectiveTeam;

    ServerTeam(String name, String description, List<Role> roles, boolean effectiveTeam) {
        this.name = name;
        this.description = description;
        this.roles = roles;
        this.effectiveTeam = effectiveTeam;
    }

    /**
     * Get all teams matching the given roles
     * <p>
     *     It filters the teams by role-count, to prevent smaller teams to be mistaken for a selected team,
     *     even if a bigger team was selected with the same (and more) roles than the smaller team.
     * </p>
     * @param roles
     * @return
     */
    public static List<ServerTeam> getTeamsByRoles(List<Role> roles) {
        HashSet<Role> roleSet = roles.stream().collect(HashSet::new, HashSet::add, HashSet::addAll);

        Comparator<ServerTeam> teamRoleSizeComperator = new Comparator<ServerTeam>()
        {
            @Override
            public int compare(ServerTeam o1, ServerTeam o2) {
                return Integer.compare(o1.getRoles().size(), o2.getRoles().size());
            }
        };

        List<ServerTeam> matchingTeams = new ArrayList<>();

        Arrays.stream(ServerTeam.values())
                .sorted(teamRoleSizeComperator.reversed())
                .forEachOrdered(team -> {
                    if (roleSet.containsAll(team.getRoles())) {
                        matchingTeams.add(team);
                        team.getRoles().forEach(roleSet::remove);
                    }
                });

        return matchingTeams;
    }
}
