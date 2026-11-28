package com.cloudtune.player;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/**
 * Three-theme Apple Glass design system:
 * 0 ("emerald"):      翡翠薄荷 (Emerald Mint Frost)
 * 1 ("liquid_green"): 苹果液态绿 (Apple Liquid Glass Emerald)
 * 2 ("apple"):        苹果珠光红 (Apple Pearl Frost & Coral-Crimson)
 */
final class GlassStyle {
    private static final String PREF_KEY = "ui_theme";

    static String themeKey(Context c) {
        return c.getSharedPreferences("settings", 0).getString(PREF_KEY, "emerald");
    }

    static boolean isApple(Context c) {
        return "apple".equals(themeKey(c));
    }

    static boolean isLiquidGreen(Context c) {
        return "liquid_green".equals(themeKey(c));
    }

    static int themeMode(Context c) {
        String k = themeKey(c);
        if ("apple".equals(k)) return 2;
        if ("liquid_green".equals(k)) return 1;
        return 0;
    }

    static String themeLabel(Context c) {
        int m = themeMode(c);
        if (m == 1) return "苹果液态绿";
        if (m == 2) return "苹果珠光红";
        return "翡翠薄荷";
    }

    static void toggleTheme(Context c) {
        int m = themeMode(c);
        String next = (m == 0) ? "liquid_green" : (m == 1) ? "apple" : "emerald";
        c.getSharedPreferences("settings", 0).edit().putString(PREF_KEY, next).apply();
    }

    static int statusColor(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xffeff3fa : m == 1 ? 0xffe6f5ef : 0xffe4f0ef;
    }
    static int navColor(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xfff5f5fa : m == 1 ? 0xffebf6f3 : 0xffe8f0f4;
    }
    static int ink(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xff14161f : m == 1 ? 0xff0c2922 : 0xff15342c;
    }
    static int muted(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xff6b7285 : m == 1 ? 0xff4e756a : 0xff657b74;
    }
    static int accent(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xfffa243c : m == 1 ? 0xff059669 : 0xff1f6f5b;
    }
    static int subText(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xff4b5163 : m == 1 ? 0xff355e53 : 0xff47645b;
    }
    static int dialogBody(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xff2c3040 : m == 1 ? 0xff193c33 : 0xff28463e;
    }
    static int arrowMuted(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xffa0a6b8 : m == 1 ? 0xff72a696 : 0xff8fa89e;
    }
    static int switchTrack(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0xfff9cdd6 : m == 1 ? 0xffa7f3d0 : 0xffb4dbd0;
    }
    static int progressTrack(Context c) {
        int m = themeMode(c);
        return m == 2 ? 0x33fa243c : m == 1 ? 0x33059669 : 0x331f6f5b;
    }

    private static float dp(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().density;
    }

    static Drawable meshBackground(Context c) {
        return new MeshBackgroundDrawable(themeMode(c));
    }

    static Drawable card(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0x9effffff, 0x5ce2f8ef, 0xfcffffff, 0x70ffffff, dp(c, 1.3f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xc4ffffff, 0x8cf4f6fb, 0xf2ffffff, 0x5cffffff, dp(c, 1.1f), true, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0xb8ffffff, 0x82f1f7f7, 0xe8ffffff, 0x52ffffff, dp(c, 1.1f), true, false);
    }

    static Drawable cardActive(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xcce3fbf2, 0x8cbdf2df, 0xfcffffff, 0x9910b981, dp(c, 1.45f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xe6fff2f4, 0xc4ffe4ea, 0xf5ffffff, 0x88fa243c, dp(c, 1.3f), true, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0xd4e8f7f1, 0xa8d4eee4, 0xd8ffffff, 0x70236d59, dp(c, 1.25f), true, false);
    }

    static Drawable hero(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xb0ffffff, 0x6ad7f5ea, 0xfcffffff, 0x80ffffff, dp(c, 1.5f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xd4ffffff, 0x99f3f4fa, 0xf8ffffff, 0x6effffff, dp(c, 1.35f), true, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0xc6ffffff, 0x8adcf0e8, 0xf2ffffff, 0x62ffffff, dp(c, 1.35f), true, false);
    }

    static Drawable search(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0x96ffffff, 0x5ae2f6ee, 0xf6ffffff, 0x70ffffff, dp(c, 1.25f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xbcffffff, 0x8cf3f5fa, 0xecffffff, 0x5cffffff, dp(c, 1.1f), false, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0xb0ffffff, 0x7ef2f7f8, 0xe6ffffff, 0x55ffffff, dp(c, 1.1f), false, false);
    }

    static Drawable pillTrack(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0x7effffff, 0x48d2f2e6, 0xf2ffffff, 0x68ffffff, dp(c, 1.25f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0x96ffffff, 0x6ceceff7, 0xe0ffffff, 0x52ffffff, dp(c, 1.1f), false, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0x88ffffff, 0x5ce3eff0, 0xd8ffffff, 0x48ffffff, dp(c, 1.1f), false, false);
    }

