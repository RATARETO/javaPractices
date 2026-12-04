package javahomework5;

import javahomework5.SeriesFunction;

public class CosFunction extends SeriesFunction {
    // Собственный параметр наследника
    private boolean isEven;

    public CosFunction(double x, int accuracy, boolean isEven) {
        super(x, accuracy);
        this.isEven = isEven;
    }

    @Override
    public double calculate() {
        int[] derivatives = {1, 0, -1, 0}; // Производные косинуса в 0
        double sum = 0.0;
        double factorial = 1;
        for (int i = 0; i <= getAccuracy(); i++) {
            if (i >= 1) factorial *= i;
            int derivative = derivatives[i % 4];
            sum += derivative / factorial * Math.pow(getX(), i);
        }
        return sum;
    }

    @Override
    public String toString() {
        return super.toString() + " (Четная функция: " + isEven + ")";
    }
}
