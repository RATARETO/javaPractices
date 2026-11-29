package javahomework4.task2;

public class Teacher extends Employer {
    private String subject;

    public Teacher(String name, double salary, int hireYear, String education, String subject) {
        super(name, salary, hireYear, education);
        this.subject = subject;
    }

    @Override
    public String getInfo() { return super.getInfo() + ", предмет: " + subject; }

    @Override
    public String toString() { return getInfo() + ", бонус: " + calculateBonus(); }

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && subject.equals(((Teacher) o).subject);
    }

    @Override
    public int hashCode() { return 31 * super.hashCode() + subject.hashCode(); }
}