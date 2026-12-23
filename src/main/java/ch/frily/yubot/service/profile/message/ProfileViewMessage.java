package ch.frily.yubot.service.profile.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.interaction.select.ISelect;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.profile.Profile;
import ch.frily.yubot.service.profile.Setting;
import ch.frily.yubot.service.profile.SettingOnDisplayCtx;
import ch.frily.yubot.service.profile.Settings;
import ch.frily.yubot.service.profile.button.AddProfileBtn;
import ch.frily.yubot.service.profile.button.DeleteProfileBtn;
import ch.frily.yubot.service.profile.button.EditProfileBtn;
import ch.frily.yubot.service.profile.button.UseProfileBtn;
import ch.frily.yubot.service.profile.repository.ProfileRepository;
import ch.frily.yubot.service.profile.repository.SettingRepository;
import ch.frily.yubot.service.profile.select.ProfileUseSelect;
import ch.frily.yubot.util.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.emoji.CustomEmoji;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.ImageFormat;
import net.dv8tion.jda.api.utils.ImageProxy;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.ImagingOpException;
import java.io.ByteArrayOutputStream;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class ProfileViewMessage extends DynamicMessage {

    private static final Map<Role, Emoji> PRONOUN_ROLES = Map.ofEntries(
            Map.entry(EnvKey.ROLE_ERIHM.getAsRole(), EnvKey.EMOJI_PRONOMEN_ERIHM.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ERSIE.getAsRole(), EnvKey.EMOJI_PRONOMEN_ERSIE.getAsEmoji()),
            Map.entry(EnvKey.ROLE_SIEER.getAsRole(), EnvKey.EMOJI_PRONOMEN_SIEER.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ERDEY.getAsRole(), EnvKey.EMOJI_PRONOMEN_ERDEY.getAsEmoji()),
            Map.entry(EnvKey.ROLE_SIEIHR.getAsRole(), EnvKey.EMOJI_PRONOMEN_SIEIHR.getAsEmoji()),
            Map.entry(EnvKey.ROLE_SIEDEY.getAsRole(), EnvKey.EMOJI_PRONOMEN_SIEDEY.getAsEmoji()),
            Map.entry(EnvKey.ROLE_DEYDEREN.getAsRole(), EnvKey.EMOJI_PRONOMEN_DEYDEREN.getAsEmoji()),
            Map.entry(EnvKey.ROLE_DEYER.getAsRole(), EnvKey.EMOJI_PRONOMEN_DEYER.getAsEmoji()),
            Map.entry(EnvKey.ROLE_DEYSIE.getAsRole(), EnvKey.EMOJI_PRONOMEN_DEYSIE.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ES.getAsRole(), EnvKey.EMOJI_PRONOMEN_ES.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ERES.getAsRole(), EnvKey.EMOJI_PRONOMEN_ERES.getAsEmoji()),
            Map.entry(EnvKey.ROLE_SIEES.getAsRole(), EnvKey.EMOJI_PRONOMEN_SIEES.getAsEmoji()),
            Map.entry(EnvKey.ROLE_DEYES.getAsRole(), EnvKey.EMOJI_PRONOMEN_DEYES.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ESER.getAsRole(), EnvKey.EMOJI_PRONOMEN_ESER.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ESSIE.getAsRole(), EnvKey.EMOJI_PRONOMEN_ESSIE.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ESDEY.getAsRole(), EnvKey.EMOJI_PRONOMEN_ESDEY.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ALLE.getAsRole(), EnvKey.EMOJI_PRONOMEN_ALLE.getAsEmoji()),
            Map.entry(EnvKey.ROLE_KEINE.getAsRole(), EnvKey.EMOJI_PRONOMEN_KEINE.getAsEmoji()),
            Map.entry(EnvKey.ROLE_ANDEREFRAGEN.getAsRole(), EnvKey.EMOJI_PRONOMEN_ANDEREFRAGEN.getAsEmoji())
    );

    private static final List<Role> DM_ROLES = Stream.of(
            EnvKey.ROLE_DMOFFEN,
            EnvKey.ROLE_DMFRAGEN,
            EnvKey.ROLE_DM_GESCHLOSSEN
    ).map(EnvKey::getAsRole).toList();

    /** Whether the profile is owned by the person viewing the profile details */
    @Getter
    private boolean isOwnProfile = false;

    @Getter
    private final Member target;

    @Setter
    @Getter
    private Profile profile;

    @Getter
    private FileUpload profileBanner;

    /** Custom profiles of the target, only loaded for the own profile */
    private List<Profile> linkedProfiles = List.of();

    private boolean profileIsAlreadyInUse = false;

    private List<ContainerChildComponent> children = new ArrayList<>();

    public ProfileViewMessage(Member initiator, Member target) {
        useComponentsV2();
        if (target == null) {
            target = initiator;
        }
        if (initiator == target) {
            this.isOwnProfile = true;
        }
        this.target = target;
    }

    public CompletableFuture<ProfileViewMessage> buildAsync() {
        if (!isOwnProfile) {
            profile = null; // custom profiles are only visible to their owner
        }
        try {
            loadProfileStatus();
        } catch (SQLException e) {
            return ExceptionHandler.fail(e);
        }
        return buildProfileBanner()
                .thenApply(fileUpload -> {
                    this.profileBanner = fileUpload;
                    return this;
                })
                .exceptionally(ExceptionHandler::fail)
                .thenApply(container -> {
                    container.assembleContent();
                    return container;
                });
    }

    private void loadProfileStatus() throws SQLException {
        if (!isOwnProfile) {
            return;
        }
        linkedProfiles = ProfileRepository.getProfilesFromAccount(target);
        String currentProfileId = ProfileRepository.getCurrentUserProfile(target).map(Profile::profileId).orElse(null);
        String shownProfileId = profile != null ? profile.profileId() : null;
        profileIsAlreadyInUse = !linkedProfiles.isEmpty() && Objects.equals(currentProfileId, shownProfileId);
    }

    private void assembleContent() {
        children.add(MediaGallery.of(MediaGalleryItem.fromFile(profileBanner).withDescription(getBannerDescription())));
        if (BannerText.toDrawable(getDisplayedName()).isEmpty()) {
            // The banner can't show names which only consist of e.g. emojis
            children.add(TextDisplay.ofFormat("# %s", getDisplayedName()));
        }
        try {
            if (isOwnProfile) {
                assemblePrivateProfile();
            } else {
                assemblePublicProfile();
            }

        } catch (Exception e) {
            ExceptionHandler.handle(e);
        }
    }

    private void assemblePublicProfile() {
        if (getMemberDMStatus() != null) {
            children.add(TextDisplay.ofFormat("-# %s", getMemberDMStatus()));
        }
    }

    /**
     * Defines the private part of a profile, which only the user themself can see.
     */
    private void assemblePrivateProfile() {
        if (profile != null) {
            if (profile.proxy() != null) {
                children.add(TextDisplay.ofFormat("-# Proxy: %s", profile.proxy()));
            }
        } else {
            if (!linkedProfiles.isEmpty()) {
                children.add(TextDisplay.ofFormat("-# Standardprofil"));
            }
            if (getMemberDMStatus() != null) {
                children.add(TextDisplay.ofFormat("-# %s", getMemberDMStatus()));
            }
        }

        if (profile != null) {
            children.add(TextDisplay.ofFormat("**Kontoeinstellungen**"));
        } else {
            children.add(TextDisplay.ofFormat("**Einstellungen**"));
        }
        children.add(TextDisplay.ofFormat(buildSettingsText()));

        UseProfileBtn useProfileBtn = new UseProfileBtn();
        if (profileIsAlreadyInUse) {
            useProfileBtn.disable(true);
        } else if (profile != null) {
            useProfileBtn.addArgument("p", profile.profileId());
        }

        List<Button> profileControl = new ArrayList<>();

        // use profile
        if (!linkedProfiles.isEmpty()) {
            profileControl.add(useProfileBtn.build());
        }
        // add new profile btn
        if (Util.isPermitted(target, Stream.of(EnvKey.ROLE_DIDSYSTEM).map(EnvKey::getAsRole).toList())) {
            profileControl.add(new AddProfileBtn().build());
        }
        // edit & delete profile
        if (!linkedProfiles.isEmpty()) {

            if (profile != null) {
                EditProfileBtn editProfileBtn = new EditProfileBtn();
                editProfileBtn.addArgument("p", profile.profileId());
                profileControl.add(editProfileBtn.build());

                DeleteProfileBtn deleteProfileBtn = new DeleteProfileBtn();
                deleteProfileBtn.addArgument("p", profile.profileId());
                profileControl.add(deleteProfileBtn.build());
            }
        }


        if (!profileControl.isEmpty()) {
            children.add(Separator.createDivider(Separator.Spacing.SMALL));
            children.add(
                    ActionRow.of(profileControl)
            );
        }

        // profile select
        if (!linkedProfiles.isEmpty()) {
            ProfileUseSelect profileUseSelect = new ProfileUseSelect();
            profileUseSelect.setMember(target);
            profileUseSelect.setProfile(profile);

            children.add(
                    ActionRow.of(
                            profileUseSelect.build()
                    )
            );

            if (linkedProfiles.size() >= ISelect.MAX_SELECT_OPTIONS - 1) { // -1 because of the default profile in the selection
                children.add(TextDisplay.of("-# Es können nur 25 Optionen angezeigt werden. Verwende </profile show:1542519831729934447> um ein spezifisches Profil anzusehen."));
            }
        }
        addComponent(Container.of(children));
    }

    private String getDisplayedName() {
        return profile != null ? profile.name() : target.getEffectiveName();
    }

    /** Pronouns belong to the account, therefore custom profiles don't have any */
    private List<Emoji> getPronounEmojis() {
        if (profile != null) {
            return List.of();
        }
        return target.getRoles().stream().map(PRONOUN_ROLES::get).filter(Objects::nonNull).toList();
    }

    /**
     * @return whether the shown profile is in use, <code>null</code> if there are no custom profiles to choose from
     */
    private Boolean getActiveStatus() {
        return linkedProfiles.isEmpty() ? null : (Boolean) profileIsAlreadyInUse;
    }

    /** Alternative text for screen readers, as the banner is the only place with these details */
    private String getBannerDescription() {
        List<String> details = new ArrayList<>();
        details.add("Profil von " + getDisplayedName());

        List<Emoji> pronouns = getPronounEmojis();
        if (!pronouns.isEmpty()) {
            details.add("Pronomen: " + pronouns.stream().map(Emoji::getName).collect(Collectors.joining(", ")));
        }
        if (getActiveStatus() != null) {
            details.add("Status: " + (getActiveStatus() ? "Aktiv" : "Inaktiv"));
        }

        String description = String.join(" | ", details);
        return description.substring(0, Math.min(description.length(), MediaGalleryItem.MAX_DESCRIPTION_LENGTH));
    }

    private String getMemberDMStatus() {
        return target.getRoles().stream().filter(DM_ROLES::contains).findFirst().map(Role::getName).orElse(null);
    }

    private String buildSettingsText() {
        Map<String, String> settings;
        try {
            settings = mapSettings();
        } catch (SQLException e) {
            return ExceptionHandler.fail(e);
        }

        if (settings == null) {
            return "-# Keine Einstellungen gefunden. Stelle sie mit </profile setting:1542519831729934447> ein";
        }

        StringBuilder settingsSB = new StringBuilder();
        settings.forEach((key, value) -> {
            if (!"null".equals(value)) {
                settingsSB.append(String.format("`%s`: %s", key, value)).append("\n");
            }
        });
        return settingsSB.toString();
    }

    private Map<String, String> mapSettings() throws SQLException {
        Settings settings = SettingRepository.getSettings(target);
        if (settings == null) {
            return null;
        }

        Map<String, String> mappedSettings = new HashMap<>();
        for (Setting setting : Setting.values()) {
            try {
                Object rawValue = SettingRepository.getSetting(target, setting, setting.getDataType());
                if (rawValue == null) {
                    continue; // skip setting
                }

                String settingValue;
                if (!setting.getChoices().isEmpty() && setting.getOption() != null) {
                    settingValue = setting.getChoiceByValue(rawValue).label();
                } else if (setting.getChoices().isEmpty() && setting.getOption() != null) {
                    // custom text gets concat with " "
                    String rawText = String.valueOf(rawValue);
                    settingValue = rawText.isBlank() ? rawText : String.format("\"%s\"", rawText);
                } else {
                    SettingOnDisplayCtx displayCtx = new SettingOnDisplayCtx(setting, String.valueOf(rawValue));
                    settingValue = setting.getOnDisplay().apply(displayCtx);
                }

                mappedSettings.put(setting.getLabel(), settingValue);
            } catch (Exception e) {
                ExceptionHandler.fail(e);
            }
        }

        return mappedSettings;
    }

    private CompletableFuture<FileUpload> buildProfileBanner() {
        CompletableFuture<BufferedImage> bufferedBanner = BannerResolver.resolveGlobalBanner(target);
        CompletableFuture<BufferedImage> bufferedProfilePicture = fetchProfilePicture();
        List<CompletableFuture<BufferedImage>> bufferedPronouns = getPronounEmojis().stream()
                .filter(CustomEmoji.class::isInstance)
                .map(emoji -> fetchEmoji((CustomEmoji) emoji))
                .toList();
        CompletableFuture<Void> pronounsLoaded = CompletableFuture.allOf(bufferedPronouns.toArray(CompletableFuture[]::new));

        return pronounsLoaded.thenCompose(_ -> bufferedBanner).thenCombine(bufferedProfilePicture, (banner, profilePicture) -> {
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                BufferedImage composed = ProfileImageComposer.compose(
                        banner, profilePicture, getDisplayedName(),
                        bufferedPronouns.stream().map(CompletableFuture::join).filter(Objects::nonNull).toList(),
                        getActiveStatus());
                ImageIO.write(composed, "png", baos);
                return FileUpload.fromData(baos.toByteArray(), "profile-banner.png");
            } catch (Exception e) {
                log.info(e.getMessage());
                throw new CompletionException(new ImagingOpException("Failed to draw image"));
            }
        });
    }

    /** @return image of the emoji or <code>null</code>, a missing emoji shouldn't prevent the profile from being shown */
    private CompletableFuture<BufferedImage> fetchEmoji(CustomEmoji emoji) {
        return ImageFetcher.fetch(emoji.getImageUrl(ImageFormat.PNG))
                .exceptionally(e -> {
                    log.warn("Failed to load emoji {}: {}", emoji.getName(), e.getMessage());
                    return null;
                });
    }

    /**
     * fecthes the profilepicture of the current profile. If no profile is defined or the picture is invalid (null), the member-avatar is taken as fallback
     * @return Profile's-/Member's Avatar
     */
    private CompletableFuture<BufferedImage> fetchProfilePicture() {
        return ImageFetcher.fetch(getProfilePicture(false))
                .thenCompose(picture -> picture != null
                        ? CompletableFuture.completedFuture(picture)
                        : ImageFetcher.fetch(getProfilePicture(true)))
                .exceptionallyCompose(_ -> {
                    return ImageFetcher.fetch(getProfilePicture(true));
                });
    }

    private String getProfilePicture(boolean forceMemberProfile) {
        try {
            if (!forceMemberProfile && profile != null && profile.profilePicture() != null && !profile.profilePicture().isBlank()) {
                return new ImageProxy(profile.profilePicture()).getUrl(1024);
            }
            return target.getEffectiveAvatar(ImageFormat.PNG).getUrl(1024);
        } catch (Exception e) {
            return ExceptionHandler.fail(e);
        }
    }
}
