package workbook;

import java.util.Scanner;

public final class Exercise7PasswordCheckApp {
    private Exercise7PasswordCheckApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = WorkbookConsoleSupport.newScanner(System.in)) {
            System.out.print("Введите пароль: ");
            String password = scanner.hasNextLine() ? scanner.nextLine() : "";

            if (ExerciseLogic.isCorrectPassword(password)) {
                System.out.println("Доступ разрешён.");
            } else {
                System.out.println("Доступ запрещён.");
            }
        }
    }
}
