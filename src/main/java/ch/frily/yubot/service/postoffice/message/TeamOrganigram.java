package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.ServerTeam;
import ch.frily.yubot.util.Util;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.ImageFormat;
import net.dv8tion.jda.api.utils.ImageProxy;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Draws the avatars of the team members into the organigram template ({@code resources/img/organigramm-yuteam.png}).
 * <p>
 *     The positions in {@link Box} are pixel coordinates of the template.
 *     They have to be adjusted, if the template gets changed.
 * </p>
 */
@Slf4j
public final class TeamOrganigram {

    public static final String FILE_NAME = "organigramm-yuteam.png";

    private static final String TEMPLATE_PATH = "/img/organigramm-yuteam.png";

    /** The template is upscaled, so that the small avatars stay recognizable when zooming in */
    private static final int SCALE = 2;

    /** Requested avatar size, Discord only offers powers of two */
    private static final int AVATAR_DOWNLOAD_SIZE = 128;
    private static final int DOWNLOAD_TIMEOUT_SECONDS = 10;

    private static final int AVATAR_GAP = 4;
    /** Width of the white ring that separates overlapping avatars */
    private static final int AVATAR_RING = 2;
    /** Maximum number of avatars per team, the remaining members are summarized as "+n" in an additional circle */
    private static final int MAX_AVATARS = 7;

    /** Distance the label of a team box is moved up, to make space for the avatars */
    private static final int LABEL_SHIFT = 17;

    private static final Color PLACEHOLDER = new Color(0xB5BAC1);
    private static final Color OVERFLOW = new Color(0x4E5058);

    /** Avatars by url. The url contains the avatar hash, so a changed avatar is never served from the cache */
    private static final Map<String, BufferedImage> AVATAR_CACHE = new ConcurrentHashMap<>();

    /** Boxes of the template, given by their outer border */
    enum Box {
        MODERATION_LEITUNG(100, 525),
        MODERATION_TEAM(100, 625),
        AWARENESS_LEITUNG(400, 525),
        AWARENESS_TEAM(400, 626),
        DEVELOPMENT_LEITUNG(700, 525),
        DEVELOPMENT_TEAM(700, 625),
        EVENT_LEITUNG(1000, 525),
        EVENT_TEAM(1000, 625),
        EVENT_HELPER(1000, 725),
        CONNECTOR_LEITUNG(1300, 525),
        CONNECTOR_TEAM(1300, 625),
        DESIGN_TEAM(1600, 525),
        SOCIALMEDIA_LEITUNG(1900, 520),
        SOCIALMEDIA_TEAM(1900, 616);

        private static final int WIDTH = 180;

        final int x;
        final int y;
        final int height;

        Box(int x, int y) {
            this(x, y, 60);
        }

        Box(int x, int y, int height) {
            this.x = x;
            this.y = y;
            this.height = height;
        }
    }

    private TeamOrganigram() {}

    /**
     * Generate the organigram with the current members of all teams.
     * <p>Blocks until the avatars are downloaded (at most {@value DOWNLOAD_TIMEOUT_SECONDS} seconds).</p>
     * @return the organigram as png
     */
    public static FileUpload generate() {
        Map<Box, List<ImageProxy>> proxies = new EnumMap<>(Box.class);
        for (ServerTeam team : ServerTeam.values()) {
            Box box = boxOf(team);
            if (box == null) continue;
            proxies.put(box, team.getRoles().stream()
                    .flatMap(role -> Util.getUsersByRole(role).stream())
                    .distinct()
                    .map(TeamOrganigram::avatarOf)
                    .toList());
        }

        loadAvatars(proxies.values().stream().flatMap(List::stream).toList());

        Map<Box, List<BufferedImage>> avatars = new EnumMap<>(Box.class);
        proxies.forEach((box, boxProxies) -> avatars.put(box, boxProxies.stream()
                .map(proxy -> AVATAR_CACHE.getOrDefault(proxy.getUrl(), placeholder()))
                .toList()));
        return FileUpload.fromData(render(avatars), FILE_NAME);
    }

    /** @return the box of the team, or null if the team is not part of the organigram */
    private static Box boxOf(ServerTeam team) {
        return switch (team) {
            case MODERATION_LEITUNG -> Box.MODERATION_LEITUNG;
            case MODERATION_TEAM -> Box.MODERATION_TEAM;
            case AWARENESS_LEITUNG -> Box.AWARENESS_LEITUNG;
            case AWARENESS_TEAM -> Box.AWARENESS_TEAM;
            case EVENT_LEITUNG -> Box.EVENT_LEITUNG;
            case EVENT_TEAM -> Box.EVENT_TEAM;
            case EVENT_HELPER -> Box.EVENT_HELPER;
            case CONNECTOR_LEITUNG -> Box.CONNECTOR_LEITUNG;
            case CONNECTOR_TEAM -> Box.CONNECTOR_TEAM;
            case DEVELOPMENT_LEITUNG -> Box.DEVELOPMENT_LEITUNG;
            case DEVELOPMENT_TEAM -> Box.DEVELOPMENT_TEAM;
            case DESIGN_TEAM -> Box.DESIGN_TEAM;
            case SOCIALMEDIA_LEITUNG -> Box.SOCIALMEDIA_LEITUNG;
            case SOCIALMEDIA_TEAM -> Box.SOCIALMEDIA_TEAM;
            default -> null;
        };
    }

