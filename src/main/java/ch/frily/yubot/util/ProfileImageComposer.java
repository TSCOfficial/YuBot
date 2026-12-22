package ch.frily.yubot.util;

import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.awt.Color;
import java.awt.font.TextLayout;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

@Slf4j
public class ProfileImageComposer {

    private static final int AVATAR_SIZE = 150;      // Ziel-Durchmesser des Avatars
    private static final int AVATAR_MARGIN = 40;      // Abstand zum linken Rand
    private static final int AVATAR_BORDER = 6;        // weißer Rand um den Avatar

    private static final int TEXT_X = AVATAR_MARGIN + AVATAR_SIZE + 34;
    private static final int TEXT_MARGIN_RIGHT = 40;
    private static final float NAME_SIZE = 54f;
    private static final float NAME_MIN_SIZE = 34f;

    private static final int DETAIL_HEIGHT = 52;       // Höhe der Zeile mit Status und Pronomen
    private static final int DETAIL_GAP = 12;
    private static final int ROW_GAP = 18;
    private static final float DETAIL_TEXT_SIZE = 26f;
    private static final int STATUS_PADDING = 20;

    private static final Color STATUS_ACTIVE = new Color(0x1E8E4E);
    private static final Color STATUS_INACTIVE = new Color(0x5C5F69);

    /**
     * @param name          name to display, characters that can't be drawn are omitted
     * @param pronounEmojis images of the pronoun emojis, may be empty
     * @param active        whether the profile is in use, <code>null</code> to omit the status
     */
    public static BufferedImage compose(BufferedImage banner, BufferedImage avatar, String name,
                                        List<BufferedImage> pronounEmojis, Boolean active) {
        BufferedImage canvas = new BufferedImage(
                banner.getWidth(), banner.getHeight(), BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        g.drawImage(banner, 0, 0, null);

        // Darken the banner, so that the text is readable on any image
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        BufferedImage roundedAvatar = makeCircular(avatar, AVATAR_SIZE);

        // Position
        int x = AVATAR_MARGIN;
        int y = (canvas.getHeight() - AVATAR_SIZE) / 2;

        // White border behind the profile
        g.setColor(Color.WHITE);
        g.fillOval(x - AVATAR_BORDER, y - AVATAR_BORDER,
                AVATAR_SIZE + AVATAR_BORDER * 2, AVATAR_SIZE + AVATAR_BORDER * 2);

        g.drawImage(roundedAvatar, x, y, null);

        drawDetails(g, canvas, BannerText.toDrawable(name), pronounEmojis, active);

        g.dispose();
        return canvas;
    }

    /** Draws the name with the status and pronouns below, vertically centered next to the avatar */
    private static void drawDetails(Graphics2D g, BufferedImage canvas, String name,
                                    List<BufferedImage> pronounEmojis, Boolean active) {
        int maxX = canvas.getWidth() - TEXT_MARGIN_RIGHT;
        boolean hasDetailRow = active != null || !pronounEmojis.isEmpty();

        TextLayout nameLayout = name.isEmpty() ? null
                : BannerText.fit(name, NAME_SIZE, NAME_MIN_SIZE, maxX - TEXT_X, g.getFontRenderContext());

        float nameHeight = nameLayout == null ? 0 : nameLayout.getAscent() + nameLayout.getDescent();
        float gap = nameLayout != null && hasDetailRow ? ROW_GAP : 0;
        float y = (canvas.getHeight() - nameHeight - gap - (hasDetailRow ? DETAIL_HEIGHT : 0)) / 2f;

        if (nameLayout != null) {
            g.setColor(Color.WHITE);
            nameLayout.draw(g, TEXT_X, y + nameLayout.getAscent());
        }

        int detailY = Math.round(y + nameHeight + gap);
        int x = TEXT_X;
        if (active != null) {
            x += drawStatus(g, x, detailY, active) + DETAIL_GAP;
        }
        drawEmojis(g, pronounEmojis, x, detailY, maxX);
    }

    /** @return width of the drawn status */
    private static int drawStatus(Graphics2D g, int x, int y, boolean active) {
        TextLayout label = BannerText.layout(active ? "Aktiv" : "Inaktiv", DETAIL_TEXT_SIZE, g.getFontRenderContext());
        int width = Math.round(label.getAdvance()) + STATUS_PADDING * 2;

        g.setColor(active ? STATUS_ACTIVE : STATUS_INACTIVE);
        g.fillRoundRect(x, y, width, DETAIL_HEIGHT, 20, 20);

        g.setColor(Color.WHITE);
        drawVerticallyCentered(g, label, x + STATUS_PADDING, y);
        return width;
    }

    private static void drawEmojis(Graphics2D g, List<BufferedImage> emojis, int x, int y, int maxX) {
        for (int i = 0; i < emojis.size(); i++) {
            BufferedImage emoji = emojis.get(i);
            int width = Math.max(1, Math.round((float) emoji.getWidth() * DETAIL_HEIGHT / emoji.getHeight()));

            // Keep space for the "+n" as long as there are more emojis to come
            int reserved = i < emojis.size() - 1 ? DETAIL_HEIGHT + DETAIL_GAP : 0;
            if (x + width + reserved > maxX) {
                g.setColor(Color.WHITE);
                drawVerticallyCentered(g, BannerText.layout("+" + (emojis.size() - i), DETAIL_TEXT_SIZE, g.getFontRenderContext()), x, y);
                return;
            }

            g.drawImage(emoji, x, y, width, DETAIL_HEIGHT, null);
            x += width + DETAIL_GAP;
        }
    }

    private static void drawVerticallyCentered(Graphics2D g, TextLayout text, int x, int y) {
        Rectangle2D bounds = text.getBounds();
        text.draw(g, x, (float) (y + (DETAIL_HEIGHT - bounds.getHeight()) / 2 - bounds.getY()));
    }

    private static BufferedImage makeCircular(BufferedImage source, int targetSize) {
        // Make sure the image is square
        int side = Math.min(source.getWidth(), source.getHeight());
        BufferedImage square = source.getSubimage(
                (source.getWidth() - side) / 2, (source.getHeight() - side) / 2, side, side);

        BufferedImage circular = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = circular.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Cut out circle
        g.setClip(new Ellipse2D.Float(0, 0, targetSize, targetSize));
        g.drawImage(square, 0, 0, targetSize, targetSize, null);
        g.dispose();

        return circular;
    }
}
