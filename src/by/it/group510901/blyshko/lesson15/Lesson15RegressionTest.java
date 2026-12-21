package by.it.group510901.blyshko.lesson15;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Lesson15RegressionTest {
    @Test
    public void cleanKeepsCommentMarkersInsideStrings() {
        String code = "String s = \"https://site/*path*/\";";
        String text = "package demo;\r\nimport java.util.*;\r\n/* header */" + code + "// end";
        assertEquals("/* header */" + code + "// end", SourceScannerSupport.clean(text, false));
        assertEquals(code, SourceScannerSupport.clean(text, true));
    }

    @Test
    public void copyThresholdIsExclusive() {
        assertEquals(9, SourceScannerC.distance("class A123456789 {}", "class Aabcdefghi {}"));
        assertEquals(10, SourceScannerC.distance("class A1234567890 {}", "class Aabcdefghij {}"));
        assertEquals(3, SourceScannerC.distance("kitten", "sitting"));
    }
}
