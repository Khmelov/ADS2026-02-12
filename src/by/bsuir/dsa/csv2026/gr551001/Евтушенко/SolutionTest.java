package by.bsuir.dsa.csv2026.gr551001.Евтушенко;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SolutionTest {

    private Solution.InvertedIndex index;

    @Before
    public void setUp() {
        index = new Solution.InvertedIndex();
    }

    @Test
    public void testSampleQueries() {
        index.addPage("the quick brown fox jumps over the lazy dog");
        index.addPage("the lazy dog sleeps all day");
        index.addPage("a quick fox is a clever fox");
        index.addPage("dogs and foxes are both canines");
        index.addPage("the brown bear sleeps all winter");

        assertEquals(
                Arrays.asList(
                        "the quick brown fox jumps over the lazy dog",
                        "a quick fox is a clever fox"
                ),
                index.query("quick fox")
        );

        assertEquals(
                Arrays.asList(
                        "the quick brown fox jumps over the lazy dog",
                        "the lazy dog sleeps all day"
                ),
                index.query("lazy dog")
        );

        assertEquals(
                Arrays.asList(
                        "the quick brown fox jumps over the lazy dog",
                        "the brown bear sleeps all winter"
                ),
                index.query("brown")
        );

        assertTrue(index.query("fox sleeps").isEmpty());
        assertTrue(index.query("cat").isEmpty());
    }

    @Test
    public void testMainStandardIO() throws Exception {
        String input = String.join("\n",
                "page",
                "the quick brown fox jumps over the lazy dog",
                "page",
                "the lazy dog sleeps all day",
                "page",
                "a quick fox is a clever fox",
                "page",
                "dogs and foxes are both canines",
                "page",
                "the brown bear sleeps all winter",
                "query",
                "quick fox",
                "query",
                "lazy dog",
                "query",
                "brown",
                "query",
                "fox sleeps",
                "query",
                "cat"
        ) + "\n";

        String expectedOutput = String.join(System.lineSeparator(),
                "the quick brown fox jumps over the lazy dog",
                "a quick fox is a clever fox",
                "",
                "the quick brown fox jumps over the lazy dog",
                "the lazy dog sleeps all day",
                "",
                "the quick brown fox jumps over the lazy dog",
                "the brown bear sleeps all winter",
                "",
                ""
        ) + System.lineSeparator();

        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(outContent, true, StandardCharsets.UTF_8.name()));

            Solution.main(new String[0]);

            assertEquals(expectedOutput, outContent.toString(StandardCharsets.UTF_8.name()));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    public void testPrefixNotMatchedAsWholeWord() {
        index.addPage("dogs and foxes are both canines");
        index.addPage("caterpillar");

        assertTrue(index.query("dog").isEmpty());
        assertTrue(index.query("fox").isEmpty());
        assertTrue(index.query("cat").isEmpty());
    }

    @Test
    public void testDuplicateWordsInPageAndQuery() {
        index.addPage("buffalo buffalo buffalo");
        index.addPage("buffalo");

        List<String> res = index.query("buffalo buffalo");
        assertEquals(Arrays.asList("buffalo buffalo buffalo", "buffalo"), res);
    }

    @Test
    public void testEmptyIndexAndEmptyStrings() {
        assertTrue(index.query("hello").isEmpty());
        assertTrue(index.query("").isEmpty());

        index.addPage("");
        index.addPage("single");

        assertTrue(index.query("").isEmpty());
        assertEquals(Collections.singletonList("single"), index.query("single"));
    }

    @Test
    public void testSingleCharacterWordsAndBoundaryLetters() {
        index.addPage("a z m");
        index.addPage("a");
        index.addPage("z");

        assertEquals(Collections.singletonList("a z m"), index.query("a z"));
        assertEquals(Arrays.asList("a z m", "a"), index.query("a"));
        assertEquals(Arrays.asList("a z m", "z"), index.query("z"));
    }

    @Test
    public void testDynamicPageAdditionsBetweenQueries() {
        index.addPage("first page");
        assertEquals(Collections.singletonList("first page"), index.query("page"));

        index.addPage("second page");
        assertEquals(Arrays.asList("first page", "second page"), index.query("page"));
    }

		@Test(timeout = 1000)
    public void testLargeScaleBitSetCrossWordBoundaries() {
        for (int i = 0; i < 1000; i++) {
            String suffix = " " + encodeLetters(i);
            if (i % 2 == 0 && i % 3 == 0) {
                index.addPage("even three target" + suffix);
            } else if (i % 2 == 0) {
                index.addPage("even only" + suffix);
            } else if (i % 3 == 0) {
                index.addPage("three only" + suffix);
            } else {
                index.addPage("other" + suffix);
            }
        }

        List<String> matches = index.query("even three");
        assertEquals(167, matches.size());
        for (String match : matches) {
            assertTrue(match.startsWith("even three target "));
        }
    }

    private String encodeLetters(int n) {
        StringBuilder sb = new StringBuilder();
        do {
            sb.append((char) ('a' + (n % 26)));
            n /= 26;
        } while (n > 0);
        return sb.toString();
    }
}