package javahomework4.task3;

public class Circle extends Shape {
    private double radius;

    public Circle(String name, double radius) {
        super(name);
        if (radius <= 0) throw new IllegalArgumentException("Радиус должен быть > 0");
        this.radius = radius;
    }

    @Override
    public double area() { return Math.PI * radius * radius; }

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && Double.compare(((Circle) o).radius, radius) == 0;
    }

    @Override
    public int hashCode() { return 31 * super.hashCode() + Double.hashCode(radius); }
}