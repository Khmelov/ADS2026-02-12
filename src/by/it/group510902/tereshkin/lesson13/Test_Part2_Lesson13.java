package by.it.group510902.tereshkin.lesson13;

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

        run("D -> E, B -> D, A -> B, C -> D", true).include("A B C D E");
        run("5 -> 4, 4 -> 3, 3 -> 2, 2 -> 1", true).include("5 4 3 2 1");
        run("A -> C, B -> C, C -> D, D -> E", true).include("A B C D E");
        run("Z -> X, X -> Y, Y -> A", true).include("Z X Y A");
        run("1 -> 3, 2 -> 3, 3 -> 4, 4 -> 5", true).include("1 2 3 4 5");
        run("A -> B, C -> D, E -> F", true).include("A B C D E F");
        run("B -> C, A -> C, D -> E, C -> E", true).include("A B C D E");
        run("3 -> 1, 2 -> 1, 4 -> 2, 4 -> 3", true).include("4 2 3 1");
        run("A -> D, B -> D, C -> D, D -> E", true).include("A B C D E");
        run("10 -> 20, 20 -> 30, 10 -> 30", true).include("10 20 30");
        run("A -> B, A -> C, B -> E, C -> D, D -> E", true).include("A B C D E");
        run("1 -> 2, 1 -> 3, 2 -> 4, 3 -> 4, 4 -> 5", true).include("1 2 3 4 5");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");

        run("1 -> 2, 1 -> 3, 2 -> 3", true).include("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 1", true).include("yes");
        run("A -> B, B -> C, C -> D", true).include("no");
        run("A -> B, B -> A", true).include("yes");
        run("A -> B, B -> C, C -> A, D -> E", true).include("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5", true).include("no");
        run("1 -> 2, 2 -> 3, 3 -> 1, 3 -> 4", true).include("yes");
        run("A -> B, B -> C, C -> D, D -> E, E -> F", true).include("no");
        run("A -> B, B -> C, C -> D, D -> B", true).include("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5, 5 -> 3", true).include("yes");
        run("A -> A", true).include("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 2, 4 -> 5", true).include("yes");
        run("A -> B, C -> D, E -> F", true).include("no");
        run("1 -> 2, 1 -> 3, 2 -> 4, 3 -> 4", true).include("no");
        run("A -> B, B -> C, C -> A, C -> D, D -> E", true).include("yes");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");

        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");

        run("A->B, B->A", true)
                .include("AB");

        run("A->B, B->C, C->D", true)
                .include("A\nB\nC\nD");

        run("A->B, B->A, B->C, C->D, D->C", true)
                .include("AB\nCD");

        run("A->B, B->C, C->A, C->D, D->E, E->D, E->F, F->G, G->F", true)
                .include("ABC\nDE\nFG");

        run("A->B, B->A, C->D, D->C, A->C", true)
                .include("AB\nCD");
    }
}