package ch.frily.yubot.util;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.font.FontRenderContext;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.text.AttributedString;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prepares user-defined text (e.g. display names) to be drawn onto an image.
 * Characters missing in the base font are drawn with another installed font or dropped if there is none.
 */
public final class BannerText {

    private static final Font BASE_FONT = new Font("DejaVu Sans", Font.BOLD, 12);
    private static final String ELLIPSIS = "...";

    /** Fallback font per codepoint, empty if no installed font is able to display it */
    private static final Map<Integer, Optional<Font>> FALLBACK_FONTS = new ConcurrentHashMap<>();

    private BannerText() {}

    /**
     * @return the text reduced to what can be drawn, may be empty (e.g. if it only consists of emojis)
     */
    public static String toDrawable(String text) {
        StringBuilder drawable = new StringBuilder();
        text.codePoints().forEach(codePoint -> {
            if (Character.isWhitespace(codePoint)) {
                drawable.append(' ');
            } else if (isInvisible(codePoint)) {
                return;
            } else if (fontFor(codePoint).isPresent()) {
                drawable.appendCodePoint(codePoint);
            } else {
                // Decorative letters (e.g. 𝓐) have a plain equivalent
                Normalizer.normalize(Character.toString(codePoint), Normalizer.Form.NFKC).codePoints()
                        .filter(normalized -> fontFor(normalized).isPresent())
                        .forEach(drawable::appendCodePoint);
            }
        });
        return drawable.toString().replaceAll(" +", " ").strip();
    }

    /**
     * Shrinks the text down to the minimal size and truncates it, if it's still too wide.
     * @param text non-empty text returned by {@link #toDrawable(String)}
     */
    public static TextLayout fit(String text, float maxSize, float minSize, float maxWidth, FontRenderContext context) {
        TextLayout layout = layout(text, maxSize, context);
        if (layout.getAdvance() <= maxWidth) {
            return layout;
        }

        float size = Math.max(minSize, maxSize * maxWidth / layout.getAdvance());
        layout = layout(text, size, context);

        int[] codePoints = text.codePoints().toArray();
        for (int length = codePoints.length - 1; layout.getAdvance() > maxWidth && length > 0; length--) {
            layout = layout(new String(codePoints, 0, length).strip() + ELLIPSIS, size, context);
        }
        return layout;
    }

    public static TextLayout layout(String text, float size, FontRenderContext context) {
        AttributedString attributed = new AttributedString(text);
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            int end = i + Character.charCount(codePoint);
            attributed.addAttribute(TextAttribute.FONT, fontFor(codePoint).orElse(BASE_FONT).deriveFont(size), i, end);
            i = end;
        }
        return new TextLayout(attributed.getIterator(), context);
    }

    private static Optional<Font> fontFor(int codePoint) {
        if (BASE_FONT.canDisplay(codePoint)) {
            return Optional.of(BASE_FONT);
        }
        return FALLBACK_FONTS.computeIfAbsent(codePoint, key -> InstalledFonts.ALL.stream()
                .filter(font -> font.canDisplay(key))
                .findFirst()
                .map(font -> font.deriveFont(Font.BOLD)));
    }

    /** Joiners and variation selectors of emojis, control characters */
    private static boolean isInvisible(int codePoint) {
        return Character.isISOControl(codePoint)
                || Character.getType(codePoint) == Character.FORMAT
                || (codePoint >= 0xFE00 && codePoint <= 0xFE0F);
    }

    /** Loaded lazily, as most names don't need a fallback */
    private static final class InstalledFonts {
        // Java2D can't draw color fonts (they'd leave a blank space)
        private static final List<Font> ALL = Arrays.stream(GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts())
                .filter(font -> !font.getFontName().contains("Color"))
                .toList();
    }
}
