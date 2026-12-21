package ch.frily.yubot.service.absence;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.absence.entity.Absence;
import ch.frily.yubot.service.absence.repository.AbsenceRepository;
import ch.frily.yubot.util.Color;
import ch.frily.yubot.util.MessageUtil;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.utils.FileUpload;

import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.List;

/**
 * Renders a compact month calendar showing who is absent on which day.
 * <p>
 * Each day cell lists the absent members as small chips marked with the icon of their {@link AbsenceType}
 * (taken from {@code resources/icon}, the same icons as the absence emojis).
 * If there are more absences than fit into a cell, the remaining ones are summarized as "+n".
 * The grid is filled up with the days of the adjacent months to complete the weeks.
 */
@Slf4j
public final class AbsenceCalendarChart {

    /** Render scale, the image is drawn in logical pixels and upscaled for a crisp result in Discord */
    private static final int SCALE = 2;

    private static final int PADDING = 12;
    private static final int GAP = 3;
    private static final int CELL_WIDTH = 84;
    private static final int CELL_HEIGHT = 56;
    private static final int TITLE_HEIGHT = 28;
    private static final int WEEKDAY_HEIGHT = 16;
    private static final int LEGEND_HEIGHT = 22;
    private static final int CHIP_HEIGHT = 11;
    private static final int CHIP_GAP = 2;
    private static final int CHIP_ICON_SIZE = 7;
    private static final int LEGEND_ICON_SIZE = 10;
    private static final int MAX_CHIPS = 3;

    private static final java.awt.Color BACKGROUND = new java.awt.Color(0x242429);
    private static final java.awt.Color TEXT = new java.awt.Color(0xE0E0E5);
    private static final java.awt.Color TEXT_MUTED = Color.LIGHT_GRAY;
    private static final java.awt.Color TODAY = Color.PLURPLE;
    private static final java.awt.Color HIGHLIGHT = new java.awt.Color(Color.PLURPLE.getRed(), Color.PLURPLE.getGreen(), Color.PLURPLE.getBlue(), 0.5f);

    private static final String[] WEEKDAYS = {"Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"};

    private static final Font BASE_FONT = new Font("DejaVu Sans", Font.PLAIN, 12);

    /**
     * How prominent a day is displayed. Days of the adjacent months are even less visible than past days.
     */
    private enum Visibility {
        NORMAL(new java.awt.Color(0x2E2F35), new java.awt.Color(0x29292F), TEXT, TEXT_MUTED, 1f),
        PAST(new java.awt.Color(0x28282D), new java.awt.Color(0x28282D), new java.awt.Color(0x6D6E75), new java.awt.Color(0x6D6E75), 0.45f),
        ADJACENT(new java.awt.Color(0x262629), new java.awt.Color(0x262629), new java.awt.Color(0x45464C), new java.awt.Color(0x45464C), 0.22f);

        final java.awt.Color cell;
        final java.awt.Color cellWeekend;
        final java.awt.Color text;
        final java.awt.Color subText;
        final float opacity;

        Visibility(java.awt.Color cell, java.awt.Color cellWeekend, java.awt.Color text, java.awt.Color subText, float opacity) {
            this.cell = cell;
            this.cellWeekend = cellWeekend;
            this.text = text;
            this.subText = subText;
            this.opacity = opacity;
        }
    }

    /** Icon of an absence type, pre-scaled for chips and the legend, plus the derived chip tint */
    private record TypeIcon(BufferedImage chipIcon, BufferedImage legendIcon, java.awt.Color tint) {}

    private static final Map<AbsenceType, TypeIcon> ICONS = loadIcons();

    private AbsenceCalendarChart() {}

    /**
     * Generate the calendar of the given month, including the adjacent days needed to complete the weeks
     * @param month the month to render
     * @param highlightFrom starting point to highlight the current days, that are being displayed on the current page
     * @param highlightTo ending point to highlight the current days, that are being displayed on the current page
     * @return the rendered calendar as png
     */
    public static FileUpload generate(YearMonth month, @Nullable LocalDate highlightFrom, @Nullable LocalDate highlightTo) throws SQLException {
        LocalDate gridStart = gridStart(month);
        LocalDate gridEnd = gridEnd(month);
        List<Absence> absences = AbsenceRepository.getAbsencesByDateSpan(
                gridStart.atStartOfDay(),
                gridEnd.plusDays(1).atStartOfDay()
        );
        return FileUpload.fromData(render(month, absences, highlightFrom, highlightTo), "absence-calendar.png");
    }

