package javahomework4.task3;

import java.util.Objects;

public class Shape {
    private String name;

    public Shape(String name) {
        if (name == null || name.isEmpty())
            throw new IllegalArgumentException("Пустое имя фигуры");
        this.name = name;
    }

    public double area() { return 0; }

    @Override
    public String toString() { return name + ", площадь=" + area(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return name.equals(((Shape) o).name);
    }

    @Override
    public int hashCode() { return Objects.hash(name); }
}