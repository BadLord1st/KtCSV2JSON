package workbook;

import java.util.Scanner;

public final class Exercise3CharacterCountApp {
    private Exercise3CharacterCountApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = WorkbookConsoleSupport.newScanner(System.in)) {
            System.out.print("Введите строку: ");
            String text = scanner.hasNextLine() ? scanner.nextLine() : "";
            System.out.println("Количество символов: " + ExerciseLogic.characterCount(text));
        }
    }
}
