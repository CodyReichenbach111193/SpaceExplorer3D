package com.spaceexplorer.util;

/**
 * Comprehensive Color class for RGB/HSV color representation and manipulation.
 * Provides efficient color operations for rendering, UI, and visual effects in the space game.
 * Supports both RGB and HSV color spaces, transparency, blending, and various color utilities.
 *
 * @author Space Explorer Development Team
 */
public class Color {

    // Color components
    public float r; // Red component (0.0f - 1.0f)
    public float g; // Green component (0.0f - 1.0f)
    public float b; // Blue component (0.0f - 1.0f)
    public float a; // Alpha component (0.0f - 1.0f)

    // Predefined colors for space game
    public static final Color WHITE = new Color(1.0f, 1.0f, 1.0f, 1.0f);
    public static final Color BLACK = new Color(0.0f, 0.0f, 0.0f, 1.0f);
    public static final Color RED = new Color(1.0f, 0.0f, 0.0f, 1.0f);
    public static final Color GREEN = new Color(0.0f, 1.0f, 0.0f, 1.0f);
    public static final Color BLUE = new Color(0.0f, 0.0f, 1.0f, 1.0f);
    public static final Color YELLOW = new Color(1.0f, 1.0f, 0.0f, 1.0f);
    public static final Color CYAN = new Color(0.0f, 1.0f, 1.0f, 1.0f);
    public static final Color MAGENTA = new Color(1.0f, 0.0f, 1.0f, 1.0f);
    public static final Color GRAY = new Color(0.5f, 0.5f, 0.5f, 1.0f);
    public static final Color DARK_GRAY = new Color(0.25f, 0.25f, 0.25f, 1.0f);
    public static final Color LIGHT_GRAY = new Color(0.75f, 0.75f, 0.75f, 1.0f);
    public static final Color ORANGE = new Color(1.0f, 0.5f, 0.0f, 1.0f);
    public static final Color PURPLE = new Color(0.5f, 0.0f, 0.5f, 1.0f);
    public static final Color PINK = new Color(1.0f, 0.5f, 0.5f, 1.0f);
    public static final Color BROWN = new Color(0.6f, 0.3f, 0.0f, 1.0f);

    // Space game specific colors
    public static final Color SPACE_BLACK = new Color(0.02f, 0.02f, 0.05f, 1.0f);
    public static final Color DEEP_SPACE = new Color(0.01f, 0.01f, 0.02f, 1.0f);
    public static final Color STAR_WHITE = new Color(1.0f, 0.98f, 0.95f, 1.0f);
    public static final Color HOT_STAR_BLUE = new Color(0.6f, 0.8f, 1.0f, 1.0f);
    public static final Color YOUNG_STAR_WHITE = new Color(0.95f, 0.95f, 1.0f, 1.0f);
    public static final Color SUN_YELLOW = new Color(1.0f, 0.9f, 0.7f, 1.0f);
    public static final Color ORANGE_STAR = new Color(1.0f, 0.7f, 0.4f, 1.0f);
    public static final Color RED_STAR = new Color(1.0f, 0.4f, 0.3f, 1.0f);
    public static final Color RED_GIANT = new Color(1.0f, 0.3f, 0.2f, 1.0f);
    public static final Color NEBULA_PURPLE = new Color(0.8f, 0.6f, 1.0f, 0.3f);
    public static final Color NEBULA_BLUE = new Color(0.6f, 0.8f, 1.0f, 0.3f);
    public static final Color NEBULA_RED = new Color(1.0f, 0.5f, 0.5f, 0.3f);
    public static final Color NEBULA_GREEN = new Color(0.7f, 1.0f, 0.7f, 0.3f);
    public static final Color PLANET_BLUE = new Color(0.2f, 0.4f, 0.8f, 1.0f);
    public static final Color PLANET_GREEN = new Color(0.2f, 0.8f, 0.2f, 1.0f);
    public static final Color PLANET_BROWN = new Color(0.6f, 0.4f, 0.2f, 1.0f);
    public static final Color PLANET_GRAY = new Color(0.5f, 0.5f, 0.5f, 1.0f);
    public static final Color ASTEROID_GRAY = new Color(0.4f, 0.4f, 0.4f, 1.0f);
    public static final Color ICE_PLANET = new Color(0.9f, 0.95f, 1.0f, 1.0f);
    public static final Color DESERT_PLANET = new Color(0.8f, 0.6f, 0.3f, 1.0f);
    public static final Color LAVA_PLANET = new Color(1.0f, 0.3f, 0.1f, 1.0f);
    public static final Color GAS_GIANT_YELLOW = new Color(1.0f, 0.9f, 0.5f, 1.0f);
    public static final Color GAS_GIANT_BLUE = new Color(0.5f, 0.7f, 1.0f, 1.0f);
    public static final Color GAS_GIANT_RED = new Color(1.0f, 0.6f, 0.4f, 1.0f);

