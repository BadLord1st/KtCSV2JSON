package workbook;

import java.util.Scanner;

public final class Exercise4MixedTypesApp {
    private Exercise4MixedTypesApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = WorkbookConsoleSupport.newScanner(System.in)) {
            System.out.print("Введите имя: ");
            String name = scanner.hasNextLine() ? scanner.nextLine() : "";

            Integer age = WorkbookConsoleSupport.readInt(scanner, "Введите возраст: ");
            if (age == null) {
                return;
            }

            Double height = WorkbookConsoleSupport.readDouble(scanner, "Введите рост в метрах: ");
            if (height == null) {
                return;
            }

            System.out.println("Сводка:");
            System.out.println(ExerciseLogic.mixedSummary(name, age, height));
        }
    }
}
