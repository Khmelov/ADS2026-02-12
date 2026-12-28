package by.bsuir.dsa.csv2026.gr551001.Романович;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;

public class Solution_gr551001_Романович_Test {
    private static final Path DIRECTORY = Path.of("src/by/bsuir/dsa/csv2026/gr551001/Романович");

    @Test(timeout = 5000)
    public void case0() throws Exception { check(0); }

    @Test(timeout = 5000)
    public void case1() throws Exception { check(1); }

    @Test(timeout = 5000)
    public void case2() throws Exception { check(2); }

    @Test(timeout = 5000)
    public void case3() throws Exception { check(3); }

    @Test(timeout = 5000)
    public void case4() throws Exception { check(4); }

    @Test(timeout = 5000)
    public void case5() throws Exception { check(5); }

    @Test(timeout = 5000)
    public void case6() throws Exception { check(6); }

    @Test(timeout = 5000)
    public void case7() throws Exception { check(7); }

    @Test(timeout = 5000)
    public void case8() throws Exception { check(8); }

    @Test(timeout = 5000)
    public void case9() throws Exception { check(9); }

    private void check(int index) throws Exception {
        byte[] input = Files.readAllBytes(DIRECTORY.resolve("in" + index + ".txt"));
        String expected = Files.readString(DIRECTORY.resolve("out" + index + ".txt")).trim();
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input));
            System.setOut(captured);
            Solution.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        assertEquals(expected, output.toString(StandardCharsets.UTF_8).trim());
    }
}
