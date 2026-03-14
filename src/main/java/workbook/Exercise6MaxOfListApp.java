package workbook;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class Exercise6MaxOfListApp {
    private Exercise6MaxOfListApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = WorkbookConsoleSupport.newScanner(System.in)) {
            Integer count = WorkbookConsoleSupport.readInt(scanner, "Введите количество чисел: ");
            if (count == null) {
                return;
            }

            if (count <= 0) {
                WorkbookConsoleSupport.printPositiveCountError();
                return;
            }

            List<Integer> values = new ArrayList<>();
            for (int index = 1; index <= count; index++) {
                Integer value = WorkbookConsoleSupport.readInt(scanner, "Введите число #" + index + ": ");
                if (value == null) {
                    return;
                }
                values.add(value);
            }

            System.out.println("Максимум: " + ExerciseLogic.maxValue(values));
        }
    }
}
