package javahomework4.task1;

public class Date {
    private int day, month, year;

    public Date(int day, int month, int year) {
        if (month < 1 || month > 12 || year < 1)
            throw new IllegalArgumentException("Некорректная дата");
        int[] days = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        int max = days[month - 1];
        if (month == 2 && isLeapYear(year)) max = 29;
        if (day < 1 || day > max)
            throw new IllegalArgumentException("Некорректная дата");
        this.day = day; this.month = month; this.year = year;
    }

    public boolean isLeapYear() {
        return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
    }

    private static boolean isLeapYear(int y) {
        return (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
    }

    @Override
    public String toString() {
        return String.format("%02d.%02d.%d", day, month, year);
    }

    public static void main(String[] args) {
        Date d1 = new Date(29, 2, 2024);
        Date d2 = new Date(31, 12, 2023);
        System.out.println(d1 + " leap=" + d1.isLeapYear());
        System.out.println(d2 + " leap=" + d2.isLeapYear());
        try {
            new Date(30, 2, 2023);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
