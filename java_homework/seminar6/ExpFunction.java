package javahomework6;

public class ExpFunction extends SeriesFunction {
    public ExpFunction(double x, int accuracy) { super(x, accuracy); }

    @Override public FunctionType getType() { return FunctionType.EXP; }
    @Override public double calculate() { return maclaurinSum(); }
}
