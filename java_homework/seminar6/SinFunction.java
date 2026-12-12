package javahomework6;

import java.util.Objects;

public class SinFunction extends SeriesFunction {
    private final String description;

    public SinFunction(double x, int accuracy, String description) {
        super(x, accuracy);
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("Описание не может быть пустым");
        this.description = description;
    }

    @Override public FunctionType getType() { return FunctionType.SIN; }
    @Override public double calculate() { return maclaurinSum(); }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        SinFunction that = (SinFunction) o;
        return Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() { return 31 * super.hashCode() + Objects.hashCode(description); }

    @Override
    public String toString() { return super.toString() + " [" + description + "]"; }
}
