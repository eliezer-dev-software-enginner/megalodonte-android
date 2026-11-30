package megalodonte.props;
public class RowProps extends LayoutProps<RowProps> implements megalodonte.contracts.RowPropsContract<RowProps> {
    public RowProps() { fillWidth(); }
    @Override public RowProps hugWidth() { return super.hugWidth(); }
    public RowProps leftHorizontally() { return horizontalAlignment(HorizontalAlignment.START); }
    public RowProps rightHorizontally() { return horizontalAlignment(HorizontalAlignment.END); }
    public RowProps bottomVertically() { return verticalAlignment(VerticalAlignment.BOTTOM); }
}
