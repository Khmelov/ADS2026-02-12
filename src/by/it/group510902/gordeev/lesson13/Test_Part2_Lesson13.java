package by.it.group510902.gordeev.lesson13;

import by.it.HomeWork;
import org.junit.Test;

@SuppressWarnings("NewClassNamingConvention")
public class Test_Part2_Lesson13 extends HomeWork {

    @Test
    public void testGraphA() {
        // Базовые тесты
        run("0 -> 1", true).include("0 1");
        run("0 -> 1, 1 -> 2", true).include("0 1 2");
        run("0 -> 2, 1 -> 2, 0 -> 1", true).include("0 1 2");
        run("0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1", true).include("0 1 2 3");
        run("1 -> 3, 2 -> 3, 2 -> 3, 0 -> 1, 0 -> 2", true).include("0 1 2 3");
        run("0 -> 1, 0 -> 2, 0 -> 2, 1 -> 3, 1 -> 3, 2 -> 3", true).include("0 1 2 3");
        run("A -> B, A -> C, B -> D, C -> D", true).include("A B C D");
        run("A -> B, A -> C, B -> D, C -> D, A -> D", true).include("A B C D");

        // Дополнительные тесты (всего 20)
        run("B -> C, A -> C", true).include("A B C");
        run("3 -> 1, 2 -> 1, 0 -> 1", true).include("0 2 3 1");
        run("D -> E, C -> D, B -> C, A -> B", true).include("A B C D E");
        run("Z -> A, Y -> A, X -> A", true).include("X Y Z A");
        run("0 -> 1, 2 -> 3", true).include("0 1 2 3");
        run("2 -> 3, 0 -> 1", true).include("0 1 2 3");
        run("A -> C, B -> D, C -> E, D -> E", true).include("A B C D E");
        run("1 -> 2, 1 -> 3, 1 -> 4, 2 -> 5, 3 -> 5, 4 -> 5", true).include("1 2 3 4 5");
        run("E -> F, C -> D, A -> B", true).include("A B C D E F");
        run("0 -> 4, 1 -> 4, 2 -> 4, 3 -> 4", true).include("0 1 2 3 4");
        run("A -> B, A -> C, B -> E, C -> D, D -> E", true).include("A B C D E");
        run("5 -> 4, 4 -> 3, 3 -> 2, 2 -> 1, 1 -> 0", true).include("5 4 3 2 1 0");
    }

    @Test
    public void testGraphB() {
        // Базовые тесты
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");

        // Дополнительные тесты (всего 12)
        run("1 -> 2, 1 -> 3, 2 -> 3", true).include("no").exclude("yes");
        run("0 -> 0", true).include("yes").exclude("no");
        run("0 -> 1, 1 -> 0", true).include("yes").exclude("no");
        run("A -> B, B -> C, A -> C", true).include("no").exclude("yes");
        run("A -> B, B -> C, C -> D, D -> B", true).include("yes").exclude("no");
        run("0 -> 1, 2 -> 3, 3 -> 4, 4 -> 2", true).include("yes").exclude("no");
        run("0 -> 1, 2 -> 3, 4 -> 5", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5, 5 -> 1", true).include("yes").exclude("no");
        run("A -> B, B -> C, D -> C, D -> E, E -> B", true).include("no").exclude("yes");
    }

    @Test
    public void testGraphC() {
        // Базовые тесты
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");

        // Дополнительные тесты (всего 8)
        run("0->1, 1->2, 2->0", true)
                .include("012");
        run("A->B, B->C, C->D", true)
                .include("A\nB\nC\nD");
        run("A->B, B->A, B->C, C->D, D->C", true)
                .include("AB\nCD");
        run("0->1, 1->0, 2->3, 3->2, 1->2", true)
                .include("01\n23");
        run("A->B, B->C, C->A, D->E, E->F, F->D, C->D, F->G", true)
                .include("ABC\nDEF\nG");
        run("1->2, 2->1, 2->3, 3->4, 4->3, 4->5, 5->6, 6->5", true)
                .include("12\n34\n56");
    }
}