    // UI colors
    public static final Color UI_BACKGROUND = new Color(0.1f, 0.1f, 0.15f, 0.9f);
    public static final Color UI_PANEL = new Color(0.15f, 0.15f, 0.2f, 0.95f);
    public static final Color UI_BORDER = new Color(0.3f, 0.3f, 0.4f, 1.0f);
    public static final Color UI_TEXT = new Color(0.9f, 0.9f, 0.95f, 1.0f);
    public static final Color UI_TEXT_DIM = new Color(0.6f, 0.6f, 0.7f, 1.0f);
    public static final Color UI_HIGHLIGHT = new Color(0.2f, 0.6f, 1.0f, 1.0f);
    public static final Color UI_WARNING = new Color(1.0f, 0.8f, 0.2f, 1.0f);
    public static final Color UI_ERROR = new Color(1.0f, 0.3f, 0.3f, 1.0f);
    public static final Color UI_SUCCESS = new Color(0.2f, 1.0f, 0.2f, 1.0f);

    // Effect colors
    public static final Color LASER_RED = new Color(1.0f, 0.1f, 0.1f, 1.0f);
    public static final Color LASER_BLUE = new Color(0.2f, 0.6f, 1.0f, 1.0f);
    public static final Color LASER_GREEN = new Color(0.1f, 1.0f, 0.1f, 1.0f);
    public static final Color LASER_YELLOW = new Color(1.0f, 1.0f, 0.2f, 1.0f);
    public static final Color PLASMA_PURPLE = new Color(0.8f, 0.2f, 1.0f, 1.0f);
    public static final Color EXPLOSION_ORANGE = new Color(1.0f, 0.5f, 0.0f, 1.0f);
    public static final Color EXPLOSION_WHITE = new Color(1.0f, 0.95f, 0.9f, 1.0f);
    public static final Color ENERGY_BLUE = new Color(0.3f, 0.7f, 1.0f, 0.8f);
    public static final Color ENERGY_GREEN = new Color(0.4f, 1.0f, 0.6f, 0.8f);

    // Constructors
    public Color() {
        this.r = 0.0f;
        this.g = 0.0f;
        this.b = 0.0f;
        this.a = 1.0f;
    }

    public Color(float r, float g, float b) {
        this.r = Math.max(0.0f, Math.min(1.0f, r));
        this.g = Math.max(0.0f, Math.min(1.0f, g));
        this.b = Math.max(0.0f, Math.min(1.0f, b));
        this.a = 1.0f;
    }

    public Color(float r, float g, float b, float a) {
        this.r = Math.max(0.0f, Math.min(1.0f, r));
        this.g = Math.max(0.0f, Math.min(1.0f, g));
        this.b = Math.max(0.0f, Math.min(1.0f, b));
        this.a = Math.max(0.0f, Math.min(1.0f, a));
    }

    public Color(Color color) {
        this.r = color.r;
        this.g = color.g;
        this.b = color.b;
        this.a = color.a;
    }

    // HSV constructor
    public Color(float h, float s, float v, boolean hsv) {
        if (hsv) {
            setHSV(h, s, v);
        } else {
            this.r = Math.max(0.0f, Math.min(1.0f, h));
            this.g = Math.max(0.0f, Math.min(1.0f, s));
            this.b = Math.max(0.0f, Math.min(1.0f, v));
            this.a = 1.0f;
        }
    }

