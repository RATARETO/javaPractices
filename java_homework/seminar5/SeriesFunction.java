package javahomework5;

import java.util.Objects;

import java.util.Objects;

public abstract class SeriesFunction implements Comparable<SeriesFunction> {
    private double x;
    private int accuracy;

    public SeriesFunction(double x, int accuracy) {
        if (accuracy <= 0) {
            throw new IllegalArgumentException("Точность (accuracy) должна быть больше нуля");
        }
        if (Double.isNaN(x) || Double.isInfinite(x)) {
            throw new IllegalArgumentException("x должно быть конечным числом");
        }
        this.x = x;
        this.accuracy = accuracy;
    }

    public double getX() { return x; }
    public int getAccuracy() { return accuracy; }

    public abstract double calculate();

    // Естественный порядок: по вычисленному значению,
    // при равенстве — по точности, затем по x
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
        return String.format("%s: x = %.4f, точность = %d, результат = %.6f",
                getClass().getSimpleName(), x, accuracy, calculate());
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