package by.it.group551001.vinogradov.lesson13;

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
        run("C -> D, A -> B", true).include("A B C D");
        run("3 -> 4, 1 -> 2", true).include("1 2 3 4");
        run("A -> C, B -> C, D -> E", true).include("A B C D E");
        run("A -> D, B -> D, C -> D", true).include("A B C D");
        run("A -> B, B -> C, C -> D, D -> E", true).include("A B C D E");
        run("A -> C, B -> C, C -> E, D -> E", true).include("A B C D E");
        run("F -> G, A -> C, B -> C, C -> D, D -> E", true).include("A B C D E F G");
        run("0 -> 5, 1 -> 5, 2 -> 4, 3 -> 4", true).include("0 1 2 3 4 5");
        run("A -> F, B -> F, C -> D, D -> E", true).include("A B C D E F");
        run("5 -> 6, 3 -> 4, 1 -> 2", true).include("1 2 3 4 5 6");
        run("A -> Z, B -> C", true).include("A B C Z");
        run("2 -> 3, 1 -> 4, 0 -> 4, 0 -> 2", true).include("0 1 2 3 4");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> D", true).include("no").exclude("yes");
        run("A -> B, B -> A", true).include("yes").exclude("no");
        run("0 -> 1, 0 -> 2, 1 -> 3, 2 -> 3", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 1", true).include("yes").exclude("no");
        run("0 -> 1, 2 -> 3", true).include("no").exclude("yes");
        run("0 -> 1, 2 -> 3, 3 -> 2", true).include("yes").exclude("no");
        run("A -> A", true).include("yes").exclude("no");
        run("0 -> 1, 0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 3, 3 -> 1", true).include("yes").exclude("no");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true).include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true).include("C\nABDHI\nE\nFGK");
        run("A->B, A->C, B->C, B->D, C->D, D->E", true).include("A\nB\nC\nD\nE");
        run("A->B, B->C, C->D, D->E, E->F, F->A, A->D, C->F", true).include("ABCDEF");
        run("A->A, A->B, B->B, B->C, C->D, D->C, D->E, E->E", true).include("A\nB\nCD\nE");
        run("D->B, B->F, F->D, F->A, F->A, A->E, E->A, E->C, C->G, G->C", true).include("BDF\nAE\nCG");
        run("Z->Y, Y->Z, Y->M, M->N, N->M, N->A, A->B, B->C, C->A, C->D, Z->D", true).include("YZ\nMN\nABC\nD");
        run("A->B, B->A, B->C, C->D, D->E, E->D, E->F, F->G, G->H, H->F, A->H, C->G", true).include("AB\nC\nDE\nFGH");
    }


}