    /** PNG is requested explicitly, since animated avatars default to webp, which ImageIO cannot read */
    private static ImageProxy avatarOf(Member member) {
        return member.getEffectiveAvatar(ImageFormat.PNG);
    }

    /** Download all avatars in parallel that are not cached yet. Failed downloads are skipped. */
    private static void loadAvatars(List<ImageProxy> proxies) {
        Map<String, ImageProxy> byUrl = new HashMap<>();
        proxies.forEach(proxy -> byUrl.put(proxy.getUrl(), proxy));

        // forget avatars that are not in use anymore
        AVATAR_CACHE.keySet().retainAll(byUrl.keySet());

        CompletableFuture<?>[] downloads = byUrl.entrySet().stream()
                .filter(entry -> !AVATAR_CACHE.containsKey(entry.getKey()))
                .map(entry -> entry.getValue().download(AVATAR_DOWNLOAD_SIZE)
                        .thenAccept(stream -> AVATAR_CACHE.put(entry.getKey(), readImage(stream)))
                        .orTimeout(DOWNLOAD_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                        .exceptionally(exception -> {
                            log.warn("Avatar {} could not be loaded, using a placeholder", entry.getKey(), exception);
                            return null;
                        }))
                .toArray(CompletableFuture[]::new);
        CompletableFuture.allOf(downloads).join();
    }

    private static BufferedImage readImage(InputStream stream) {
        try (stream) {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IOException("Unsupported image format");
            }
            return image;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static byte[] render(Map<Box, List<BufferedImage>> avatars) {
        BufferedImage template = readImage(Objects.requireNonNull(
                TeamOrganigram.class.getResourceAsStream(TEMPLATE_PATH), TEMPLATE_PATH));

        BufferedImage image = new BufferedImage(
                template.getWidth() * SCALE, template.getHeight() * SCALE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.scale(SCALE, SCALE);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            g.setColor(Color.WHITE);
            g.fillRect(0, 0, template.getWidth(), template.getHeight());
            g.drawImage(template, 0, 0, null);

            avatars.forEach((box, boxAvatars) -> {
                if (boxAvatars.isEmpty()) return;
                moveLabelUp(g, template, box);
                drawAvatars(g, boxAvatars, box.x + 8, box.y + 25, 30, Box.WIDTH - 16, true);
            });
        } finally {
            g.dispose();
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Organigramm konnte nicht generiert werden", e);
        }
    }

    /** The label is part of the template and vertically centered, so its pixels are moved */
    private static void moveLabelUp(Graphics2D g, BufferedImage template, Box box) {
        int labelHeight = 22;
        int labelY = box.y + (box.height - labelHeight) / 2;
        BufferedImage label = template.getSubimage(box.x + 3, labelY, Box.WIDTH - 6, labelHeight);

        g.setColor(Color.WHITE);
        g.fillRect(box.x + 3, box.y + 3, Box.WIDTH - 6, box.height - 6);
        g.drawImage(label, box.x + 3, labelY - LABEL_SHIFT, null);
    }

    /**
     * Draw the avatars in a row. They overlap, if they do not fit next to each other.
     */
    private static void drawAvatars(Graphics2D g, List<BufferedImage> avatars, int x, int y, int size, int width, boolean centered) {
        boolean overflow = avatars.size() > MAX_AVATARS;
        int shownAvatars = Math.min(avatars.size(), MAX_AVATARS);
        int slots = overflow ? shownAvatars + 1 : shownAvatars;

        double step = slots == 1 ? 0 : Math.min(size + AVATAR_GAP, (width - size) / (double) (slots - 1));
        double left = centered ? x + (width - size - step * (slots - 1)) / 2 : x;

        for (int i = 0; i < shownAvatars; i++) {
            drawCircle(g, avatars.get(i), left + i * step, y, size);
        }
        if (overflow) {
            double circleX = left + shownAvatars * step;
            drawRing(g, circleX, y, size);
            g.setColor(OVERFLOW);
            g.fill(new Ellipse2D.Double(circleX, y, size, size));

            String text = "+" + (avatars.size() - shownAvatars);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size * 2 / 5));
            g.setColor(Color.WHITE);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, (float) (circleX + (size - fm.stringWidth(text)) / 2.0),
                    (float) (y + (size - fm.getHeight()) / 2.0 + fm.getAscent()));
        }
    }

    private static void drawCircle(Graphics2D g, BufferedImage avatar, double x, double y, int size) {
        drawRing(g, x, y, size);

        // a texture instead of a clip, since clips are not antialiased
        int pixels = size * SCALE;
        BufferedImage scaled = new BufferedImage(pixels, pixels, BufferedImage.TYPE_INT_RGB);
        Graphics2D scaledGraphics = scaled.createGraphics();
        try {
            scaledGraphics.setRenderingHints(g.getRenderingHints());
            scaledGraphics.setColor(Color.WHITE);
            scaledGraphics.fillRect(0, 0, pixels, pixels);
            scaledGraphics.drawImage(avatar, 0, 0, pixels, pixels, null);
        } finally {
            scaledGraphics.dispose();
        }
        Ellipse2D circle = new Ellipse2D.Double(x, y, size, size);
        g.setPaint(new TexturePaint(scaled, circle.getBounds2D()));
        g.fill(circle);
    }

    private static void drawRing(Graphics2D g, double x, double y, int size) {
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(x - AVATAR_RING, y - AVATAR_RING, size + 2 * AVATAR_RING, size + 2 * AVATAR_RING));
    }

    private static BufferedImage placeholder() {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, PLACEHOLDER.getRGB());
        return image;
    }
}
