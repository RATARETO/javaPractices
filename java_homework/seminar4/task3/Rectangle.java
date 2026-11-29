package javahomework4.task3;

public class Rectangle extends Shape {
    private double width, height;

    public Rectangle(String name, double width, double height) {
        super(name);
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Стороны должны быть > 0");
        this.width = width; this.height = height;
    }

    @Override
    public double area() { return width * height; }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        Rectangle r = (Rectangle) o;
        return Double.compare(r.width, width) == 0 && Double.compare(r.height, height) == 0;
    }

    @Override
    public int hashCode() { return 31 * super.hashCode() + Double.hashCode(width + height); }
}