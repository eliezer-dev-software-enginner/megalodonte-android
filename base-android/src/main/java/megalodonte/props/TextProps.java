package megalodonte.props;

import java.util.Objects;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;

public class TextProps implements megalodonte.contracts.TextPropsContract<TextProps> {
    private Integer fontSize;
    private ReadableState<Integer> fontSizeState;
    private String fontWeight;
    private ReadableState<String> fontWeightState;
    private String textColor;
    private ReadableState<String> textColorState;
    private String fontFamily;
    private TextTone tone = TextTone.PRIMARY;
    private boolean centered;
    public TextProps fontSize(int value) {
        if (value <= 0) throw new IllegalArgumentException("Font size must be positive");
        fontSize = value;
        fontSizeState = null;
        return this;
    }
    public Integer getFontSize() { return fontSize; }
    public TextProps fontSize(ReadableState<Integer> state) {
        fontSizeState = Objects.requireNonNull(state);
        fontSize = null;
        return this;
    }
    public TextProps fontSize(State<Integer> state) {
        return fontSize((ReadableState<Integer>) state);
    }
    public ReadableState<Integer> getFontSizeState() { return fontSizeState; }
    public TextProps fontWeight(String value) { fontWeight = value; fontWeightState = null; return this; }
    public TextProps fontWeight(ReadableState<String> state) {
        fontWeightState = Objects.requireNonNull(state); fontWeight = null; return this;
    }
    public TextProps fontWeight(State<String> state) { return fontWeight((ReadableState<String>) state); }
    public String getFontWeight() { return fontWeight; }
    public ReadableState<String> getFontWeightState() { return fontWeightState; }
    public TextProps textColor(String value) { textColor = value; textColorState = null; return this; }
    public TextProps textColor(ReadableState<String> state) {
        textColorState = Objects.requireNonNull(state); textColor = null; return this;
    }
    public TextProps textColor(State<String> state) { return textColor((ReadableState<String>) state); }
    public String getTextColor() { return textColor; }
    public ReadableState<String> getTextColorState() { return textColorState; }
    public TextProps fontFamily(String value) { fontFamily = value; return this; }
    public String getFontFamily() { return fontFamily; }
    public TextProps bold() { return fontWeight("bold"); }
    public TextProps tone(TextTone value) { tone = Objects.requireNonNull(value); return this; }
    public TextTone getTone() { return tone; }
    /** Centers every line of the text, including wrapped lines of a long paragraph. */
    public TextProps center() { centered = true; return this; }
    public boolean isCentered() { return centered; }
}
