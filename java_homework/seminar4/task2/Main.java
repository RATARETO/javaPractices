package javahomework4.task2;

public class Main {
    public static void main(String[] args) {
        Employer[] arr = {
                new Developer("Иван", 80000, 2020, "высшее", "Java"),
                new Teacher("Мария", 60000, 2015, "высшее", "Математика"),
                new Manager("Пётр", 90000, 2018, "высшее", "IT-отдел")
        };
        for (Employer e : arr) System.out.println(e.getInfo());
    }
}
