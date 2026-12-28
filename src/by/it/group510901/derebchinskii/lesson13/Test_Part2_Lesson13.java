package by.it.group510901.derebchinskii.lesson13;

import by.it.HomeWork;
import org.junit.Test;

@SuppressWarnings("NewClassNamingConvention")
public class Test_Part2_Lesson13 extends HomeWork {

    @Test
    public void testGraphA() {
        run("0 -> 1, 0 -> 2", true).include("0 1 2");
        run("B -> A, C -> A", true).include("B C A");
        run("2 -> 0, 3 -> 1", true).include("2 0 3 1");
        run("10 -> 2, 1 -> 2", true).include("1 10 2");
        run("Z -> Y, A -> B", true).include("A B Z Y");
        run("c -> d, b -> d, a -> c", true).include("a b c d");
        run("A -> D, B -> C, C -> D", true).include("A B C D");
        run("x -> y, x -> y, y -> z", true).include("x y z");
        run("d -> e, c -> f, b -> c, a -> c, e -> f", true).include("a b c d e f");
        run("D -> E, E -> F, F -> G, G -> H", true).include("D E F G H");
        run("a -> x, b -> x, x -> y, c -> y", true).include("a b c x y");
        run("b -> z, zz -> z, aa -> zz", true).include("aa b zz z");
        run("0 -> 1", true).include("0 1");
        run("0 -> 1, 1 -> 2", true).include("0 1 2");
        run("0 -> 2, 1 -> 2, 0 -> 1", true).include("0 1 2");
        run("0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1", true).include("0 1 2 3");
        run("1 -> 3, 2 -> 3, 2 -> 3, 0 -> 1, 0 -> 2", true).include("0 1 2 3");
        run("0 -> 1, 0 -> 2, 0 -> 2, 1 -> 3, 1 -> 3, 2 -> 3", true).include("0 1 2 3");
        run("A -> B, A -> C, B -> D, C -> D", true).include("A B C D");
        run("A -> B, A -> C, B -> D, C -> D, A -> D", true).include("A B C D");
    }

    @Test
    public void testGraphB() {
        run("A -> A", true).include("yes");
        run("A -> B, B -> A", true).include("yes");
        run("A -> B, A -> B", true).include("no");
        run("A -> B, C -> D, D -> C", true).include("yes");
        run("A -> B, C -> D, E -> F", true).include("no");
        run("A -> B, B -> C, C -> D, D -> B", true).include("yes");
        run("A -> B, A -> C, B -> D, C -> D", true).include("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 1", true).include("yes");
        run("a -> m, b -> m, m -> n, n -> z", true).include("no");
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
    }

    @Test
    public void testGraphC() {
        run("A->A", true).include("A");
        run("A->B, B->A, B->C", true).include("AB\nC");
        run("A->B, B->C, C->D", true).include("A\nB\nC\nD");
        run("Z->X, X->Y, Y->Z", true).include("XYZ");
        run("A->B, B->A, B->C, C->D, D->C, D->E, E->F, F->E", true).include("AB\nCD\nEF");
        run("M->T, T->X, X->T, X->Z, Z->Z", true).include("M\nTX\nZ");
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
    }


}