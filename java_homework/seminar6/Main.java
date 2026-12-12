package javahomework6;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SeriesFunction[] functions = new SeriesFunction[]{
                new SinFunction(Math.PI / 6, 15, "Вычисление синуса 30 градусов"),
                new CosFunction(Math.PI / 3, 15, true),
                new SinFunction(1.0, 10, "Вычисление синуса 1 радиана"),
                new CosFunction(0.0, 5, true),
                new ExpFunction(1.0, 12)
        };

        System.out.println("--- 8. Полиморфный обход (enum + switch в describe()/category()) ---");
        for (SeriesFunction func : functions) {
            System.out.println(func);
            CalculationResult r = func.evaluate();               // record
            System.out.printf("   Категория: %s | Чётность: %s%n",
                    r.type().category(), r.type().getParity());  // switch
            System.out.println("   " + r);
            System.out.println();
        }

        System.out.println("--- Демонстрация equals() и hashCode() ---");
        SinFunction s1 = new SinFunction(1.0, 15, "Тест");
        SinFunction s2 = new SinFunction(1.0, 15, "Тест");
        SinFunction s3 = new SinFunction(1.0, 15, "Другое описание");
        System.out.println("s1.equals(s2): " + s1.equals(s2));
        System.out.println("s1.equals(s3): " + s1.equals(s3));
        System.out.println();

        System.out.println("--- 9. Сортировка массива: Arrays.sort (Comparable) ---");
        System.out.println("До: ");
        for (SeriesFunction f : functions) System.out.printf("   %.6f | %s%n", f.calculate(), f);
        Arrays.sort(functions);
        System.out.println("После:");
        for (SeriesFunction f : functions) System.out.printf("   %.6f | %s%n", f.calculate(), f);
        System.out.println();

        System.out.println("--- 10. Сортировка List<SeriesFunction> ---");
        List<SeriesFunction> list = new ArrayList<>(List.of(
                new CosFunction(0.0, 5, true),
                new SinFunction(1.0, 10, "sin 1"),
                new SinFunction(Math.PI / 6, 15, "sin 30°")
        ));
        Collections.sort(list);
        for (SeriesFunction f : list) System.out.printf("   %.6f | %s%n", f.calculate(), f);
        System.out.println();

        System.out.println("--- 11. Сортировка записей CalculationResult (Comparable) ---");
        List<CalculationResult> results = new ArrayList<>();
        for (SeriesFunction f : functions) results.add(f.evaluate());
        results.add(new SinFunction(2.0, 3, "низкая точность").evaluate());
        results.add(new ExpFunction(0.5, 4).evaluate());
        Collections.sort(results);
        for (CalculationResult r : results) System.out.println("   " + r);
        System.out.println();

        System.out.println("--- 12. Неизменяемость записи: 'изменение' → новая запись ---");
        CalculationResult low  = new SinFunction(1.0, 5,  "sin(1)").evaluate();
        CalculationResult high = new SinFunction(1.0, 15, "sin(1)").evaluate();
        System.out.println("Точность 5:  " + low);
        System.out.println("Точность 15: " + high);
        System.out.println("Исходная запись low не изменилась: " + low);
    }
}
