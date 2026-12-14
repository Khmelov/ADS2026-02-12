package by.it.group510901.kostykovich.lesson15;

import by.it.HomeWork;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("NewClassNamingConvention")
public class Test_Part2_Lesson15Test extends HomeWork {

    private static List<String> samples;

    @Test(timeout = 5000) //можно изменить под свою производительность
    public void testSourceScannerA() {
        HomeWork run = run("");
        for (String sample : samples) {
            run.include(sample);
        }
    }

    @Test(timeout = 5000) //можно изменить под свою производительность
    public void testSourceScannerB() {
        HomeWork run = run("");
        for (String sample : samples) {
            run.include(sample);
        }
    }


    @Test(timeout = 5000) //можно изменить под свою производительность
    public void testSourceScannerC() {
        run("").include("FiboA.java");
    }

    @BeforeClass
    public static void collectSamples() throws IOException {
        samples = new ArrayList<>();
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        try (var walk = Files.walk(root)) {
            var files = walk.filter(path -> path.toString().endsWith(".java")).iterator();
            while (files.hasNext()) {
                Path path = files.next();
                try {
                    String text = Files.readString(path);
                    if (!text.contains("@Test") && !text.contains("org.junit.Test")) {
                        samples.add(root.relativize(path).toString());
                    }
                } catch (IOException ignored) {
                    // Нечитаемый файл не попадёт в список ожидаемых путей.
                }
            }
        }
    }

}