    // Integer color constructor (0-255 range)
    public Color(int r, int g, int b, int a) {
        this.r = Math.max(0, Math.min(255, r)) / 255.0f;
        this.g = Math.max(0, Math.min(255, g)) / 255.0f;
        this.b = Math.max(0, Math.min(255, b)) / 255.0f;
        this.a = Math.max(0, Math.min(255, a)) / 255.0f;
    }

    public Color(int r, int g, int b) {
        this(r, g, b, 255);
    }

    // Hex string constructor
    public Color(String hex) {
        this(hex, true);
    }

    public Color(String hex, boolean hasAlpha) {
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }

        int r, g, b, a = 255;

        if (hex.length() == 6) {
            // RGB
            r = Integer.parseInt(hex.substring(0, 2), 16);
            g = Integer.parseInt(hex.substring(2, 4), 16);
            b = Integer.parseInt(hex.substring(4, 6), 16);
        } else if (hex.length() == 8) {
            // RGBA
            r = Integer.parseInt(hex.substring(0, 2), 16);
            g = Integer.parseInt(hex.substring(2, 4), 16);
            b = Integer.parseInt(hex.substring(4, 6), 16);
            a = Integer.parseInt(hex.substring(6, 8), 16);
        } else {
            throw new IllegalArgumentException("Invalid hex color format. Use #RRGGBB or #RRGGBBAA");
        }

