package by.it.group510901.blyshko.lesson13;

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

        run("4->5, 3->4, 2->3, 1->2, 0->1", true).include("0 1 2 3 4 5");
        run("A->D, B->D, C->D", true).include("A B C D");
        run("Z->A, A->B", true).include("Z A B");
        run("A->D, B->C, C->E, D->E", true).include("A B C D E");
        run("A->Z, B->C", true).include("A B C Z");
        run("10->2, 1->2", true).include("1 10 2");
        run("A->B, B->C, A->C, C->D, D->E", true).include("A B C D E");
        run("C->D, A->B", true).include("A B C D");
        run("A->C, B->C, C->D, C->E, D->F, E->F", true).include("A B C D E F");
        run("start->right, start->left, left->end, right->end", true).include("start left right end");
        run("F->G, D->F, E->F, B->D, C->E, A->B, A->C", true).include("A B C D E F G");
        run("0->3, 1->3, 2->4, 3->5, 4->5", true).include("0 1 2 3 4 5");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");

        run("A->A", true).include("yes").exclude("no");
        run("A->B, B->A", true).include("yes").exclude("no");
        run("A->B, C->D, D->C", true).include("yes").exclude("no");
        run("A->B, B->C, C->D, D->B", true).include("yes").exclude("no");
        run("A->B, A->C, B->D, C->D", true).include("no").exclude("yes");
        run("A->B, A->B, B->C", true).include("no").exclude("yes");
        run("E->D, D->C, C->B, B->A", true).include("no").exclude("yes");
        run("A->B, B->C, C->D, D->E, E->A", true).include("yes").exclude("no");
        run("A->D, B->D, B->C, C->E, D->E", true).include("no").exclude("yes");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");

        run("A->A", true).include("A");
        run("A->B", true).include("A\nB");
        run("A->B, B->C, C->A", true).include("ABC");
        run("A->B, B->A, B->C, C->D, D->C, D->E, E->F, F->E", true).include("AB\nCD\nEF");
        run("A->A, A->B, B->B, B->C, C->C", true).include("A\nB\nC");
        run("A->B, A->B, B->A, B->C, C->D, D->E, E->C, E->F", true).include("AB\nCDE\nF");
    }


}