    private static LocalDate gridStart(YearMonth month) {
        LocalDate first = month.atDay(1);
        return first.minusDays(first.getDayOfWeek().getValue() - 1L);
    }

    private static LocalDate gridEnd(YearMonth month) {
        LocalDate last = month.atEndOfMonth();
        return last.plusDays(7L - last.getDayOfWeek().getValue());
    }

    private static byte[] render(YearMonth month, List<Absence> absences, @Nullable LocalDate highlightFrom, @Nullable LocalDate highlightTo) {
        LocalDate today = LocalDate.now(EnvKey.TIMEZONE.getAsZoneId());
        List<LocalDate> highlightRange = new ArrayList<>();
        if (highlightFrom != null && highlightTo != null) {
            highlightRange = highlightFrom.datesUntil(highlightTo).toList();
            highlightRange = new ArrayList<>(highlightRange);
            highlightRange.add(highlightTo);
        }
        LocalDate gridStart = gridStart(month);
        LocalDate gridEnd = gridEnd(month);
        int days = (int) (gridEnd.toEpochDay() - gridStart.toEpochDay()) + 1;
        int rows = days / 7;

        int width = PADDING * 2 + 7 * CELL_WIDTH + 6 * GAP;
        int gridTop = PADDING + TITLE_HEIGHT + WEEKDAY_HEIGHT;
        int gridHeight = rows * CELL_HEIGHT + (rows - 1) * GAP;
        int height = gridTop + gridHeight + LEGEND_HEIGHT + PADDING;

        BufferedImage image = new BufferedImage(width * SCALE, height * SCALE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.scale(SCALE, SCALE);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            g.setColor(BACKGROUND);
            g.fillRect(0, 0, width, height);

            drawTitle(g, month, absences, width);
            drawWeekdays(g);

            for (int index = 0; index < days; index++) {
                LocalDate date = gridStart.plusDays(index);
                int x = PADDING + (index % 7) * (CELL_WIDTH + GAP);
                int y = gridTop + (index / 7) * (CELL_HEIGHT + GAP);

                Visibility visibility = !YearMonth.from(date).equals(month) ? Visibility.ADJACENT
                        : date.isBefore(today) ? Visibility.PAST
                        : Visibility.NORMAL;
                drawDay(g, date, date.equals(today), visibility, isInDateRange(highlightRange, date), absencesOn(date, absences), x, y);
            }

            drawLegend(g, gridTop + gridHeight + 8);
        } finally {
            g.dispose();
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Abwesenheitskalender konnte nicht generiert werden", e);
        }
    }

    private static boolean isInDateRange(List<LocalDate> range, LocalDate point) {
        if (range == null || range.isEmpty())
            return false;
        return range.contains(point);
    }

    private static void drawTitle(Graphics2D g, YearMonth month, List<Absence> absences, int width) {
        g.setFont(BASE_FONT.deriveFont(Font.BOLD, 15f));
        g.setColor(TEXT);
        String title = "%s %d".formatted(MessageUtil.translateMonth(month.getMonth()), month.getYear());
        g.drawString(title, PADDING + 2, PADDING + 15);

        // only count absences that touch the displayed month itself, not the adjacent days
        LocalDateTime monthStart = month.atDay(1).atStartOfDay();
        LocalDateTime monthEnd = month.atEndOfMonth().plusDays(1).atStartOfDay();
        List<Absence> monthAbsences = absences.stream()
                .filter(absence -> absence.getStartDatetime().isBefore(monthEnd) && absence.getEndDatetime().isAfter(monthStart))
                .toList();
        long members = monthAbsences.stream().map(absence -> absence.getMember().getId()).distinct().count();
        String summary = members == 0
                ? "Keine Abwesenheiten"
                : "%d Abwesenheit%s ∙ %d Person%s".formatted(
                        monthAbsences.size(), monthAbsences.size() == 1 ? "" : "en",
                        members, members == 1 ? "" : "en");
        g.setFont(BASE_FONT.deriveFont(10f));
        g.setColor(TEXT_MUTED);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(summary, width - PADDING - 2 - fm.stringWidth(summary), PADDING + 14);
    }

