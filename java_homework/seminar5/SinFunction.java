package javahomework5;

import javahomework5.SeriesFunction;

import java.util.Objects;

public class SinFunction extends SeriesFunction {
    // Собственный параметр наследника
    private String description;

    public SinFunction(double x, int accuracy, String description) {
        super(x, accuracy); // Вызов конструктора родителя
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание не может быть пустым");
        }
        this.description = description;
    }

    // Переопределение общего метода (специфичная логика для синуса)
    @Override
    public double calculate() {
        int[] derivatives = {0, 1, 0, -1}; // Производные синуса в 0
        double sum = 0.0;
        double factorial = 1;
        for (int i = 0; i <= getAccuracy(); i++) {
            if (i >= 1) factorial *= i;
            int derivative = derivatives[i % 4];
            sum += derivative / factorial * Math.pow(getX(), i);
        }
        return sum;
    }

    // Переопределение equals и hashCode с учетом нового поля
    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        javahomework5.SinFunction that = (javahomework5.SinFunction) o;
        return Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Objects.hashCode(description);
    }

    @Override
    public String toString() {
        return super.toString() + " [" + description + "]";
    }
}
