package javahomework4.task2;

public class Manager extends Employer {
    private String department;

    public Manager(String name, double salary, int hireYear, String education, String department) {
        super(name, salary, hireYear, education);
        this.department = department;
    }

    @Override
    public String getInfo() { return super.getInfo() + ", отдел: " + department; }

    @Override
    public String toString() { return getInfo() + ", бонус: " + calculateBonus(); }

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && department.equals(((Manager) o).department);
    }

    @Override
    public int hashCode() { return 31 * super.hashCode() + department.hashCode(); }
}