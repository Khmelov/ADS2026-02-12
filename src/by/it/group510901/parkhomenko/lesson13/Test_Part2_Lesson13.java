package by.it.group510901.parkhomenko.lesson13;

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
        run("B->C, A->D", true).include("A B C D");
        run("B->A, C->D", true).include("B A C D");
        run("Z->A, Y->B, X->C", true).include("X C Y B Z A");
        run("A->E, B->E, C->F, E->F", true).include("A B C E F");
        run("D->E, C->D, B->C, A->B", true).include("A B C D E");
        run("A->D, A->C, A->B", true).include("A B C D");
        run("D->E, C->E, B->E, A->E", true).include("A B C D E");
        run("2->9, 10->9, 1->9", true).include("1 10 2 9");
        run("Start -> Left, Start->Right, Left -> End, Right->End", true)
                .include("Start Left Right End");
        run("A->B, A->B, B->C, B->C", true).include("A B C");
        run("D->G, A->C, C->F, B->C, F->G, A->D", true).include("A B C D F G");
        run("C->A, D->A, B->D, B->C, A->E", true).include("B C D A E");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        run("A->A", true).include("yes").exclude("no");
        run("A->B, B->A", true).include("yes").exclude("no");
        run("A->B, C->D, D->C", true).include("yes").exclude("no");
        run("A->B, B->C, C->D, D->B, D->E", true).include("yes").exclude("no");
        run("A->B, A->B, B->C", true).include("no").exclude("yes");
        run("A->B, A->C, B->D, C->D", true).include("no").exclude("yes");
        run("A->B, C->D, E->F", true).include("no").exclude("yes");
        run("start->middle, middle->end, end->start", true).include("yes").exclude("no");
        run("D->A, C->A, B->D, B->C, A->E", true).include("no").exclude("yes");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        run("A->B, B->C", true).include("A\nB\nC");
        run("C->A, A->B, B->C", true).include("ABC");
        run("A->A, A->B, B->B", true).include("A\nB");
        run("B->A, A->B, A->B, B->C, C->D, D->C, D->E", true).include("AB\nCD\nE");
        run("Z->A, A->C, C->B, B->A, C->X, X->Y, Y->X", true).include("Z\nABC\nXY");
        run("K -> J, J -> K, K->M, M->N, N->O, O->N, O->P", true).include("JK\nM\nNO\nP");
    }


}
