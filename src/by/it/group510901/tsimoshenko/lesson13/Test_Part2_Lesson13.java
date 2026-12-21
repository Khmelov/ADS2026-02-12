package by.it.group510901.tsimoshenko.lesson13;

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
        run("3 -> 2, 2 -> 1, 1 -> 0", true).include("3 2 1 0");
        run("A -> C, B -> C, C -> D, C -> E", true).include("A B C D E");
        run("0 -> 1, 2 -> 3", true).include("0 1 2 3");
        run("1 -> 0, 3 -> 2", true).include("1 0 3 2");
        run("A -> D, B -> D, C -> D, D -> E", true).include("A B C D E");
        run("E -> D, E -> C, D -> B, C -> B, B -> A", true).include("E C D B A");
        run("0 -> 2, 0 -> 3, 1 -> 3, 1 -> 4, 2 -> 5, 3 -> 5, 4 -> 5", true).include("0 1 2 3 4 5");
        run("B -> A, C -> A, D -> B, D -> C, E -> D", true).include("E D B C A");
        run("0 -> 4, 1 -> 4, 2 -> 0, 2 -> 1, 3 -> 2, 4 -> 5", true).include("3 2 0 1 4 5");
        run("A -> B, A -> E, B -> C, B -> D, E -> D, C -> F, D -> F, E -> F", true).include("A B C E D F");
        run("5 -> 2, 5 -> 0, 4 -> 0, 4 -> 1, 2 -> 3, 3 -> 1", true).include("4 5 0 2 3 1");
        run("F -> C, F -> A, E -> A, E -> B, C -> D, D -> B, A -> G, B -> G", true).include("E F A C D B G");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        run("0 -> 0", true).include("yes").exclude("no");
        run("0 -> 1, 1 -> 0", true).include("yes").exclude("no");
        run("0 -> 1, 0 -> 2, 1 -> 3, 2 -> 3", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 3, 3 -> 1", true).include("yes").exclude("no");
        run("0 -> 1, 1 -> 2, 3 -> 4, 4 -> 5, 5 -> 3", true).include("yes").exclude("no");
        run("0 -> 1, 1 -> 2, 3 -> 4, 4 -> 5", true).include("no").exclude("yes");
        run("A -> B, B -> C, C -> D, D -> E, A -> E, B -> D", true).include("no").exclude("yes");
        run("A -> B, B -> C, C -> D, D -> E, E -> B", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 2, 4 -> 5, 5 -> 6", true).include("yes").exclude("no");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        run("A->B, B->C, C->A", true)
                .include("ABC");
        run("A->B, B->C, C->D", true)
                .include("A\nB\nC\nD");
        run("A->B, B->A, B->C, C->D, D->C, D->E", true)
                .include("AB\nCD\nE");
        run("1->2, 2->1, 2->3, 3->4, 4->5, 5->3, 5->6, 6->7, 7->6", true)
                .include("12\n345\n67");
        run("A->B, B->C, C->B, C->D, D->E, E->D, E->F, F->G, G->H, H->F", true)
                .include("A\nBC\nDE\nFGH");
        run("M->N, N->O, O->M, O->P, P->Q, Q->R, R->P, R->S, S->T, T->S, Q->S", true)
                .include("MNO\nPQR\nST");
    }


}