    static Drawable pillSelected(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xf010b981, 0xe6047857, 0xb0ffffff, 0x38ffffff, dp(c, 1.2f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xf5ff375f, 0xe8e01635, 0x88ffffff, 0x26ffffff, dp(c, 1.1f), true, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0xe624735e, 0xd8185444, 0x88ffffff, 0x26ffffff, dp(c, 1.1f), true, false);
    }

    static Drawable pillSecondary(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xa8ffffff, 0x68d4f4e8, 0xfaffffff, 0x76ffffff, dp(c, 1.25f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xd0ffffff, 0x94eef2f9, 0xf4ffffff, 0x60ffffff, dp(c, 1.1f), true, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0xc2ffffff, 0x88e4f2ee, 0xeeffffff, 0x58ffffff, dp(c, 1.1f), true, false);
    }

    static Drawable miniDock(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xc8ffffff, 0x8cd9f6eb, 0xfcffffff, 0x8ea7e6ce, dp(c, 1.5f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xecffffff, 0xd0f2f4fa, 0xfcffffff, 0x85d4d9e8, dp(c, 1.35f), true, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0xe6ffffff, 0xc8e8f5f2, 0xfaffffff, 0x80a8cec3, dp(c, 1.35f), true, false);
    }

    static Drawable transportDeck(Context c, float radiusDp) {
        int m = themeMode(c);
        if (m == 1) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xb8ffffff, 0x7adcf5ec, 0xfcffffff, 0x7affffff, dp(c, 1.4f), true, true);
        }
        if (m == 2) {
            return new GlassSurfaceDrawable(dp(c, radiusDp), 0xd2ffffff, 0x9ef4f5fa, 0xf4ffffff, 0x62ffffff, dp(c, 1.2f), true, false);
        }
        return new GlassSurfaceDrawable(dp(c, radiusDp), 0xc4ffffff, 0x8cecf4f5, 0xf0ffffff, 0x58ffffff, dp(c, 1.2f), true, false);
    }

    static Drawable deleteGlass(Context c, float radiusPx) {
        return new GlassSurfaceDrawable(radiusPx, 0xf2ff3b30, 0xe2d61f18, 0x99ffffff, 0x28ffffff, dp(c, 1.1f), true, false);
    }

    /** Multi-layer translucent glass panel with optional Apple Liquid Glass specular refraction & caustic glow. */
    private static final class GlassSurfaceDrawable extends Drawable {
        private final float radius;
        private final int topColor;
        private final int bottomColor;
        private final int strokeTop;
        private final int strokeBottom;
        private final float strokeWidth;
        private final boolean sheen;
        private final boolean liquid;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint causticPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF sheenRect = new RectF();
        private int lastW = -1;
        private int lastH = -1;

        GlassSurfaceDrawable(float radius, int topColor, int bottomColor, int strokeTop, int strokeBottom, float strokeWidth, boolean sheen, boolean liquid) {
            this.radius = radius;
            this.topColor = topColor;
            this.bottomColor = bottomColor;
            this.strokeTop = strokeTop;
            this.strokeBottom = strokeBottom;
            this.strokeWidth = strokeWidth;
            this.sheen = sheen;
            this.liquid = liquid;
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(strokeWidth);
        }

        private void ensureShaders(Rect b) {
            int w = b.width();
            int h = b.height();
            if (w <= 0 || h <= 0) return;
            if (w == lastW && h == lastH) return;
            lastW = w;
            lastH = h;
            fillPaint.setShader(new LinearGradient(b.left, b.top, b.left + w * 0.25f, b.bottom,
                    topColor, bottomColor, Shader.TileMode.CLAMP));
            strokePaint.setShader(new LinearGradient(b.left, b.top, b.left + w * 0.18f, b.bottom,
                    strokeTop, strokeBottom, Shader.TileMode.CLAMP));
            if (sheen) {
                sheenPaint.setShader(new LinearGradient(b.left, b.top, b.left, b.top + h * 0.48f,
                        liquid ? 0x5cffffff : 0x40ffffff, 0x00ffffff, Shader.TileMode.CLAMP));
            }
            if (liquid) {
                causticPaint.setShader(new LinearGradient(b.left, b.bottom - h * 0.35f, b.right, b.bottom,
                        0x0010b981, 0x2210b981, Shader.TileMode.CLAMP));
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            ensureShaders(b);
            float inset = strokeWidth * 0.5f;
            rect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
            float r = Math.min(radius, Math.min(rect.width(), rect.height()) * 0.5f);
            canvas.drawRoundRect(rect, r, r, fillPaint);
            if (liquid) {
                canvas.drawRoundRect(rect, r, r, causticPaint);
            }
            if (sheen) {
                sheenRect.set(rect.left + inset, rect.top + inset, rect.right - inset, rect.top + rect.height() * 0.52f);
                canvas.drawRoundRect(sheenRect, r, r, sheenPaint);
            }
            canvas.drawRoundRect(rect, r, r, strokePaint);
        }

        @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) { fillPaint.setColorFilter(colorFilter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class MeshBackgroundDrawable extends Drawable {
        private final int mode;
        private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private Bitmap cache;
        private int cacheW;
        private int cacheH;

        MeshBackgroundDrawable(int mode) {
            this.mode = mode;
        }

        private void rebuild(int w, int h) {
            int maxDim = 320;
            float scale = Math.min(1f, maxDim / (float) Math.max(w, h));
            int bw = Math.max(2, (int) (w * scale));
            int bh = Math.max(2, (int) (h * scale));
            if (cache != null && !cache.isRecycled() && cacheW == bw && cacheH == bh) return;
            if (cache != null && !cache.isRecycled()) cache.recycle();
            cache = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            cacheW = bw;
            cacheH = bh;
            Canvas c = new Canvas(cache);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            if (mode == 1) {
                // Apple Liquid Glass Green: vivid jade, spring emerald, and glacier cyan orbs
                p.setShader(new LinearGradient(0, 0, bw, bh,
                        new int[]{0xffe3f5ee, 0xffe8f6f7, 0xfff0faf5},
                        new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, bw, bh, p);
                drawOrb(c, p, bw * 0.14f, bh * 0.11f, Math.max(bw, bh) * 0.65f, 0x7a48dfb4, 0x0048dfb4);
                drawOrb(c, p, bw * 0.90f, bh * 0.16f, Math.max(bw, bh) * 0.62f, 0x6c6fd0f8, 0x006fd0f8);
                drawOrb(c, p, bw * 0.16f, bh * 0.64f, Math.max(bw, bh) * 0.60f, 0x645ce3a8, 0x005ce3a8);
                drawOrb(c, p, bw * 0.85f, bh * 0.80f, Math.max(bw, bh) * 0.64f, 0x529be68e, 0x009be68e);
                drawOrb(c, p, bw * 0.50f, bh * 0.42f, Math.max(bw, bh) * 0.52f, 0x60ffffff, 0x00ffffff);
            } else if (mode == 2) {
                // Apple Pearl Frost & Coral-Crimson
                p.setShader(new LinearGradient(0, 0, bw, bh,
                        new int[]{0xffeff3fa, 0xfff4f4fb, 0xfffaf6f8},
                        new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, bw, bh, p);
                drawOrb(c, p, bw * 0.14f, bh * 0.11f, Math.max(bw, bh) * 0.65f, 0x62a8d4ff, 0x00a8d4ff);
                drawOrb(c, p, bw * 0.88f, bh * 0.15f, Math.max(bw, bh) * 0.62f, 0x5cffb6c6, 0x00ffb6c6);
                drawOrb(c, p, bw * 0.15f, bh * 0.64f, Math.max(bw, bh) * 0.58f, 0x4ec8c4ff, 0x00c8c4ff);
                drawOrb(c, p, bw * 0.86f, bh * 0.80f, Math.max(bw, bh) * 0.64f, 0x54ffd4c2, 0x00ffd4c2);
                drawOrb(c, p, bw * 0.50f, bh * 0.44f, Math.max(bw, bh) * 0.55f, 0x66ffffff, 0x00ffffff);
            } else {
                // Classic Emerald Mint Frost
                p.setShader(new LinearGradient(0, 0, bw, bh,
                        new int[]{0xffe4f0ee, 0xffeaf2f7, 0xffeff4f2},
                        new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, bw, bh, p);
                drawOrb(c, p, bw * 0.14f, bh * 0.12f, Math.max(bw, bh) * 0.65f, 0x7084d4b9, 0x0084d4b9);
                drawOrb(c, p, bw * 0.90f, bh * 0.16f, Math.max(bw, bh) * 0.62f, 0x6296c8f5, 0x0096c8f5);
                drawOrb(c, p, bw * 0.16f, bh * 0.62f, Math.max(bw, bh) * 0.58f, 0x5288d8c6, 0x0088d8c6);
                drawOrb(c, p, bw * 0.85f, bh * 0.78f, Math.max(bw, bh) * 0.64f, 0x58a7bef2, 0x00a7bef2);
                drawOrb(c, p, bw * 0.50f, bh * 0.42f, Math.max(bw, bh) * 0.55f, 0x5cffffff, 0x00ffffff);
            }
            p.setShader(null);
            p.setColor(0x28ffffff);
            c.drawRect(0, 0, bw, bh, p);
        }

        private void drawOrb(Canvas c, Paint p, float cx, float cy, float radius, int centerColor, int edgeColor) {
            p.setShader(new RadialGradient(cx, cy, Math.max(1f, radius), centerColor, edgeColor, Shader.TileMode.CLAMP));
            c.drawCircle(cx, cy, radius, p);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            rebuild(b.width(), b.height());
            if (cache != null && !cache.isRecycled()) {
                canvas.drawBitmap(cache, null, b, bitmapPaint);
            }
        }

        @Override public void setAlpha(int alpha) { bitmapPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) { bitmapPaint.setColorFilter(colorFilter); }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }
}
