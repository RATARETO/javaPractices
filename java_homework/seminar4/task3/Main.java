package javahomework4.task3;

public class Main {
    public static void main(String[] args) {
        Shape[] shapes = {
                new Circle("Круг", 2),
                new Rectangle("Прямоугольник", 3, 4),
                new Circle("Круг", 2)
        };

        for (Shape s : shapes) System.out.println(s);

        System.out.println("equals(0,2): " + shapes[0].equals(shapes[2]));
        System.out.println("hashCode(0)=" + shapes[0].hashCode()
                + ", hashCode(2)=" + shapes[2].hashCode());
    }
}
