package by.bsuir.dsa.csv2026.gr551002.Севкович;

@Test
public void testExample10() throws Exception {
    String input = """
            6 8 2
            0 1 1 0
            0 2 1 0
            1 3 1 1
            1 4 1 2
            2 3 1 2
            2 4 1 100
            3 5 1 0
            4 5 1 0
            """;

    assertEquals("""
            flow = 2
            cost = 4
            status = OK
            """.trim(), run(input));
}

private String run(String input) throws Exception {
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    ByteArrayOutputStream out = new ByteArrayOutputStream();

    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    System.setIn(in);
    System.setOut(new PrintStream(out));

    try {
        main(new String[0]);
    } finally {
        System.setIn(oldIn);
        System.setOut(oldOut);
    }

    return out.toString().trim().replace("\r\n", "\n");
}