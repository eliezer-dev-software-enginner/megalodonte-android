package megalodonte.props;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
public class CheckboxProps extends TextProps {
    @Override public CheckboxProps fontSize(int value) { super.fontSize(value); return this; }
    @Override public CheckboxProps fontSize(ReadableState<Integer> state) { super.fontSize(state); return this; }
    @Override public CheckboxProps fontSize(State<Integer> state) { super.fontSize(state); return this; }
    @Override public CheckboxProps fontWeight(String value) { super.fontWeight(value); return this; }
    @Override public CheckboxProps fontWeight(ReadableState<String> state) { super.fontWeight(state); return this; }
    @Override public CheckboxProps fontWeight(State<String> state) { super.fontWeight(state); return this; }
    @Override public CheckboxProps textColor(String value) { super.textColor(value); return this; }
    @Override public CheckboxProps textColor(ReadableState<String> state) { super.textColor(state); return this; }
    @Override public CheckboxProps textColor(State<String> state) { super.textColor(state); return this; }
    @Override public CheckboxProps fontFamily(String value) { super.fontFamily(value); return this; }
    @Override public CheckboxProps bold() { super.bold(); return this; }
    @Override public CheckboxProps tone(TextTone value) { super.tone(value); return this; }
}
