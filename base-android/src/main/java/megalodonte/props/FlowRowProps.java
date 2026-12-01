package megalodonte.props;

/** Sizing, spacing and alignment for a wrapping horizontal layout. */
public final class FlowRowProps extends LayoutProps<FlowRowProps> implements megalodonte.contracts.FlowRowPropsContract<FlowRowProps> {
    private double verticalSpacing = -1;
    private boolean fillWidth;
    public FlowRowProps verticalSpacing(double value) {
        if (value < 0) throw new IllegalArgumentException("Negative vertical spacing");
        verticalSpacing = value; return this;
    }
    @Override public FlowRowProps fillWidth() { fillWidth = true; return super.fillWidth(); }
    public double getVerticalSpacing() { return verticalSpacing < 0 ? getSpacing() : verticalSpacing; }
    public boolean hasFillWidth() { return fillWidth; }
}
