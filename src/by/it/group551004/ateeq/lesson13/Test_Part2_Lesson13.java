package by.it.group551004.ateeq.lesson13;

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
        run("2 -> 1, 3 -> 1, 4 -> 2, 4 -> 3", true).include("4 2 3 1");
        run("1 -> 2", true).include("1 2");
        run("2 -> 3, 1 -> 2", true).include("1 2 3");
        run("X -> Y, Y -> Z", true).include("X Y Z");
        run("B -> C, A -> B", true).include("A B C");
        run("B -> C, A -> C", true).include("A B C");
        run("A -> D, B -> D, C -> D", true).include("A B C D");
        run("1 -> 4, 2 -> 4, 3 -> 4", true).include("1 2 3 4");
        run("5 -> 6, 4 -> 5, 3 -> 4, 2 -> 3, 1 -> 2", true).include("1 2 3 4 5 6");
        run("A -> B, B -> C, C -> D, D -> E", true).include("A B C D E");
        run("A -> C, B -> C, C -> D", true).include("A B C D");
        run("0 -> 3, 1 -> 3, 2 -> 3", true).include("0 1 2 3");
        run("A -> B, C -> D, B -> D", true).include("A B C D");
        run("K -> L, M -> L, L -> N", true).include("K M L N");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> A", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> D", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 1", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4", true).include("no").exclude("yes");
        run("A -> B, B -> A", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 2", true).include("yes").exclude("no");
        run("A -> B, A -> C, B -> D, C -> D", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 3, 3 -> 4, 4 -> 0", true).include("yes").exclude("no");
        run("1 -> 2, 3 -> 4, 5 -> 6", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 1, 3 -> 4", true).include("yes").exclude("no");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        run("1->2, 2->1", true)
                .include("12");
        run("1->2, 2->3, 3->1", true)
                .include("123");
        run("A->B, B->C, C->A, C->D, D->E, E->D", true)
                .include("ABC\nDE");
        run("A->B, B->C, C->D", true)
                .include("A\nB\nC\nD");
        run("A->B, B->A, C->D, D->C, B->C", true)
                .include("AB\nCD");
        run("1->2, 2->1, 2->3, 3->4, 4->3", true)
                .include("12\n34");
        run("X->Y, Y->Z, Z->X, Z->W", true)
                .include("XYZ\nW");
    }
}
