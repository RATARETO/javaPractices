package javahomework4.task4;

import javahomework4.task2.Developer;
import javahomework4.task2.Employer;
import javahomework4.task2.Manager;
import javahomework4.task2.Teacher;


public class Main {
    public static void main(String[] args) {
        Employer[] arr = {
                new Developer("Иван", 80000, 2020, "высшее", "Java"),
                new Developer("Анна", 75000, 2021, "высшее", "Python"),
                new Teacher("Мария", 60000, 2015, "высшее", "Математика"),
                new Teacher("Олег", 55000, 2019, "высшее", "Физика"),
                new Manager("Пётр", 90000, 2018, "высшее", "IT-отдел"),
                new Manager("Света", 85000, 2016, "высшее", "HR")
        };

        double total = 0;
        for (Employer e : arr) {
            System.out.println(e);            // toString() полиморфно
            total += e.calculateBonus();      // общий метод
        }
        System.out.println("Суммарный бонус всех сотрудников: " + total);
    }
}
