package workbook;

import java.util.Scanner;

public final class Exercise2SumApp {
    private Exercise2SumApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = WorkbookConsoleSupport.newScanner(System.in)) {
            Integer first = WorkbookConsoleSupport.readInt(scanner, "Введите первое целое число: ");
            if (first == null) {
                return;
            }

            Integer second = WorkbookConsoleSupport.readInt(scanner, "Введите второе целое число: ");
            if (second == null) {
                return;
            }

            System.out.println(ExerciseLogic.sumMessage(first, second));
        }
    }
}
