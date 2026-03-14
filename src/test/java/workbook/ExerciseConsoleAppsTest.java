package workbook;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ExerciseConsoleAppsTest {
    @Test
    void exercise1GreetsFullNameAndClosesScanner() throws Exception {
        RunResult result = runMain(Exercise1GreetingApp.class, "Анна Мария\n");

        assertSuccessfulConsoleRun(result, "Анна Мария");
    }

    @Test
    void exercise2AddsTwoIntegers() throws Exception {
        RunResult result = runMain(Exercise2SumApp.class, "7\n5\n");

        assertSuccessfulConsoleRun(result, "Сумма: 12");
    }

    @Test
    void exercise2RejectsInvalidIntegerInputCleanly() throws Exception {
        RunResult result = runMain(Exercise2SumApp.class, "abc\n5\n");

        assertErrorConsoleRun(result, "Ошибка: введите целое число.");
    }

    @Test
    void exercise3CountsCharactersIncludingSpaces() throws Exception {
        RunResult result = runMain(Exercise3CharacterCountApp.class, "a b\n");

        assertSuccessfulConsoleRun(result, "Количество символов: 3");
    }

    @Test
    void exercise3AcceptsEmptyLine() throws Exception {
        RunResult result = runMain(Exercise3CharacterCountApp.class, "\n");

        assertSuccessfulConsoleRun(result, "Количество символов: 0");
    }

    @Test
    void exercise4PrintsSummaryForMixedTypes() throws Exception {
        RunResult result = runMain(Exercise4MixedTypesApp.class, "Иван\n20\n1.82\n");

        assertSuccessfulConsoleRun(result, "Имя: Иван, возраст: 20, рост: 1.82 м");
    }

    @Test
    void exercise4RejectsInvalidAgeCleanly() throws Exception {
        RunResult result = runMain(Exercise4MixedTypesApp.class, "Иван\nдвадцать\n1.82\n");

        assertErrorConsoleRun(result, "Ошибка: введите целое число.");
    }

    @Test
    void exercise4RejectsInvalidHeightCleanly() throws Exception {
        RunResult result = runMain(Exercise4MixedTypesApp.class, "Иван\n20\n1,82\n");

        assertErrorConsoleRun(result, "Ошибка: введите число с точкой, например 1.82.");
    }

    @Test
    void exercise5ReportsEvenNumber() throws Exception {
        RunResult result = runMain(Exercise5EvenOddApp.class, "4\n");

        assertSuccessfulConsoleRun(result, "Число 4 является чётным.");
    }

    @Test
    void exercise5ReportsOddNumber() throws Exception {
        RunResult result = runMain(Exercise5EvenOddApp.class, "5\n");

        assertSuccessfulConsoleRun(result, "Число 5 является нечётным.");
    }

    @Test
    void exercise5RejectsInvalidIntegerInputCleanly() throws Exception {
        RunResult result = runMain(Exercise5EvenOddApp.class, "пять\n");

        assertErrorConsoleRun(result, "Ошибка: введите целое число.");
    }

    @Test
    void exercise6FindsMaximumIncludingNegativeValues() throws Exception {
        RunResult result = runMain(Exercise6MaxOfListApp.class, "5\n-3\n9\n9\n1\n0\n");

        assertSuccessfulConsoleRun(result, "Максимум: 9");
    }

    @Test
    void exercise6RejectsNonPositiveListSizeCleanly() throws Exception {
        RunResult result = runMain(Exercise6MaxOfListApp.class, "0\n");

        assertErrorConsoleRun(result, "Ошибка: количество чисел должно быть больше нуля.");
    }

    @Test
    void exercise6RejectsInvalidListItemCleanly() throws Exception {
        RunResult result = runMain(Exercise6MaxOfListApp.class, "2\n1\nabc\n");

        assertErrorConsoleRun(result, "Ошибка: введите целое число.");
    }

    @Test
    void exercise7GrantsAccessForExactPassword() throws Exception {
        RunResult result = runMain(Exercise7PasswordCheckApp.class, "Java123\n");

        assertSuccessfulConsoleRun(result, "Доступ разрешён.");
    }

    @Test
    void exercise7DeniesAccessForWrongCasePassword() throws Exception {
        RunResult result = runMain(Exercise7PasswordCheckApp.class, "java123\n");

        assertSuccessfulConsoleRun(result, "Доступ запрещён.");
    }

    private void assertSuccessfulConsoleRun(RunResult result, String expectedSnippet) {
        assertAll(
            () -> assertTrue(result.output.contains(expectedSnippet), () -> "Expected output to contain: " + expectedSnippet + "\nActual: " + result.output),
            () -> assertTrue(result.inputClosed, "Scanner should close the input stream."),
            () -> assertFalse(hasRawStackTrace(result.output), () -> "Output should not contain a raw stack trace.\nActual: " + result.output)
        );
    }

    private void assertErrorConsoleRun(RunResult result, String expectedSnippet) {
        assertAll(
            () -> assertTrue(result.output.contains(expectedSnippet), () -> "Expected output to contain: " + expectedSnippet + "\nActual: " + result.output),
            () -> assertTrue(result.inputClosed, "Scanner should close the input stream on error."),
            () -> assertFalse(hasRawStackTrace(result.output), () -> "Output should not contain a raw stack trace.\nActual: " + result.output)
        );
    }

    private boolean hasRawStackTrace(String output) {
        return output.contains("Exception in thread") || output.contains("NumberFormatException") || output.contains("InputMismatchException");
    }

    private RunResult runMain(Class<?> mainClass, String input) throws Exception {
        TrackingInputStream testInput = new TrackingInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        InputStream originalIn = System.in;

        try {
            System.setIn(testInput);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            Method mainMethod = mainClass.getMethod("main", String[].class);
            mainMethod.invoke(null, (Object) new String[0]);
        } catch (InvocationTargetException exception) {
            throw new AssertionError("Main method threw unexpectedly", exception.getCause());
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return new RunResult(output.toString(StandardCharsets.UTF_8), testInput.closed);
    }

    private record RunResult(String output, boolean inputClosed) {
    }

    private static final class TrackingInputStream extends InputStream {
        private final byte[] data;
        private int index;
        private boolean closed;

        private TrackingInputStream(byte[] data) {
            this.data = data;
        }

        @Override
        public int read() {
            if (index >= data.length) {
                return -1;
            }
            return data[index++];
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }
    }
}
