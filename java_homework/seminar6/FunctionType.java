package javahomework6;

import java.util.function.DoubleUnaryOperator;

public enum FunctionType {
    SIN("sin", "нечётная", new int[]{0, 1, 0, -1}, Math::sin),
    COS("cos", "чётная", new int[]{1, 0, -1, 0}, Math::cos),
    EXP("exp", "ни чётная, ни нечётная", new int[]{1, 1, 1, 1}, Math::exp);

    private final String shortName;          // дополнительное поле 1
    private final String parity;             // дополнительное поле 2
    private final int[] derivativePattern;   // дополнительное поле 3
    private final DoubleUnaryOperator referenceFunction; // дополнительное поле 4

    FunctionType(String shortName, String parity,
                 int[] derivativePattern, DoubleUnaryOperator referenceFunction) {
        this.shortName = shortName;
        this.parity = parity;
        this.derivativePattern = derivativePattern.clone();
        this.referenceFunction = referenceFunction;
    }

    public String getShortName() { return shortName; }
    public String getParity() { return parity; }
    public int[] getDerivativePattern() { return derivativePattern.clone(); }
    public double referenceValue(double x) { return referenceFunction.applyAsDouble(x); }

    /** switch-выражение: категория функции для отчёта. */
    public String category() {
        return switch (this) {
            case SIN, COS -> "тригонометрическая";
            case EXP     -> "показательная";
        };
    }

    /** switch-выражение: развёрнутое описание для toString(). */
    public String describe() {
        return switch (this) {
            case SIN -> "sin(x), " + parity;
            case COS -> "cos(x), " + parity;
            case EXP -> "exp(x), " + parity;
        };
    }
}