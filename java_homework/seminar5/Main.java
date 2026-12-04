package javahomework5;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 7. Массив родительского типа с наследниками
        SeriesFunction[] functions = new SeriesFunction[]{
                new SinFunction(Math.PI / 6, 15, "Вычисление синуса 30 градусов"),
                new CosFunction(Math.PI / 3, 15, true),
                new SinFunction(1.0, 10, "Вычисление синуса 1 радиана"),
                new CosFunction(0.0, 5, true)
        };

        System.out.println("--- 8. Полиморфный обход массива ---");
        for (SeriesFunction func : functions) {
            System.out.println(func);
            if (func instanceof SinFunction) {
                System.out.println("   Разница с Math.sin: " + Math.abs(Math.sin(func.getX()) - func.calculate()));
            } else if (func instanceof CosFunction) {
                System.out.println("   Разница с Math.cos: " + Math.abs(Math.cos(func.getX()) - func.calculate()));
            }
            System.out.println();
        }

        System.out.println("--- Демонстрация equals() и hashCode() ---");
        SinFunction s1 = new SinFunction(1.0, 15, "Тест");
        SinFunction s2 = new SinFunction(1.0, 15, "Тест");
        SinFunction s3 = new SinFunction(1.0, 15, "Другое описание");
        System.out.println("s1: " + s1.hashCode());
        System.out.println("s2: " + s2.hashCode());
        System.out.println("s1.equals(s2): " + s1.equals(s2)); // true
        System.out.println("s3: " + s3.hashCode());
        System.out.println("s1.equals(s3): " + s1.equals(s3)); // false
        System.out.println();

        // 9. Сортировка массива стандартным средством через Comparable
        System.out.println("--- 9. Сортировка массива: Arrays.sort (Comparable) ---");
        System.out.println("До сортировки:");
        for (SeriesFunction f : functions) System.out.printf("   %.6f | %s%n", f.calculate(), f);

        Arrays.sort(functions); // использует SeriesFunction.compareTo

        System.out.println("После сортировки (по вычисленному значению):");
        for (SeriesFunction f : functions) System.out.printf("   %.6f | %s%n", f.calculate(), f);
        System.out.println();

        // 10. То же самое для списка общего типа — Collections.sort
        System.out.println("--- 10. Сортировка List<SeriesFunction>: Collections.sort ---");
        List<SeriesFunction> list = new ArrayList<>(List.of(
                new CosFunction(0.0, 5, true),
                new SinFunction(1.0, 10, "sin 1"),
                new SinFunction(Math.PI / 6, 15, "sin 30°")
        ));
        Collections.sort(list);
        for (SeriesFunction f : list) System.out.printf("   %.6f | %s%n", f.calculate(), f);
    }
}
