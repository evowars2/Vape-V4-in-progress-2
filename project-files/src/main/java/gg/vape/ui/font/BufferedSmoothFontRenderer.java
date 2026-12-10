/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  gg.vape.Vape
 *  gg.vape.ui.font.SmoothFontGlyph
 *  gg.vape.ui.font.SmoothFontRasterState
 *  gg.vape.ui.font.StbSmoothFontRenderer
 *  gg.vape.ui.font.stb.StbTrueTypeFontInfo
 *  gg.vape.utils.MutableColor
 *  gg.vape.utils.RenderThreadTaskQueue
 *  gg.vape.utils.render.BufferedGuiRenderPrimitives
 *  gg.vape.utils.render.BufferedRenderPrimitives
 *  gg.vape.utils.render.GlImageTexture
 *  gg.vape.wrapper.impl.Minecraft
 *  org.lwjgl.BufferUtils
 */
package gg.vape.ui.font;

import gg.vape.Vape;
import gg.vape.ui.font.AwtFontBaker;
import gg.vape.ui.font.FontManager;
import gg.vape.ui.font.SmoothFontGlyph;
import gg.vape.ui.font.SmoothFontRasterState;
import gg.vape.ui.font.SmoothFontRenderer;
import gg.vape.ui.font.StbSmoothFontRenderer;
import gg.vape.ui.font.stb.StbTrueTypeFontInfo;
import gg.vape.utils.MutableColor;
import gg.vape.utils.RenderThreadTaskQueue;
import gg.vape.utils.render.BufferedGuiRenderPrimitives;
import gg.vape.utils.render.BufferedRenderPrimitives;
import gg.vape.utils.render.GlImageTexture;
import gg.vape.wrapper.impl.GlStateManager;
import gg.vape.wrapper.impl.Minecraft;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class BufferedSmoothFontRenderer
extends SmoothFontRenderer {
    private float x;
    private Map<Integer, SmoothFontGlyph> R = new HashMap<Integer, SmoothFontGlyph>();
    private final float Z = 1.0f;
    private GlImageTexture i;
    private float q;

    private void u(double d, double d2, String string, int n, boolean bl, float f, boolean bl2) {
        SmoothFontRenderer smoothFontRenderer = Vape.INSTANCE.getFontManager().x(this.D);
        if (smoothFontRenderer instanceof StbSmoothFontRenderer) {
            StbSmoothFontRenderer stbSmoothFontRenderer = (StbSmoothFontRenderer)smoothFontRenderer;
            if (bl) {
                stbSmoothFontRenderer.u(string, d, d2, n, false, bl2);
            } else {
                stbSmoothFontRenderer.c(string, d, d2, n, false, bl2);
            }
        } else if (bl) {
            smoothFontRenderer.g(string, d, d2, n);
        } else {
            smoothFontRenderer.F(string, d, d2, n);
        }
    }

    public void T(String string, double d, double d2, int n, boolean bl, boolean bl2) {
        if (!bl) {
            this.v(string, d + 0.5, d2 + 0.5, Integer.MIN_VALUE);
            this.F(string, d, d2, n);
        } else {
            this.u(d, d2, string, n, true, 1.0f, bl2);
        }
    }

    public BufferedSmoothFontRenderer(byte[] byArray, int n, String string) {
        this.w(byArray, n, string);
    }

    private static Throwable a(Throwable throwable) {
        return throwable;
    }

    @Override
    public void t(String string, double d, double d2, Color color, Color color2, boolean bl) {
        this.g(string, d, d2, color, color2, bl, false);
    }

    public void W(String string, double d, double d2, Color color, boolean bl, boolean bl2) {
        int n = color.getRGB();
        if (color instanceof MutableColor) {
            n = ((MutableColor)color).l();
        }
        this.T(string, d, d2, n, bl, bl2);
    }

    @Override
    public double Y(String string, boolean bl) {
        string = Vape.INSTANCE.getFontSelector().W().s(string);
        double d = Vape.INSTANCE.getClientSettings().getGuiScaleFactor();
        String string2 = "";
        char[] cArray = string.toCharArray();
        for (int i = 0; i < cArray.length; ++i) {
            char c = cArray[i];
            if (c == '\u00a7') {
                ++i;
                continue;
            }
            string2 = string2 + c;
        }
        string = string2;
        float f = 1.0f;
        if (d != 1.0) {
            f *= (float)(1.0 / d);
        }
        if (!bl) {
            if (this.T.containsKey(string)) {
                return (Double)this.T.get(string);
            }
            double d2 = 0.0;
            for (int i = 0; i < string.length(); ++i) {
                char c = string.charAt(i);
                SmoothFontGlyph smoothFontGlyph = this.R.get((int)c);
                if (smoothFontGlyph == null) {
                    d2 += (double)Minecraft.getFontRenderer().getStringWidth(String.valueOf(c));
                    continue;
                }
                d2 += (double)(smoothFontGlyph.S * f);
            }
            this.T.put(string, d2);
            return d2;
        }
        float f2 = (float)this.D / 16.0f;
        if (d != 1.0) {
            f2 *= (float)(1.0 / d);
        }
        return (int)((float)Minecraft.getFontRenderer().getStringWidth(string) * f2);
    }

    @Override
    public double R(String string, boolean bl) {
        if (!bl) {
            float f = 0.6f;
            float f2 = (float)Vape.INSTANCE.getClientSettings().getGuiScaleFactor();
            if ((double)f2 != 1.0) {
                f *= 1.0f / f2;
            }
            return (float)this.D * f;
        }
        return 8.0f * ((float)this.D / 16.0f);
    }

    private void w(byte[] byArray, int n, String string) {
        HashSet<Integer> hashSet;
        block18: {
            int n2;
            if (string.contains("Proxima")) {
                --n;
            }
            hashSet = new HashSet<Integer>();
            for (n2 = 32; n2 <= 126; ++n2) {
                hashSet.add(n2);
            }
            for (n2 = 160; n2 <= 255; ++n2) {
                hashSet.add(n2);
            }
            for (n2 = 0x100; n2 <= 0x17F; ++n2) {
                hashSet.add(n2);
            }
            hashSet.add(0);
            String string2 = "chinese.properties.txt";
            byte[] byArray2 = Vape.readResource((String)string2);
            if (byArray2 != null) {
                try {
                    BufferedReader bufferedReader;
                    block17: {
                        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byArray2);
                        bufferedReader = new BufferedReader(new InputStreamReader((InputStream)byteArrayInputStream, StandardCharsets.UTF_8));
                        Throwable throwable = null;
                        try {
                            int n3;
                            while ((n3 = bufferedReader.read()) != -1) {
                                if (n3 < 32) continue;
                                hashSet.add(n3);
                            }
                            if (bufferedReader != null) break block17;
                            break block18;
                        }
                        catch (Throwable throwable2) {
                            try {
                                throwable = throwable2;
                                throw throwable2;
                            }
                            catch (Throwable throwable3) {
                                if (bufferedReader == null) {
                                    throw throwable3;
                                }
                                if (throwable == null) {
                                    bufferedReader.close();
                                    throw throwable3;
                                }
                                try {
                                    bufferedReader.close();
                                    throw throwable3;
                                }
                                catch (Throwable throwable4) {
                                    throwable.addSuppressed(throwable4);
                                    throw throwable3;
                                }
                            }
                        }
                    }
                    bufferedReader.close();
                }
                catch (Exception exception) {
                    Vape.logThrowable((Throwable)exception);
                }
            }
        }
        int[] nArray7 = hashSet.stream().mapToInt(Integer::intValue).toArray();
        Arrays.sort(nArray7);
        this.D = n;
        int n4 = 4096;
        StbTrueTypeFontInfo stbTrueTypeFontInfo = new StbTrueTypeFontInfo();
        if (SmoothFontRasterState.z((StbTrueTypeFontInfo)stbTrueTypeFontInfo, (byte[])byArray, (int)0) == 0) {
            Vape.debugLog((String)"Failed to init font information");
            return;
        }
        int[] nArray = new int[1];
        int[] nArray2 = new int[1];
        int[] nArray3 = new int[1];
        SmoothFontRasterState.x((StbTrueTypeFontInfo)stbTrueTypeFontInfo, (int[])nArray, (int[])nArray2, (int[])nArray3);
        this.q = nArray[0];
        int[] nArray4 = new int[1];
        int[] nArray8 = new int[1];
        int[] nArray5 = new int[1];
        int[] nArray6 = new int[1];
        SmoothFontRasterState.s((StbTrueTypeFontInfo)stbTrueTypeFontInfo, (int)72, (int[])nArray4, (int[])nArray8, (int[])nArray5, (int[])nArray6);
        float f = nArray6[0] - nArray8[0];
        float f2 = nArray[0] - nArray2[0];
        float f3 = f / f2;
        float f4 = 0.6f;
        float f5 = (float)this.D * (f4 / f3);
        byte[] byArray3 = new byte[n4 * n4];
        float[] awtAscent = new float[1];
        if (!AwtFontBaker.bake(byArray, nArray7, f5 * 0.6f, n4, byArray3, this.R, awtAscent)) {
            Vape.debugLog((String)"Java2D font bake failed");
            return;
        }
        this.q = awtAscent[0];
        this.x = 1.0f;
        ByteBuffer byteBuffer = BufferUtils.createByteBuffer((int)byArray3.length);
        byteBuffer.put(byArray3);
        byteBuffer.flip();
        RenderThreadTaskQueue.enqueue(() -> this.lambda$createFont$2(n4, byteBuffer));
    }

    public BufferedSmoothFontRenderer(String string, int n) {
        if (FontManager.y.size() == 0) {
            File[] fileArray = new File(System.getProperty("user.home") + "\\AppData\\Local\\Microsoft\\Windows\\Fonts").listFiles(BufferedSmoothFontRenderer::lambda$new$0);
            if (fileArray != null) {
                int n2 = fileArray.length;
                for (int i = 0; i < n2; ++i) {
                    File file = fileArray[i];
                    if (!file.exists()) continue;
                    FontManager.y.add(file.getAbsolutePath());
                }
            }
            if ((fileArray = new File(System.getenv("SystemRoot") + "\\Fonts").listFiles(BufferedSmoothFontRenderer::lambda$new$1)) != null) {
                for (File file : fileArray) {
                    if (!file.exists()) continue;
                    FontManager.y.add(file.getAbsolutePath());
                }
            }
        }
        byte[] byArray = new byte[]{};
        for (String string2 : FontManager.y) {
            if (!string2.contains(string)) continue;
            try {
                Vape.debugLog((String)("Found file attempting to read: " + string));
                File file = new File(string2);
                FileInputStream fileInputStream = new FileInputStream(file);
                byArray = new byte[(int)file.length()];
                fileInputStream.read(byArray);
                fileInputStream.close();
                break;
            }
            catch (Exception exception) {
                Vape.logThrowable((Throwable)exception);
                break;
            }
        }
        this.w(byArray, n, string);
    }

    private static boolean lambda$new$1(File file) {
        return file.isFile() && file.getName().endsWith(".ttf") || file.isDirectory();
    }

    public void B(String string, double d, double d2, int n, boolean bl, boolean bl2) {
        this.b(string, d - this.N(string) / 2.0, d2, n, bl, bl2);
    }

    public void b(String string, double d, double d2, int n, boolean bl, boolean bl2) {
        if (this.j) {
            string = Vape.INSTANCE.getFontSelector().W().s(string);
        }
        if (!bl) {
            if (string == null || string.length() == 0) {
                return;
            }
            int n2 = (n & 0xFF0000) >> 16;
            int n3 = (n & 0xFF00) >> 8;
            int n4 = n & 0xFF;
            int n5 = (n & 0xFF000000) >> 24;
            if (n5 < 0) {
                n5 += 256;
            }
            if (n5 == 0) {
                n5 = 255;
            }
            Color color = new Color(n2, n3, n4, n5);
            char[] cArray = new char[string.length()];
            Arrays.fill(cArray, '\u0000');
            int n6 = 0;
            String string2 = "";
            char[] cArray2 = string.toCharArray();
            for (int i = 0; i < cArray2.length; ++i) {
                char c = cArray2[i];
                if (c == '\u00a7') {
                    cArray[n6] = cArray2[++i];
                    continue;
                }
                string2 = string2 + c;
                ++n6;
            }
            string = string2;
            float f = 1.0f;
            float f2 = (float)Vape.INSTANCE.getClientSettings().getGuiScaleFactor();
            if ((double)f2 != 1.0) {
                f *= 1.0f / f2;
            }
            d2 += (double)(this.q * this.x * f);
            Color color2 = color;
            for (int i = 0; i < string.length(); ++i) {
                char c2 = string.charAt(i);
                SmoothFontGlyph smoothFontGlyph = this.R.get((int)c2);
                if (smoothFontGlyph == null) {
                    SmoothFontGlyph space = this.R.get(32);
                    if (space == null) continue;
                    d += (double)(space.S * f);
                    continue;
                }
                char c = cArray[i];
                if (c != '\u0000') {
                    float[] fArray = new float[3];
                    this.o(c, fArray);
                    color2 = new Color(fArray[0], fArray[1], fArray[2]);
                    if (c == 'r') {
                        color2 = color;
                    }
                }
                if (bl2) {
                    BufferedRenderPrimitives.drawFontGlyph((float)((float)d), (float)((float)d2), (SmoothFontGlyph)smoothFontGlyph, (GlImageTexture)this.i, (Color)color2, (float)f);
                } else {
                    BufferedGuiRenderPrimitives.drawFontGlyph((float)((float)d), (float)((float)d2), (SmoothFontGlyph)smoothFontGlyph, (GlImageTexture)this.i, (Color)color2, (float)f);
                }
                d += (double)(smoothFontGlyph.S * f);
            }
        } else {
            this.u(d, d2, string, n, false, 1.0f, bl2);
        }
    }

    private static boolean lambda$new$0(File file) {
        return file.isFile() && file.getName().endsWith(".ttf") || file.isDirectory();
    }

    @Override
    public void g(String string, double d, double d2, int n) {
        this.T(string, d, d2, n, false, false);
    }

    @Override
    public void i(String string, double d, double d2, Color color) {
        char[] cArray = string.toCharArray();
        int n = cArray.length;
        for (int i = 0; i < n; ++i) {
            Character c = Character.valueOf(cArray[i]);
            this.f(c.toString(), d, d2, color);
            d2 += this.d(c.toString()) * 0.9;
        }
    }

    @Override
    public void O(String string, double d, double d2, int n, boolean bl) {
        this.b(string, d, d2, n, bl, false);
    }

    private void lambda$createFont$2(int n, ByteBuffer byteBuffer) {
        this.i = GlImageTexture.create((int)n, (int)n, (ByteBuffer)byteBuffer, (int)6403, (int)9987, (int)10497);
        // Only the first mip level is needed for the 2x downscale. Deeper
        // levels would blur cells into each other.
        int previous = GlStateManager.p();
        GlStateManager.bindTexture((int)this.i.textureId);
        GL11.glTexParameteri((int)3553, (int)33085, (int)1);
        GlStateManager.bindTexture(previous);
    }

    public void g(String string, double d, double d2, Color color, Color color2, boolean bl, boolean bl2) {
        int n = color.getRGB();
        if (color instanceof MutableColor) {
            n = ((MutableColor)color).l();
        }
        if (!bl) {
            this.v(string, d + 0.5, d2 + 0.5, color2.getRGB());
            this.d(string, d, d2, color);
        } else {
            this.u(d, d2, string, n, true, 1.0f, bl2);
        }
    }

    @Override
    public void V(String string, double d, double d2, Color color, boolean bl) {
        this.W(string, d, d2, color, bl, false);
    }
}
