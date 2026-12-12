package javahomework6;

import java.util.Objects;

public abstract class SeriesFunction implements Comparable<SeriesFunction> {
    private final double x;
    private final int accuracy;

    public SeriesFunction(double x, int accuracy) {
        if (accuracy <= 0)
            throw new IllegalArgumentException("Точность (accuracy) должна быть больше нуля");
        if (Double.isNaN(x) || Double.isInfinite(x))
            throw new IllegalArgumentException("x должно быть конечным числом");
        this.x = x;
        this.accuracy = accuracy;
    }

    public double getX() { return x; }
    public int getAccuracy() { return accuracy; }

    /** Тип функции — определяется наследником через enum. */
    public abstract FunctionType getType();

    public abstract double calculate();

    /**
     * Общий вычислитель ряда Маклорена. Использует массив производных,
     * который берётся из enum-константы getType().
     */
    protected double maclaurinSum() {
        int[] derivatives = getType().getDerivativePattern();
        double sum = 0.0;
        double factorial = 1;
        for (int i = 0; i <= accuracy; i++) {
            if (i >= 1) factorial *= i;
            int derivative = derivatives[i % derivatives.length];
            sum += derivative / factorial * Math.pow(x, i);
        }
        return sum;
    }

    /** Возвращает неизменяемую запись с результатом вычисления. */
    public CalculationResult evaluate() {
        return new CalculationResult(getType(), x, accuracy, calculate(),
                getType().referenceValue(x));
    }

    @Override
    public int compareTo(SeriesFunction other) {
        int cmp = Double.compare(this.calculate(), other.calculate());
        if (cmp != 0) return cmp;
        cmp = Integer.compare(this.accuracy, other.accuracy);
        if (cmp != 0) return cmp;
        return Double.compare(this.x, other.x);
    }

    @Override
    public String toString() {
        return String.format("%s: x = %.4f, точность = %d, результат = %.6f [%s]",
                getClass().getSimpleName(), x, accuracy, calculate(), getType().describe());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SeriesFunction that = (SeriesFunction) o;
        return accuracy == that.accuracy && Double.compare(that.x, x) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, accuracy);
    }
}