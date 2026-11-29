package javahomework4.task2;

public class Developer extends Employer {
    private String language;

    public Developer(String name, double salary, int hireYear, String education, String language) {
        super(name, salary, hireYear, education);
        this.language = language;
    }

    @Override
    public String getInfo() { return super.getInfo() + ", язык: " + language; }

    @Override
    public String toString() { return getInfo() + ", бонус: " + calculateBonus(); }

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && language.equals(((Developer) o).language);
    }

    @Override
    public int hashCode() { return 31 * super.hashCode() + language.hashCode(); }
}