    private static void drawWeekdays(Graphics2D g) {
        g.setFont(BASE_FONT.deriveFont(Font.BOLD, 9f));
        FontMetrics fm = g.getFontMetrics();
        int y = PADDING + TITLE_HEIGHT + 9;
        for (int i = 0; i < WEEKDAYS.length; i++) {
            g.setColor(i >= 5 ? Visibility.PAST.text : TEXT_MUTED);
            int x = PADDING + i * (CELL_WIDTH + GAP);
            g.drawString(WEEKDAYS[i], x + (CELL_WIDTH - fm.stringWidth(WEEKDAYS[i])) / 2, y);
        }
    }

    private static void drawDay(Graphics2D g, LocalDate date, boolean isToday, Visibility visibility,
                                boolean highlight, List<Absence> absences, int x, int y) {
        boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;

        g.setColor(isWeekend ? visibility.cellWeekend : visibility.cell);
        g.fill(new RoundRectangle2D.Float(x, y, CELL_WIDTH, CELL_HEIGHT, 7, 7));

        if (highlight) {
            g.setColor(HIGHLIGHT);
            g.fill(new RoundRectangle2D.Float(x + 0.75f, y + 0.75f, CELL_WIDTH - 1.5f, CELL_HEIGHT - 1.5f, 7, 7));
        }

        if (isToday) {
            g.setColor(TODAY);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new RoundRectangle2D.Float(x + 0.75f, y + 0.75f, CELL_WIDTH - 1.5f, CELL_HEIGHT - 1.5f, 7, 7));
        }

        // day number
        g.setFont(BASE_FONT.deriveFont(Font.BOLD, 10f));
        g.setColor(isToday ? TODAY.brighter() : visibility.text);
        g.drawString(String.valueOf(date.getDayOfMonth()), x + 5, y + 12);

        if (absences.isEmpty()) {
            return;
        }

        // absence count (top right)
        g.setFont(BASE_FONT.deriveFont(8.5f));
        g.setColor(visibility.subText);
        String count = String.valueOf(absences.size());
        g.drawString(count, x + CELL_WIDTH - 5 - g.getFontMetrics().stringWidth(count), y + 11);

