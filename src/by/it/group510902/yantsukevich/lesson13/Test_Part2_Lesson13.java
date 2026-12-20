package by.it.group510902.yantsukevich.lesson13;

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


        run("0 -> 2, 1 -> 3", true).include("0 1 2 3");
        run("0 -> 3, 1 -> 2", true).include("0 1 2 3");
        run("3 -> 2, 2 -> 1, 1 -> 0", true).include("3 2 1 0");
        run("5 -> 6, 6 -> 7, 7 -> 8", true).include("5 6 7 8");
        run("4 -> 5, 1 -> 2", true).include("1 2 4 5");
        run("3 -> 4, 1 -> 2, 0 -> 5", true).include("0 1 2 3 4 5");
        run("0 -> 1, 0 -> 2, 0 -> 3", true).include("0 1 2 3");
        run("1 -> 4, 2 -> 4, 3 -> 4, 0 -> 1", true).include("0 1 2 3 4");
        run("0 -> 2, 0 -> 3, 1 -> 3, 2 -> 4, 3 -> 4", true).include("0 1 2 3 4");
        run("A -> C, B -> C, C -> D, D -> E", true).include("A B C D E");
        run("9 -> 8, 2 -> 8, 1 -> 9", true).include("1 2 9 8");
        run("C -> E, A -> D, B -> D", true).include("A B C D E");
    }


    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");


        run("1 -> 2, 2 -> 3, 3 -> 1", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5, 5 -> 1", true).include("yes").exclude("no");
        run("1 -> 2, 3 -> 4, 4 -> 3", true).include("yes").exclude("no");
        run("1 -> 2, 3 -> 4, 5 -> 6", true).include("no").exclude("yes");
        run("1 -> 2, 1 -> 3, 2 -> 4, 3 -> 4", true).include("no").exclude("yes");
        run("1 -> 2, 1 -> 3, 2 -> 4, 4 -> 2, 3 -> 5", true).include("yes").exclude("no");
        run("1 -> 3, 2 -> 3, 3 -> 4", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 1, 1 -> 4, 4 -> 5", true).include("yes").exclude("no");
        run("1 -> 1", true).include("yes").exclude("no");
        run("1 -> 2, 1 -> 3, 2 -> 4, 3 -> 4, 4 -> 5, 2 -> 5", true).include("no").exclude("yes");
    }



    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");

        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");

        run("A->B, B->C, C->D, D->A", true)
                .include("ABCD");

        run("A->B, B->C, C->D", true)
                .include("A\nB\nC\nD");

        run("A->B, B->A, B->C, C->D, D->C, D->E, E->F, F->E", true)
                .include("AB\nCD\nEF");

        run("A->B, B->C, C->B, C->D, D->E, E->D", true)
                .include("A\nBC\nDE");

        run("A->B, B->C, C->D, D->A, D->E, E->F", true)
                .include("ABCD\nE\nF");

        run("A->B, B->A, B->C, C->D, D->C", true)
                .include("AB\nCD");
    }



}