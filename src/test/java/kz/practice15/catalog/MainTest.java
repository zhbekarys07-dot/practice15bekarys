package kz.practice15.catalog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    @TempDir
    Path directory;

    @Test
    void handlesBadInputDuplicateAndReloadsSavedProduct() throws IOException {
        Path csv = directory.resolve("products.csv");
        String commands = "99\n2\nP1\nШай\nАзық-түлік\n150,5\n10\n"
                + "2\nP1\nСүт\nАзық-түлік\n450\n5\n"
                + "2\nBAD\nҚате\nFood\n-1\n2\n"
                + "2\nBAD2\nҚате сан\nFood\nabc\n"
                + "1\n3\nP1\n4\n5\n6\n7\n8\n9\n0\n";
        Run first = run(csv, commands);
        assertEquals(0, first.exitCode());
        assertTrue(first.output().contains("Қате таңдау"));
        assertTrue(first.output().contains("Код қайталанады: P1"));
        assertTrue(first.output().contains("Баға шекті сан"));
        assertTrue(first.output().contains("Бағаны санмен"));
        assertTrue(first.output().contains("1505.00 тг"));
        Run second = run(csv, "3\nP1\n0\n");
        assertEquals(0, second.exitCode());
        assertTrue(second.output().contains("Жүктелді: 1 тауар."));
        assertTrue(second.output().contains("Шай"));
        assertEquals(1, new CsvStorage().load(csv).products().size());
    }

    @Test
    void startupReadErrorDoesNotOverwriteExistingLocation() {
        Run result = run(directory, "0\n");
        assertEquals(1, result.exitCode());
        assertTrue(result.output().contains("Файлды оқу қатесі"));
        assertTrue(Files.isDirectory(directory));
    }

    @Test
    void reportsIoErrorForInvalidFileLocationWithoutSuccessMessage() throws IOException {
        // CSV файлының ата-анасы бума орнына кәдімгі файл болған жағдай.
        Path parentFile = directory.resolve("plain-file");
        Files.writeString(parentFile, "keep", StandardCharsets.UTF_8);
        Run result = run(parentFile.resolve("products.csv"), "9\n0\n");
        assertEquals(1, result.exitCode());
        assertTrue(result.output().contains("Файлды сақтау қатесі")
                || result.output().contains("Файлды оқу қатесі"));
        assertFalse(result.output().contains("Сақталды:"));
        assertEquals("keep", Files.readString(parentFile));
    }

    @Test
    void endOfInputSavesAndExits() throws IOException {
        Path csv = directory.resolve("products.csv");
        Run result = run(csv, "");
        assertEquals(0, result.exitCode());
        assertTrue(result.output().contains("Енгізу аяқталды"));
        assertTrue(Files.exists(csv));
    }

    private Run run(Path csv, String commands) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.run(new String[]{csv.toString()},
                new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        return new Run(code, bytes.toString(StandardCharsets.UTF_8));
    }

    private record Run(int exitCode, String output) { }
}
