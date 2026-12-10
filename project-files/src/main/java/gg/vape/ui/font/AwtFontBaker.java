package gg.vape.ui.font;

import gg.vape.Vape;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.LineMetrics;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Map;

/**
 * Rasterizes the bundled TrueType fonts with Java2D into the single-channel
 * atlas the smooth font renderers upload to OpenGL.
 *
 * The recovered stb_truetype bake silently produced zero-size bitmaps for some
 * glyph/size combinations, which made individual letters disappear. Java2D
 * always produces a complete glyph coverage bitmap for every displayable
 * character, so the atlas is complete at every size.
 */
public final class AwtFontBaker {
    private static final int PADDING = 4;
    private static final float SUPERSAMPLE = 2.0f;

    private AwtFontBaker() {
    }

    /**
     * Bakes {@code codepoints} at {@code pixelSize} into {@code atlas}.
     *
     * @param outAscent receives the font ascent in pixels at the baked size,
     *                  used by the renderers for baseline placement
     * @return true when at least one glyph was rasterized
     */
    public static boolean bake(byte[] fontData, int[] codepoints, float pixelSize,
                               int atlasSize, byte[] atlas,
                               Map<Integer, SmoothFontGlyph> outGlyphs,
                               float[] outAscent) {
        try {
            Font base = Font.createFont(Font.TRUETYPE_FONT,
                    new ByteArrayInputStream(fontData));
            BufferedImage image = new BufferedImage(atlasSize, atlasSize,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                    RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setColor(Color.WHITE);
            // stb_truetype's pack size is a pixel height (hhea ascent-descent),
            // while AWT font size is the em size, which is ~35% larger for the
            // bundled fonts. Convert so the glyphs keep the original size.
            graphics.setFont(base.deriveFont(100.0f));
            java.awt.FontMetrics probe = graphics.getFontMetrics();
            float emHeight = probe.getAscent() + probe.getDescent();
            float awtSize = emHeight > 0.0f ? pixelSize * (100.0f / emHeight) * SUPERSAMPLE : pixelSize * SUPERSAMPLE;
            Font font = base.deriveFont(awtSize);
            graphics.setFont(font);
            FontRenderContext frc = graphics.getFontRenderContext();

            LineMetrics lineMetrics = font.getLineMetrics("Ag", frc);
            outAscent[0] = lineMetrics.getAscent() / SUPERSAMPLE;

            int cellX = PADDING;
            int cellY = PADDING;
            int rowHeight = 0;
            int baked = 0;
            Font fallbackFont = null;
            for (int codepoint : codepoints) {
                Font glyphFont = font;
                if (codepoint != 0 && codepoint != 32 && !font.canDisplay(codepoint)) {
                    // Latin Extended / non-Latin characters the bundled subset
                    // lacks (Turkish, etc.) come from a system font so the text
                    // is complete instead of dropping characters.
                    if (fallbackFont == null) {
                        fallbackFont = new Font("Segoe UI", Font.PLAIN, 1)
                                .deriveFont(awtSize);
                    }
                    if (!fallbackFont.canDisplay(codepoint)) {
                        continue;
                    }
                    glyphFont = fallbackFont;
                }
                String text = new String(Character.toChars(codepoint));
                GlyphVector vector = glyphFont.createGlyphVector(frc, text);
                Rectangle2D bounds = vector.getVisualBounds();
                double advance = vector.getGlyphMetrics(0).getAdvanceX();
                if (codepoint == 0) {
                    advance = 0.0;
                }
                // Quantise the ink box to whole pixels: the quad and the atlas
                // bitmap then line up exactly, so a 1:1 draw is pixel-perfect.
                // One pixel of margin so antialiased edges are never clipped.
                int inkLeft = (int) Math.floor(bounds.getX()) - 1;
                int inkTop = (int) Math.floor(bounds.getY()) - 1;
                int inkRight = (int) Math.ceil(bounds.getX() + bounds.getWidth()) + 1;
                int inkBottom = (int) Math.ceil(bounds.getY() + bounds.getHeight()) + 1;
                int inkWidth = Math.max(0, inkRight - inkLeft);
                int inkHeight = Math.max(0, inkBottom - inkTop);
                int cellWidth = inkWidth + PADDING * 2;
                int cellHeight = inkHeight + PADDING * 2;
                if (cellX + cellWidth > atlasSize - PADDING) {
                    cellX = PADDING;
                    cellY += rowHeight;
                    rowHeight = 0;
                }
                if (cellY + cellHeight > atlasSize) {
                    break;
                }
                if (inkWidth > 0 && inkHeight > 0) {
                    graphics.drawGlyphVector(vector,
                            (float) (cellX + PADDING - inkLeft),
                            (float) (cellY + PADDING - inkTop));
                }
                // Edge UVs: with a quad of exactly inkWidth x inkHeight pixels,
                // every pixel centre maps to a texel centre (perfect 1:1).
                float u0 = (cellX + PADDING) / (float) atlasSize;
                float v0 = (cellY + PADDING) / (float) atlasSize;
                float u1 = (cellX + PADDING + inkWidth) / (float) atlasSize;
                float v1 = (cellY + PADDING + inkHeight) / (float) atlasSize;
                outGlyphs.put(codepoint, new SmoothFontGlyph(
                        inkLeft / SUPERSAMPLE,
                        inkTop / SUPERSAMPLE,
                        inkRight / SUPERSAMPLE,
                        inkBottom / SUPERSAMPLE,
                        u0, v0, u1, v1,
                        (float) advance / SUPERSAMPLE));
                cellX += cellWidth;
                rowHeight = Math.max(rowHeight, cellHeight);
                baked++;
            }
            graphics.dispose();

            int usedRows = Math.min(atlasSize, cellY + rowHeight + PADDING);
            int[] row = new int[atlasSize];
            for (int y = 0; y < usedRows; y++) {
                image.getRGB(0, y, atlasSize, 1, row, 0, atlasSize);
                int offset = y * atlasSize;
                for (int x = 0; x < atlasSize; x++) {
                    // Java2D stores antialias coverage in the alpha channel for
                    // white text on a transparent buffer.
                    atlas[offset + x] = (byte) ((row[x] >>> 24) & 0xFF);
                }
            }
            Vape.debugLog("[font] Java2D baked " + baked + " glyphs at "
                    + pixelSize + "px, ascent=" + outAscent[0]);
            return baked > 0;
        } catch (Throwable t) {
            Vape.logThrowable(t);
            return false;
        }
    }
}
