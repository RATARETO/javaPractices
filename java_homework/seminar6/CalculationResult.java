package javahomework6;

/**
 * Неизменяемая запись — результат вычисления ряда.
 * <p>
 * Наследование классов в record невозможно (неявно наследует java.lang.Record),
 * но реализация интерфейсов разрешена. Реализуем Comparable, чтобы можно было
 * применять стандартную сортировку Collections.sort / Arrays.sort.
 */
public record CalculationResult(FunctionType type, double x, int accuracy,
                                double computed, double reference)
        implements Comparable<CalculationResult> {

    public CalculationResult {
        if (type == null) throw new IllegalArgumentException("type не может быть null");
        if (accuracy <= 0) throw new IllegalArgumentException("accuracy должна быть > 0");
        if (Double.isNaN(x) || Double.isInfinite(x))
            throw new IllegalArgumentException("x должно быть конечным");
        if (Double.isNaN(computed) || Double.isNaN(reference))
            throw new IllegalArgumentException("значения не могут быть NaN");
    }

    public double absoluteError() { return Math.abs(computed - reference); }

    public double relativeError() {
        return reference == 0.0 ? absoluteError() : absoluteError() / Math.abs(reference);
    }

    @Override
    public int compareTo(CalculationResult other) {
        int cmp = Double.compare(this.absoluteError(), other.absoluteError());
        if (cmp != 0) return cmp;
        cmp = Integer.compare(this.accuracy, other.accuracy);
        if (cmp != 0) return cmp;
        cmp = this.type.compareTo(other.type);
        if (cmp != 0) return cmp;
        return Double.compare(this.x, other.x);
    }

    @Override
    public String toString() {
        return String.format("[%s/%s] x=%.4f точность=%2d | выч=%.6f эталон=%.6f | Δ=%.3e",
                type.getShortName(), type.category(), x, accuracy, computed, reference, absoluteError());
    }
}
