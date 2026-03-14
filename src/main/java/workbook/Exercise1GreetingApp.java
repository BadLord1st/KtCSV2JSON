package workbook;

import java.util.Scanner;

public final class Exercise1GreetingApp {
    private Exercise1GreetingApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = WorkbookConsoleSupport.newScanner(System.in)) {
            System.out.print("Введите ваше имя: ");
            String name = scanner.hasNextLine() ? scanner.nextLine() : "";
            System.out.println(ExerciseLogic.greetingFor(name));
        }
    }
}
