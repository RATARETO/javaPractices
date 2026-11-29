package javahomework4.task2;

import java.util.Objects;

public class Employer {
    private String name;
    private double salary;
    private int hireYear;
    private String education;

    public Employer(String name, double salary, int hireYear, String education) {
        this.name = name; this.salary = salary;
        this.hireYear = hireYear; this.education = education;
    }

    public String getInfo() {
        return "ФИО: " + name + ", зарплата: " + salary
                + ", год: " + hireYear + ", образование: " + education;
    }

    public int calculateExperience() { return 2024 - hireYear; }

    public double calculateBonus() { return salary * 0.1 * calculateExperience(); }

    @Override
    public String toString() { return getInfo() + ", бонус: " + calculateBonus(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employer e = (Employer) o;
        return Double.compare(e.salary, salary) == 0
                && hireYear == e.hireYear
                && name.equals(e.name)
                && education.equals(e.education);
    }

    @Override
    public int hashCode() { return Objects.hash(name, salary, hireYear, education); }
}