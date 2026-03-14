package workbook;

import java.util.List;

public final class ExerciseLogic {
    public static final String REFERENCE_PASSWORD = "Java123";

    private ExerciseLogic() {
    }

    public static String greetingFor(String name) {
        return "Привет, " + name + "!";
    }

    public static int characterCount(String text) {
        return text.length();
    }

    public static String sumMessage(int first, int second) {
        return "Сумма: " + (first + second);
    }

    public static String mixedSummary(String name, int age, double heightMeters) {
        return "Имя: " + name + ", возраст: " + age + ", рост: " + heightMeters + " м";
    }

    public static boolean isEven(int number) {
        return number % 2 == 0;
    }

    public static int maxValue(List<Integer> values) {
        int max = values.getFirst();
        for (int value : values) {
            if (value > max) {
                max = value;
            }
        }
        return max;
    }

    public static boolean isCorrectPassword(String candidate) {
        return REFERENCE_PASSWORD.equals(candidate);
    }
}
