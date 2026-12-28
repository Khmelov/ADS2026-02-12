package by.it.group551004.frantskevich.lesson13;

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
        // свои примеры
        run("5 -> 3, 3 -> 1", true).include("5 3 1");
        run("B -> A", true).include("B A");
        run("0 -> 1, 2 -> 3", true).include("0 1 2 3");
        run("2 -> 1, 3 -> 1, 0 -> 2", true).include("0 2 3 1");
        run("D -> A, B -> A, C -> A", true).include("B C D A");
        run("A -> B, B -> C, C -> D, D -> E", true).include("A B C D E");
        run("E -> D, D -> C, C -> B, B -> A", true).include("E D C B A");
        run("A -> C, B -> C, C -> D, C -> E", true).include("A B C D E");
        run("1 -> 2, 1 -> 3, 1 -> 4, 2 -> 5, 3 -> 5, 4 -> 5", true).include("1 2 3 4 5");
        run("x -> y, y -> z, x -> z, x -> z", true).include("x y z");
        run("3 -> 4, 1 -> 2, 0 -> 4", true).include("0 1 2 3 4");
        run("B -> E, A -> D, C -> F, A -> F", true).include("A B C D E F");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 20 (сейчас их 20).
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        // свои примеры
        run("0 -> 0", true).include("yes").exclude("no");
        run("A -> B, B -> A", true).include("yes").exclude("no");
        run("A -> B, A -> C, B -> D, C -> D", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 2", true).include("yes").exclude("no");
        run("1->2, 2->3, 1->3", true).include("no").exclude("yes");
        run("A -> B, C -> D, D -> C", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> D, D -> E, E -> A", true).include("yes").exclude("no");
        run("A -> B, B -> C, A -> C, C -> D, A -> D", true).include("no").exclude("yes");
        run("X -> Y, Y -> Z, Z -> Y", true).include("yes").exclude("no");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 12 (сейчас их 12).
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        // свои примеры
        run("A->B", true).include("A\nB");
        run("A->B, B->A", true).include("AB");
        run("A->A", true).include("A");
        run("A->B, B->C, C->A, C->D", true).include("ABC\nD");
        run("1->2, 2->1, 2->3, 3->4, 4->3, 4->5", true).include("12\n34\n5");
        run("A->B, B->C, C->A, C->D, D->E, E->F, F->D", true).include("ABC\nDEF");
        run("D->C, C->B, B->A, A->D", true).include("ABCD");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 8 (сейчас их 9).
    }


}