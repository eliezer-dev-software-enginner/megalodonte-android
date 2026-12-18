package megalodonte.props;

import java.util.Objects;
import megalodonte.common_platform.LinearGradient;

/** Fill and border of a {@link megalodonte.components.Square} or {@link megalodonte.components.Circle}. */
public final class ShapeProps implements megalodonte.contracts.ShapePropsContract<ShapeProps>, DashedBorder<ShapeProps> {
    private int borderDash, borderGap;
    @Override public ShapeProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    @Override public int getBorderDash() { return borderDash; }
    @Override public int getBorderGap() { return borderGap; }
    private String bgColor, borderColor;
    private int borderWidth, borderRadius;
    private LinearGradient bgGradient;

    @Override public ShapeProps bgColor(String value) { bgColor = Objects.requireNonNull(value); return this; }
    @Override public ShapeProps borderColor(String value) { borderColor = Objects.requireNonNull(value); return this; }
    @Override public ShapeProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /** Corner radius in dp; only squares use it. */
    @Override public ShapeProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    @Override public ShapeProps bgGradient(LinearGradient gradient) { bgGradient = Objects.requireNonNull(gradient); return this; }

    @Override public String getBgColor() { return bgColor; }
    @Override public String getBorderColor() { return borderColor; }
    @Override public int getBorderWidth() { return borderWidth; }
    @Override public int getBorderRadius() { return borderRadius; }
    @Override public LinearGradient getBgGradient() { return bgGradient; }

    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative shape dimension");
        return value;
    }
}
