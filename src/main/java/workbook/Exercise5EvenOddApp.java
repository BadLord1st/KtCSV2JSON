package workbook;

import java.util.Scanner;

public final class Exercise5EvenOddApp {
    private Exercise5EvenOddApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = WorkbookConsoleSupport.newScanner(System.in)) {
            Integer number = WorkbookConsoleSupport.readInt(scanner, "Введите целое число: ");
            if (number == null) {
                return;
            }

            if (ExerciseLogic.isEven(number)) {
                System.out.println("Число " + number + " является чётным.");
            } else {
                System.out.println("Число " + number + " является нечётным.");
            }
        }
    }
}