        this.r = r / 255.0f;
        this.g = g / 255.0f;
        this.b = b / 255.0f;
        this.a = a / 255.0f;
    }

    // Color space conversion methods
    public void setRGB(float r, float g, float b) {
        this.r = Math.max(0.0f, Math.min(1.0f, r));
        this.g = Math.max(0.0f, Math.min(1.0f, g));
        this.b = Math.max(0.0f, Math.min(1.0f, b));
    }

    public void setRGB(float r, float g, float b, float a) {
        setRGB(r, g, b);
        this.a = Math.max(0.0f, Math.min(1.0f, a));
    }

    public void setRGBA(int r, int g, int b, int a) {
        this.r = Math.max(0, Math.min(255, r)) / 255.0f;
        this.g = Math.max(0, Math.min(255, g)) / 255.0f;
        this.b = Math.max(0, Math.min(255, b)) / 255.0f;
        this.a = Math.max(0, Math.min(255, a)) / 255.0f;
    }

    public void setHSV(float h, float s, float v) {
        // Clamp hue to [0, 360)
        h = ((h % 360) + 360) % 360;
        s = Math.max(0.0f, Math.min(1.0f, s));
        v = Math.max(0.0f, Math.min(1.0f, v));

        if (s == 0.0f) {
            // Achromatic (gray)
            this.r = v;
            this.g = v;
            this.b = v;
            return;
        }

        float c = v * s;
        float x = c * (1.0f - Math.abs((h / 60.0f) % 2.0f - 1.0f));
        float m = v - c;

        float r1 = 0, g1 = 0, b1 = 0;

        if (h < 60.0f) {
            r1 = c; g1 = x; b1 = 0;
        } else if (h < 120.0f) {
            r1 = x; g1 = c; b1 = 0;
        } else if (h < 180.0f) {
            r1 = 0; g1 = c; b1 = x;
        } else if (h < 240.0f) {
            r1 = 0; g1 = x; b1 = c;
        } else if (h < 300.0f) {
            r1 = x; g1 = 0; b1 = c;
        } else {
            r1 = c; g1 = 0; b1 = x;
        }

        this.r = r1 + m;
        this.g = g1 + m;
        this.b = b1 + m;
    }

    public void setHSV(float h, float s, float v, float a) {
        setHSV(h, s, v);
        this.a = Math.max(0.0f, Math.min(1.0f, a));
    }

    // Get color components as RGB (0-255 range)
    public int getRed() {
        return Math.round(r * 255.0f);
    }

    public int getGreen() {
        return Math.round(g * 255.0f);
    }

    public int getBlue() {
        return Math.round(b * 255.0f);
    }

    public int getAlpha() {
        return Math.round(a * 255.0f);
    }

    // Get HSV components
    public float getHue() {
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;

        if (delta == 0.0f) {
            return 0.0f; // No hue (gray)
        }

        float hue = 0.0f;
        if (max == r) {
            hue = ((g - b) / delta) % 6.0f;
        } else if (max == g) {
            hue = (b - r) / delta + 2.0f;
        } else {
            hue = (r - g) / delta + 4.0f;
        }

        hue *= 60.0f;
        if (hue < 0) hue += 360.0f;

        return hue;
    }

    public float getSaturation() {
        float max = Math.max(r, Math.max(g, b));
        if (max == 0.0f) {
            return 0.0f; // No saturation (gray)
        }
        return (max - Math.min(r, Math.min(g, b))) / max;
    }

    public float getValue() {
        return Math.max(r, Math.max(g, b));
    }

    // Color manipulation methods
    public Color add(Color color) {
        return new Color(
            Math.min(1.0f, r + color.r),
            Math.min(1.0f, g + color.g),
            Math.min(1.0f, b + color.b),
            Math.min(1.0f, a + color.a)
        );
    }

    public Color addLocal(Color color) {
        this.r = Math.min(1.0f, r + color.r);
        this.g = Math.min(1.0f, g + color.g);
        this.b = Math.min(1.0f, b + color.b);
        this.a = Math.min(1.0f, a + color.a);
        return this;
    }

    public Color subtract(Color color) {
        return new Color(
            Math.max(0.0f, r - color.r),
            Math.max(0.0f, g - color.g),
            Math.max(0.0f, b - color.b),
            Math.max(0.0f, a - color.a)
        );
    }

    public Color subtractLocal(Color color) {
        this.r = Math.max(0.0f, r - color.r);
        this.g = Math.max(0.0f, g - color.g);
        this.b = Math.max(0.0f, b - color.b);
        this.a = Math.max(0.0f, a - color.a);
        return this;
    }

    public Color multiply(Color color) {
        return new Color(r * color.r, g * color.g, b * color.b, a * color.a);
    }

    public Color multiplyLocal(Color color) {
        this.r *= color.r;
        this.g *= color.g;
        this.b *= color.b;
        this.a *= color.a;
        return this;
    }

    public Color multiply(float scalar) {
        return new Color(
            Math.max(0.0f, r * scalar),
            Math.max(0.0f, g * scalar),
            Math.max(0.0f, b * scalar),
            Math.max(0.0f, a * scalar)
        );
    }

    public Color multiplyLocal(float scalar) {
        this.r *= scalar;
        this.g *= scalar;
        this.b *= scalar;
        this.a *= scalar;
        return this;
    }

    public Color divide(Color color) {
        return new Color(
            r / color.r,
            g / color.g,
            b / color.b,
            a / color.a
        );
    }

    public Color divideLocal(Color color) {
        this.r /= color.r;
        this.g /= color.g;
        this.b /= color.b;
        this.a /= color.a;
        return this;
    }

    public Color divide(float scalar) {
        if (scalar == 0.0f) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return multiply(1.0f / scalar);
    }

    public Color divideLocal(float scalar) {
        if (scalar == 0.0f) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return multiplyLocal(1.0f / scalar);
    }

    // Color blending modes
    public Color blendNormal(Color color) {
        float t = color.a;
        return new Color(
            color.r * t + r * (1.0f - t),
            color.g * t + g * (1.0f - t),
            color.b * t + b * (1.0f - t),
            Math.max(a, color.a)
        );
    }

    public Color blendMultiply(Color color) {
        return new Color(r * color.r, g * color.g, b * color.b, a * color.a);
    }

    public Color blendScreen(Color color) {
        return new Color(
            1.0f - (1.0f - r) * (1.0f - color.r),
            1.0f - (1.0f - g) * (1.0f - color.g),
            1.0f - (1.0f - b) * (1.0f - color.b),
            Math.max(a, color.a)
        );
    }

    public Color blendOverlay(Color color) {
        return new Color(
            r < 0.5f ? 2.0f * r * color.r : 1.0f - 2.0f * (1.0f - r) * (1.0f - color.r),
            g < 0.5f ? 2.0f * g * color.g : 1.0f - 2.0f * (1.0f - g) * (1.0f - color.g),
            b < 0.5f ? 2.0f * b * color.b : 1.0f - 2.0f * (1.0f - b) * (1.0f - color.b),
            Math.max(a, color.a)
        );
    }

    public Color blendAdd(Color color) {
        return new Color(
            Math.min(1.0f, r + color.r),
            Math.min(1.0f, g + color.g),
            Math.min(1.0f, b + color.b),
            Math.max(a, color.a)
        );
    }

    public Color blendSubtract(Color color) {
        return new Color(
            Math.max(0.0f, r - color.r),
            Math.max(0.0f, g - color.g),
            Math.max(0.0f, b - color.b),
            Math.max(a, color.a)
        );
    }

    public Color blendDifference(Color color) {
        return new Color(
            Math.abs(r - color.r),
            Math.abs(g - color.g),
            Math.abs(b - color.b),
            Math.max(a, color.a)
        );
    }

    // Alpha blending with other colors
    public Color alphaBlend(Color background) {
        float resultAlpha = a + background.a * (1.0f - a);
        if (resultAlpha == 0.0f) {
            return new Color(0, 0, 0, 0);
        }

        return new Color(
            (r * a + background.r * background.a * (1.0f - a)) / resultAlpha,
            (g * a + background.g * background.a * (1.0f - a)) / resultAlpha,
            (b * a + background.b * background.a * (1.0f - a)) / resultAlpha,
            resultAlpha
        );
    }

    // Interpolation
    public Color lerp(Color target, float factor) {
        if (factor <= 0.0f) return new Color(this);
        if (factor >= 1.0f) return new Color(target);

        return new Color(
            r + (target.r - r) * factor,
            g + (target.g - g) * factor,
            b + (target.b - b) * factor,
            a + (target.a - a) * factor
        );
    }

    public Color lerpLocal(Color target, float factor) {
        if (factor <= 0.0f) return this;
        if (factor >= 1.0f) {
            this.r = target.r;
            this.g = target.g;
            this.b = target.b;
            this.a = target.a;
            return this;
        }

        this.r += (target.r - this.r) * factor;
        this.g += (target.g - this.g) * factor;
        this.b += (target.b - this.b) * factor;
        this.a += (target.a - this.a) * factor;
        return this;
    }

    // Color utility methods
    public Color clamp() {
        this.r = Math.max(0.0f, Math.min(1.0f, r));
        this.g = Math.max(0.0f, Math.min(1.0f, g));
        this.b = Math.max(0.0f, Math.min(1.0f, b));
        this.a = Math.max(0.0f, Math.min(1.0f, a));
        return this;
    }

    public Color clamp(float min, float max) {
        this.r = Math.max(min, Math.min(max, r));
        this.g = Math.max(min, Math.min(max, g));
        this.b = Math.max(min, Math.min(max, b));
        this.a = Math.max(min, Math.min(max, a));
        return this;
    }

    public Color invert() {
        this.r = 1.0f - r;
        this.g = 1.0f - g;
        this.b = 1.0f - b;
        return this;
    }

    public Color invertLocal() {
        this.r = 1.0f - r;
        this.g = 1.0f - g;
        this.b = 1.0f - b;
        return this;
    }

    public Color grayscale() {
        float gray = (r + g + b) / 3.0f;
        this.r = gray;
        this.g = gray;
        this.b = gray;
        return this;
    }

    public Color grayscaleLocal() {
        float gray = (r + g + b) / 3.0f;
        this.r = gray;
        this.g = gray;
        this.b = gray;
        return this;
    }

    public Color sepia() {
        return new Color(
            Math.min(1.0f, r * 0.393f + g * 0.769f + b * 0.189f),
            Math.min(1.0f, r * 0.349f + g * 0.686f + b * 0.168f),
            Math.min(1.0f, r * 0.272f + g * 0.534f + b * 0.131f),
            a
        );
    }

    public Color sepiaLocal() {
        float nr = Math.min(1.0f, r * 0.393f + g * 0.769f + b * 0.189f);
        float ng = Math.min(1.0f, r * 0.349f + g * 0.686f + b * 0.168f);
        float nb = Math.min(1.0f, r * 0.272f + g * 0.534f + b * 0.131f);

        this.r = nr;
        this.g = ng;
        this.b = nb;
        return this;
    }

    public Color saturate(float factor) {
        float gray = (r + g + b) / 3.0f;
        return new Color(
            Math.max(0.0f, Math.min(1.0f, gray + (r - gray) * factor)),
            Math.max(0.0f, Math.min(1.0f, gray + (g - gray) * factor)),
            Math.max(0.0f, Math.min(1.0f, gray + (b - gray) * factor)),
            a
        );
    }

    public Color saturateLocal(float factor) {
        float gray = (r + g + b) / 3.0f;
        this.r = Math.max(0.0f, Math.min(1.0f, gray + (r - gray) * factor));
        this.g = Math.max(0.0f, Math.min(1.0f, gray + (g - gray) * factor));
        this.b = Math.max(0.0f, Math.min(1.0f, gray + (b - gray) * factor));
        return this;
    }

    public Color brightness(float factor) {
        return new Color(
            Math.max(0.0f, Math.min(1.0f, r * factor)),
            Math.max(0.0f, Math.min(1.0f, g * factor)),
            Math.max(0.0f, Math.min(1.0f, b * factor)),
            a
        );
    }

    public Color brightnessLocal(float factor) {
        this.r = Math.max(0.0f, Math.min(1.0f, r * factor));
        this.g = Math.max(0.0f, Math.min(1.0f, g * factor));
        this.b = Math.max(0.0f, Math.min(1.0f, b * factor));
        return this;
    }

    public Color contrast(float factor) {
        float offset = 0.5f - factor * 0.5f;
        return new Color(
            Math.max(0.0f, Math.min(1.0f, r * factor + offset)),
            Math.max(0.0f, Math.min(1.0f, g * factor + offset)),
            Math.max(0.0f, Math.min(1.0f, b * factor + offset)),
            a
        );
    }

    public Color contrastLocal(float factor) {
        float offset = 0.5f - factor * 0.5f;
        this.r = Math.max(0.0f, Math.min(1.0f, r * factor + offset));
        this.g = Math.max(0.0f, Math.min(1.0f, g * factor + offset));
        this.b = Math.max(0.0f, Math.min(1.0f, b * factor + offset));
        return this;
    }

    // Hue shifting
    public Color shiftHue(float degrees) {
        float[] hsv = new float[3];
        rgbToHsv(r, g, b, hsv);
        hsv[0] = (hsv[0] + degrees) % 360.0f;
        if (hsv[0] < 0) hsv[0] += 360.0f;

        Color result = new Color();
        hsvToRgb(hsv[0], hsv[1], hsv[2], result);
        result.a = a;
        return result;
    }

    public Color shiftHueLocal(float degrees) {
        float[] hsv = new float[3];
        rgbToHsv(r, g, b, hsv);
        hsv[0] = (hsv[0] + degrees) % 360.0f;
        if (hsv[0] < 0) hsv[0] += 360.0f;

        float nr, ng, nb;
        hsvToRgb(hsv[0], hsv[1], hsv[2], new float[]{0, 0, 0}, new int[]{0, 0, 0});

        // Manual HSV to RGB conversion
        float c = hsv[1] * hsv[2];
        float x = c * (1.0f - Math.abs((hsv[0] / 60.0f) % 2.0f - 1.0f));
        float m = hsv[2] - c;

        if (hsv[0] < 60.0f) {
            nr = c; ng = x; nb = 0;
        } else if (hsv[0] < 120.0f) {
            nr = x; ng = c; nb = 0;
        } else if (hsv[0] < 180.0f) {
            nr = 0; ng = c; nb = x;
        } else if (hsv[0] < 240.0f) {
            nr = 0; ng = x; nb = c;
        } else if (hsv[0] < 300.0f) {
            nr = x; ng = 0; nb = c;
        } else {
            nr = c; ng = 0; nb = x;
        }

        this.r = nr + m;
        this.g = ng + m;
        this.b = nb + m;
        return this;
    }

    // Color distance and similarity
    public float distance(Color color) {
        float dr = r - color.r;
        float dg = g - color.g;
        float db = b - color.b;
        return (float) Math.sqrt(dr * dr + dg * dg + db * db);
    }

    public float distanceSquared(Color color) {
        float dr = r - color.r;
        float dg = g - color.g;
        float db = b - color.b;
        return dr * dr + dg * dg + db * db;
    }

    public float brightness() {
        return (r * 0.299f + g * 0.587f + b * 0.114f);
    }

    public boolean isBright() {
        return brightness() > 0.5f;
    }

    public boolean isDark() {
        return brightness() < 0.5f;
    }

    public float luminance() {
        return r * 0.2126f + g * 0.7152f + b * 0.0722f;
    }

    public Color getComplementary() {
        return new Color(1.0f - r, 1.0f - g, 1.0f - b, a);
    }

    public Color[] getAnalogous(int count) {
        Color[] colors = new Color[count];
        float hueStep = 360.0f / (count + 1);
        float currentHue = getHue();

        for (int i = 0; i < count; i++) {
            float newHue = (currentHue + (i + 1) * hueStep) % 360.0f;
            Color color = new Color();
            color.setHSV(newHue, getSaturation(), getValue(), a);
            colors[i] = color;
        }

        return colors;
    }

    public Color[] getTriadic() {
        float hue = getHue();
        return new Color[]{
            new Color(0, 0, 0, 0), // Will be set below
            new Color(0, 0, 0, 0),
            new Color(0, 0, 0, 0)
        };
    }

    public Color[] getTriadicColors() {
        float hue = getHue();
        Color[] colors = new Color[3];

        for (int i = 0; i < 3; i++) {
            float newHue = (hue + i * 120.0f) % 360.0f;
            Color color = new Color();
            color.setHSV(newHue, getSaturation(), getValue(), a);
            colors[i] = color;
        }

        return colors;
    }

    // String representation and conversion
    public String toHexString() {
        return toHexString(false);
    }

    public String toHexString(boolean includeAlpha) {
        StringBuilder sb = new StringBuilder("#");
        sb.append(String.format("%02X", getRed()));
        sb.append(String.format("%02X", getGreen()));
        sb.append(String.format("%02X", getBlue()));

        if (includeAlpha) {
            sb.append(String.format("%02X", getAlpha()));
        }

        return sb.toString();
    }

    public String toRGBString() {
        return String.format("rgb(%.0f, %.0f, %.0f)", r * 255, g * 255, b * 255);
    }

    public String toRGBAString() {
        return String.format("rgba(%.0f, %.0f, %.0f, %.3f)", r * 255, g * 255, b * 255, a);
    }

    public String toHSVString() {
        return String.format("hsv(%.1f, %.1f, %.1f)", getHue(), getSaturation() * 100, getValue() * 100);
    }

    @Override
    public String toString() {
        return String.format("Color(r=%.3f, g=%.3f, b=%.3f, a=%.3f)", r, g, b, a);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Color color = (Color) obj;

        return Math.abs(r - color.r) < 1e-6f &&
               Math.abs(g - color.g) < 1e-6f &&
               Math.abs(b - color.b) < 1e-6f &&
               Math.abs(a - color.a) < 1e-6f;
    }

    @Override
    public int hashCode() {
        int result = Float.floatToIntBits(r);
        result = 31 * result + Float.floatToIntBits(g);
        result = 31 * result + Float.floatToIntBits(b);
        result = 31 * result + Float.floatToIntBits(a);
        return result;
    }

    // Static utility methods
    public static Color fromHSV(float h, float s, float v) {
        Color color = new Color();
        color.setHSV(h, s, v);
        return color;
    }

    public static Color fromHSV(float h, float s, float v, float a) {
        Color color = new Color();
        color.setHSV(h, s, v, a);
        return color;
    }

    public static Color fromRGB(float r, float g, float b) {
        return new Color(r, g, b);
    }

    public static Color fromRGB(float r, float g, float b, float a) {
        return new Color(r, g, b, a);
    }

    public static Color fromHex(String hex) {
        return new Color(hex);
    }

    public static Color fromHex(String hex, boolean hasAlpha) {
        return new Color(hex, hasAlpha);
    }

    public static Color fromInt(int r, int g, int b) {
        return new Color(r, g, b);
    }

    public static Color fromInt(int r, int g, int b, int a) {
        return new Color(r, g, b, a);
    }

    public static Color random() {
        return new Color(
            RandomUtil.nextFloat(),
            RandomUtil.nextFloat(),
            RandomUtil.nextFloat(),
            1.0f
        );
    }

    public static Color random(float minAlpha, float maxAlpha) {
        return new Color(
            RandomUtil.nextFloat(),
            RandomUtil.nextFloat(),
            RandomUtil.nextFloat(),
            RandomUtil.nextUniformFloat(minAlpha, maxAlpha)
        );
    }

    public static Color randomBright() {
        float r = RandomUtil.nextUniformFloat(0.5f, 1.0f);
        float g = RandomUtil.nextUniformFloat(0.5f, 1.0f);
        float b = RandomUtil.nextUniformFloat(0.5f, 1.0f);
        return new Color(r, g, b);
    }

    public static Color randomDark() {
        float r = RandomUtil.nextUniformFloat(0.0f, 0.5f);
        float g = RandomUtil.nextUniformFloat(0.0f, 0.5f);
        float b = RandomUtil.nextUniformFloat(0.0f, 0.5f);
        return new Color(r, g, b);
    }

    public static Color mix(Color color1, Color color2, float ratio) {
        return color1.lerp(color2, ratio);
    }

    public static Color getGradientColor(Color[] gradient, float position) {
        if (gradient.length == 0) return BLACK;
        if (gradient.length == 1) return gradient[0];

        position = Math.max(0.0f, Math.min(1.0f, position));
        float scaled = position * (gradient.length - 1);
        int index = (int) Math.floor(scaled);
        float fraction = scaled - index;

        if (index >= gradient.length - 1) {
            return gradient[gradient.length - 1];
        }

        return gradient[index].lerp(gradient[index + 1], fraction);
    }

    // Utility methods for color space conversion
    private static void rgbToHsv(float r, float g, float b, float[] hsv) {
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;

        // Value
        hsv[2] = max;

        // Saturation
        if (max == 0) {
            hsv[1] = 0;
        } else {
            hsv[1] = delta / max;
        }

        // Hue
        if (delta == 0) {
            hsv[0] = 0; // No hue (gray)
        } else if (max == r) {
            hsv[0] = (g - b) / delta + (g < b ? 6 : 0);
        } else if (max == g) {
            hsv[0] = (b - r) / delta + 2;
        } else {
            hsv[0] = (r - g) / delta + 4;
        }
        hsv[0] *= 60.0f;
    }

    private static void hsvToRgb(float h, float s, float v, Color color) {
        float c = v * s;
        float x = c * (1.0f - Math.abs((h / 60.0f) % 2.0f - 1.0f));
        float m = v - c;

        float r1 = 0, g1 = 0, b1 = 0;

        if (h < 60.0f) {
            r1 = c; g1 = x; b1 = 0;
        } else if (h < 120.0f) {
            r1 = x; g1 = c; b1 = 0;
        } else if (h < 180.0f) {
            r1 = 0; g1 = c; b1 = x;
        } else if (h < 240.0f) {
            r1 = 0; g1 = x; b1 = c;
        } else if (h < 300.0f) {
            r1 = x; g1 = 0; b1 = c;
        } else {
            r1 = c; g1 = 0; b1 = x;
        }

        color.r = r1 + m;
        color.g = g1 + m;
        color.b = b1 + m;
    }

    private static void hsvToRgb(float h, float s, float v, float[] rgb, int[] offset) {
        float c = v * s;
        float x = c * (1.0f - Math.abs((h / 60.0f) % 2.0f - 1.0f));
        float m = v - c;

        if (h < 60.0f) {
            rgb[offset[0]] = c; rgb[offset[1]] = x; rgb[offset[2]] = 0;
        } else if (h < 120.0f) {
            rgb[offset[0]] = x; rgb[offset[1]] = c; rgb[offset[2]] = 0;
        } else if (h < 180.0f) {
            rgb[offset[0]] = 0; rgb[offset[1]] = c; rgb[offset[2]] = x;
        } else if (h < 240.0f) {
            rgb[offset[0]] = 0; rgb[offset[1]] = x; rgb[offset[2]] = c;
        } else if (h < 300.0f) {
            rgb[offset[0]] = x; rgb[offset[1]] = 0; rgb[offset[2]] = c;
        } else {
            rgb[offset[0]] = c; rgb[offset[1]] = 0; rgb[offset[2]] = x;
        }

        rgb[offset[0]] += m;
        rgb[offset[1]] += m;
        rgb[offset[2]] += m;
    }
}
