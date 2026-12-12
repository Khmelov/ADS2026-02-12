package by.it.group510901.kostykovich.lesson13;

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
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 20 (сейчас их 8).
        run("B -> C, A -> C", true).include("A B C");
        run("C -> D, A -> B", true).include("A B C D");
        run("3 -> 4, 1 -> 2, 0 -> 5", true).include("0 1 2 3 4 5");
        run("A -> D, B -> D, C -> D", true).include("A B C D");
        run("D -> A, D -> B, D -> C", true).include("D A B C");
        run("0 -> 2, 0 -> 3, 1 -> 3, 1 -> 4, 2 -> 5, 3 -> 5, 4 -> 5", true).include("0 1 2 3 4 5");
        run("E -> F, C -> D, A -> B, B -> C, D -> E", true).include("A B C D E F");
        run("2 -> 4, 1 -> 4, 3 -> 4, 0 -> 1, 0 -> 2, 0 -> 3", true).include("0 1 2 3 4");
        run("Z -> Y, X -> Y, W -> X, V -> W", true).include("V W X Z Y");
        run("1 -> 2, 1 -> 3, 2 -> 4, 2 -> 5, 3 -> 6, 3 -> 7", true).include("1 2 3 4 5 6 7");
        run("A -> C, B -> C, C -> D, C -> E, D -> F, E -> F", true).include("A B C D E F");
        run("5 -> 0, 5 -> 2, 4 -> 0, 4 -> 1, 2 -> 3, 3 -> 1", true).include("4 5 0 2 3 1");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        run("1 -> 2, 1 -> 3, 2 -> 3", true).include("no").exclude("yes");
        run("0 -> 0", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 1", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 2", true).include("yes").exclude("no");
        run("0 -> 1, 0 -> 2, 1 -> 3, 2 -> 3", true).include("no").exclude("yes");
        run("A -> B, C -> D, D -> E, E -> C", true).include("yes").exclude("no");
        run("A -> B, A -> C, B -> D, C -> D, D -> E, E -> F", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 1 -> 4, 4 -> 5, 5 -> 6", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 1, 4 -> 5", true).include("yes").exclude("no");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        run("A->B, B->C, C->D", true)
                .include("A\nB\nC\nD");
        run("A->B, B->A, C->D, D->C, B->C", true)
                .include("AB\nCD");
        run("1->2, 2->1, 1->3, 3->4, 4->3, 2->5", true)
                .include("12\n34\n5");
        run("A->B, B->C, C->A, B->D, D->E, E->F, F->D, E->G", true)
                .include("ABC\nDEF\nG");
        run("0->1, 1->2, 2->0, 2->3, 3->4, 4->5, 5->3, 5->6, 6->7, 7->6", true)
                .include("012\n345\n67");
        run("A->B, B->C, C->D, D->B, A->E, E->F, F->E", true)
                .include("A\nEF\nBCD");
    }


}