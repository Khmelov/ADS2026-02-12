package by.it.group510901.blyshko.lesson14;

import by.it.HomeWork;
import org.junit.Test;

public class Lesson14RegressionTest extends HomeWork {
    @Test
    public void testPointsA() {
        // Exact threshold does not connect points; transitive links do.
        run("5 2\n0 0 0\n3 4 0\n").is("1 1\n");
        run("3 3\n0 0 0\n2 0 0\n4 0 0\n").is("3\n");
        run("0 2\n1 1 1\n1 1 1\n").is("1 1\n");
        run("1 2\n1 1 1\n1 1 1\n").is("2\n");
        run("1 2\n-2147483648 0 0\n2147483647 0 0\n").is("1 1\n");
    }

    @Test
    public void testSitesB() {
        run("a+a\na+b\nb+a\nc+d\nb+c\nend\n").is("4\n");
        run("a+b\nc+c\nd+e\nend\n").is("2 2 1\n");
        run("  a + b  \nb+c\nend\n").is("3\n");
    }

    @Test
    public void testStatesHanoiTowerC() {
        run("0").is("\n");
        run("1").is("1\n");
        run("6").is("1 4 8 22 28\n");
    }
}
