package javahomework6;

public class CosFunction extends SeriesFunction {
    private final boolean isEven;

    public CosFunction(double x, int accuracy, boolean isEven) {
        super(x, accuracy);
        this.isEven = isEven;
    }

    @Override public FunctionType getType() { return FunctionType.COS; }
    @Override public double calculate() { return maclaurinSum(); }

    @Override
    public String toString() {
        return super.toString() + " (Четная функция: " + isEven + ")";
    }
}
