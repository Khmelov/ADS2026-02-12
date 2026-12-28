package by.it.group510901.gur.lesson13;

import by.it.HomeWork;
import org.junit.Test;

@SuppressWarnings("NewClassNamingConvention")
public class Test_Part2_Lesson13 extends HomeWork {

    @Test
    public void testGraphA() {
        run("0 -> 1", true).include("0 1");
        run("0 -> 1, 1 -> 2", true).include("0 1 2");
        run("0 -> 2, 1 -> 2, 0 -> 1", true).include("0 1 2");
        run("0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1", true).include("0 1 2 3");
        run("1 -> 3, 2 -> 3, 2 -> 3, 0 -> 1, 0 -> 2", true).include("0 1 2 3");
        run("0 -> 1, 0 -> 2, 0 -> 2, 1 -> 3, 1 -> 3, 2 -> 3", true).include("0 1 2 3");
        run("A -> B, A -> C, B -> D, C -> D", true).include("A B C D");
        run("A -> B, A -> C, B -> D, C -> D, A -> D", true).include("A B C D");


        run("0 -> 1, 2 -> 3", true).include("0 1 2 3");
        run("10 -> 2", true).include("10 2");
        run("1 -> 2, 3 -> 4, 1 -> 4", true).include("1 2 3 4");
        run("A -> B, A -> C", true).include("A B C");
        run("X -> Y, Y -> Z", true).include("X Y Z");
        run("K -> L", true).include("K L");
        run("P -> Q, R -> S", true).include("P Q R S");
        run("B -> C, A -> C", true).include("A B C");
        run("C -> D, B -> D, A -> D", true).include("A B C D");
        run("Z -> A", true).include("Z A");
        run("M -> N, N -> O, O -> P", true).include("M N O P");
        run("5 -> 6, 7 -> 8, 9 -> 10", true).include("5 6 7 8 9 10");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");

        run("1 -> 1", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 1", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> A", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> D", true).include("no").exclude("yes");
        run("A -> B, C -> D", true).include("no").exclude("yes");
        run("A -> B, B -> C, C -> B, D -> E", true).include("yes").exclude("no");
        run("X -> Y, Y -> X, Z -> W", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 2", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 1 -> 3", true).include("no").exclude("yes");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");


        run("1 -> 2", true).include("1\n2");
        run("1 -> 2, 2 -> 1", true).include("12");
        run("A -> B, B -> C, C -> A, C -> D", true).include("ABC\nD");
        run("A -> B, B -> A, C -> D, D -> C", true).include("AB\nCD");
        run("A -> B, B -> C, C -> B", true).include("A\nBC");
        run("A -> B, C -> B, B -> D", true).include("A\nC\nB\nD");
    }
}