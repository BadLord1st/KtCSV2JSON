package workbook;

import java.io.InputStream;
import java.util.Locale;
import java.util.Scanner;

public final class WorkbookConsoleSupport {
    private static final Locale NUMERIC_LOCALE = Locale.US;

    private WorkbookConsoleSupport() {
    }

    public static Scanner newScanner(InputStream inputStream) {
        return new Scanner(inputStream).useLocale(NUMERIC_LOCALE);
    }

    public static Integer readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextInt()) {
            System.out.println("Ошибка: введите целое число.");
            return null;
        }
        return scanner.nextInt();
    }

    public static Double readDouble(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextDouble()) {
            System.out.println("Ошибка: введите число с точкой, например 1.82.");
            return null;
        }
        return scanner.nextDouble();
    }

    public static void printPositiveCountError() {
        System.out.println("Ошибка: количество чисел должно быть больше нуля.");
    }
}