        boolean overflow = absences.size() > MAX_CHIPS;
        int shownChips = overflow ? MAX_CHIPS - 1 : absences.size();
        int chipY = y + 16;
        for (int i = 0; i < shownChips; i++) {
            drawChip(g, absences.get(i), x + 3, chipY, CELL_WIDTH - 6, visibility);
            chipY += CHIP_HEIGHT + CHIP_GAP;
        }
        if (overflow) {
            g.setFont(BASE_FONT.deriveFont(8.5f));
            g.setColor(visibility.subText);
            g.drawString("+%d weitere".formatted(absences.size() - shownChips), x + 6, chipY + 8);
        }
    }

    private static void drawChip(Graphics2D g, Absence absence, int x, int y, int width, Visibility visibility) {
        TypeIcon icon = ICONS.get(absence.getType());
        Composite oldComposite = g.getComposite();

        // tinted background
        java.awt.Color tint = icon.tint();
        int tintAlpha = Math.round(tint.getAlpha() * visibility.opacity);
        g.setColor(new java.awt.Color(tint.getRed(), tint.getGreen(), tint.getBlue(), tintAlpha));
        g.fill(new RoundRectangle2D.Float(x, y, width, CHIP_HEIGHT, 4, 4));

        // type icon
        int iconY = y + (CHIP_HEIGHT - CHIP_ICON_SIZE) / 2;
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, visibility.opacity));
        g.drawImage(icon.chipIcon(), x + 2, iconY, CHIP_ICON_SIZE, CHIP_ICON_SIZE, null);
        g.setComposite(oldComposite);

        // name
        Font font = BASE_FONT.deriveFont(8f);
        g.setFont(font);
        g.setColor(visibility.text);
        int textX = x + 2 + CHIP_ICON_SIZE + 3;
        String name = ellipsize(displayable(absence.getMember().getEffectiveName(), font), g.getFontMetrics(), x + width - 2 - textX);
        g.drawString(name, textX, y + 8.5f);
    }

    private static void drawLegend(Graphics2D g, int y) {
        g.setFont(BASE_FONT.deriveFont(9f));
        FontMetrics fm = g.getFontMetrics();
        int x = PADDING + 2;
        for (AbsenceType type : AbsenceType.values()) {
            g.drawImage(ICONS.get(type).legendIcon(), x, y + 2, LEGEND_ICON_SIZE, LEGEND_ICON_SIZE, null);
            g.setColor(TEXT_MUTED);
            g.drawString(type.getLabel(), x + LEGEND_ICON_SIZE + 5, y + 10.5f);
            x += LEGEND_ICON_SIZE + 5 + fm.stringWidth(type.getLabel()) + 16;
        }
    }

    /**
     * Get all absences that overlap with the given day, sorted by severity and name
     */
    private static List<Absence> absencesOn(LocalDate date, List<Absence> absences) {
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        return absences.stream()
                .filter(absence -> absence.getStartDatetime().isBefore(dayEnd) && absence.getEndDatetime().isAfter(dayStart))
                .sorted(Comparator.comparing((Absence absence) -> absence.getType().ordinal())
                        .thenComparing(absence -> absence.getMember().getEffectiveName(), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * Load the absence type icons from {@code resources/icon/<type>.png}, pre-scale them and derive the chip tint.
     */
    private static Map<AbsenceType, TypeIcon> loadIcons() {
        Map<AbsenceType, TypeIcon> icons = new EnumMap<>(AbsenceType.class);
        for (AbsenceType type : AbsenceType.values()) {
            String path = "/icon/%s.png".formatted(type.name().toLowerCase(Locale.ROOT));
            BufferedImage source;
            try (InputStream in = AbsenceCalendarChart.class.getResourceAsStream(path)) {
                source = in == null ? null : ImageIO.read(in);
            } catch (IOException e) {
                source = null;
            }
            if (source == null) {
                // never fail the class initialization (would surface as an Error), use a neutral placeholder instead
                log.warn("Absence icon {} could not be loaded, using a placeholder", path);
                source = placeholderIcon();
            }
            icons.put(type, new TypeIcon(
                    scale(source, CHIP_ICON_SIZE * SCALE),
                    scale(source, LEGEND_ICON_SIZE * SCALE),
                    tintOf(source)
            ));
        }
        return icons;
    }

    private static BufferedImage placeholderIcon() {
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        try {
            g.setColor(TEXT_MUTED);
            g.fillRoundRect(0, 0, 32, 32, 8, 8);
        } finally {
            g.dispose();
        }
        return icon;
    }

    /** Downscale with area averaging, which keeps patterns (e.g. stripes) clean at small sizes */
    private static BufferedImage scale(BufferedImage source, int size) {
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        try {
            g.drawImage(source.getScaledInstance(size, size, Image.SCALE_AREA_AVERAGING), 0, 0, null);
        } finally {
            g.dispose();
        }
        return scaled;
    }

    /**
     * Derive the chip background from the icon: its average color, with an alpha based on how much
     * of the icon is covered. A fully filled icon results in a stronger tint than a striped one.
     */
    private static java.awt.Color tintOf(BufferedImage icon) {
        long r = 0, gr = 0, b = 0, alphaSum = 0;
        for (int y = 0; y < icon.getHeight(); y++) {
            for (int x = 0; x < icon.getWidth(); x++) {
                int argb = icon.getRGB(x, y);
                int a = argb >>> 24;
                r += (long) ((argb >> 16) & 0xFF) * a;
                gr += (long) ((argb >> 8) & 0xFF) * a;
                b += (long) (argb & 0xFF) * a;
                alphaSum += a;
            }
        }
        if (alphaSum == 0) {
            return new java.awt.Color(TEXT_MUTED.getRed(), TEXT_MUTED.getGreen(), TEXT_MUTED.getBlue(), 60);
        }
        double coverage = alphaSum / (255.0 * icon.getWidth() * icon.getHeight());
        int alpha = (int) Math.round(30 + 50 * coverage);
        return new java.awt.Color((int) (r / alphaSum), (int) (gr / alphaSum), (int) (b / alphaSum), alpha);
    }

    /** Remove characters (e.g. emojis) the font cannot render, to avoid placeholder boxes */
    private static String displayable(String text, Font font) {
        StringBuilder sb = new StringBuilder();
        text.codePoints().filter(font::canDisplay).forEach(sb::appendCodePoint);
        String result = sb.toString().strip();
        return result.isEmpty() ? "?" : result;
    }

    private static String ellipsize(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        List<Integer> codePoints = new ArrayList<>(text.codePoints().boxed().toList());
        while (!codePoints.isEmpty()) {
            codePoints.removeLast();
            StringBuilder sb = new StringBuilder();
            codePoints.forEach(sb::appendCodePoint);
            String candidate = sb.toString().stripTrailing() + "…";
            if (fm.stringWidth(candidate) <= maxWidth) {
                return candidate;
            }
        }
        return "…";
    }
}
