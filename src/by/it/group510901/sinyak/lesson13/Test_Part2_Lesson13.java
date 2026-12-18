package by.it.group510901.sinyak.lesson13;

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

        run("D -> C, C -> B, B -> A", true).include("D C B A");
        run("B -> D, A -> C", true).include("A B C D");
        run("1 -> 2, 1 -> 3, 2 -> 4, 2 -> 5, 3 -> 6, 3 -> 7", true).include("1 2 3 4 5 6 7");
        run("4 -> 2, 5 -> 2, 6 -> 3, 7 -> 3, 2 -> 1, 3 -> 1", true).include("4 5 2 6 7 3 1");
        run("5 -> 6, 3 -> 4, 1 -> 2, 4 -> 5, 2 -> 3", true).include("1 2 3 4 5 6");
        run("UI -> Core, DB -> Core, Auth -> DB, Auth -> UI, API -> Auth", true).include("API Auth DB UI Core");
        run("X -> Y, M -> N, A -> B", true).include("A B M N X Y");
        run("A -> B, A -> B, B -> C, B -> C, A -> C, A -> C", true).include("A B C");
        run("Root -> Z, Root -> A, Root -> M, Root -> B", true).include("Root A B M Z");
        run("Z -> End, A -> End, M -> End, B -> End", true).include("A B M Z End");
        run("1 -> 3, 1 -> 4, 2 -> 4, 2 -> 5, 3 -> 6, 4 -> 6, 5 -> 6", true).include("1 2 3 4 5 6");
        run("A -> C, B -> C, C -> D, C -> E, D -> F, E -> F, E -> G, F -> H, G -> H", true).include("A B C D E F G H");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 12 (сейчас их 3).

        run("0 -> 0", true).include("yes").exclude("no");
        run("0 -> 1, 1 -> 2, 2 -> 2", true).include("yes").exclude("no");
        run("A -> B, A -> C, B -> D, C -> D", true).include("no").exclude("yes");
        run("0 -> 1, 2 -> 3, 4 -> 5", true).include("no").exclude("yes");
        run("0 -> 1, 2 -> 3, 3 -> 4, 4 -> 2", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5, 5 -> 3, 5 -> 6", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> B", true).include("yes").exclude("no");
        run("1 -> 2, 1 -> 3, 2 -> 4, 3 -> 4, 4 -> 5, 3 -> 5, 5 -> 6", true).include("no").exclude("yes");
        run("A -> B, B -> C, C -> A, B -> D, D -> E, E -> B", true).include("yes").exclude("no");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 8 (сейчас их 2).

        run("A->B, B->C, C->D, D->A", true)
                .include("ABCD");
        run("1->2, 2->3, 3->4", true)
                .include("1\n2\n3\n4");
        run("1->2, 2->1, 2->3, 3->4, 4->3, 4->5, 5->6, 6->5", true)
                .include("12\n34\n56");
        run("A->A, A->B, B->C, C->B, C->D, D->D", true)
                .include("A\nBC\nD");
        run("1->2, 2->3, 3->1, 2->1, 3->4, 4->5, 5->4, 5->6", true)
                .include("123\n45\n6");
        run("X->Y, Y->Z, Z->X, X->A, Y->B, Z->C", true)
                .include("XYZ\nA\nB\nC");
    }


}