package by.it.group510902.vinnichuk.lesson13;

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
        run("B -> A", true).include("B A");
        run("2 -> 3, 1 -> 2, 0 -> 1", true).include("0 1 2 3");
        run("0 -> 1, 2 -> 3", true).include("0 1 2 3");
        run("X -> Y, A -> B", true).include("A B X Y");
        run("0 -> 3, 0 -> 2, 0 -> 1", true).include("0 1 2 3");
        run("2 -> 3, 0 -> 3, 1 -> 3", true).include("0 1 2 3");
        run("10 -> 30, 20 -> 30, 5 -> 30", true).include("10 20 5 30");
        run("A -> B, A -> C, B -> E, C -> D, C -> E", true).include("A B C D E");
        run("0 -> 1, 0 -> 2, 1 -> 3, 2 -> 3, 3 -> 4, 3 -> 5, 4 -> 6, 5 -> 6", true).include("0 1 2 3 4 5 6");
        run("A -> B, A -> B, A -> B", true).include("A B");
        run("First -> Second, Second -> Third", true).include("First Second Third");
        run("Start -> B, Start -> A, A -> End, B -> End", true).include("Start A B End");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 12 (сейчас их 3).
        run("1 -> 2, 3 -> 4, 5 -> 6", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 1", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5, 3 -> 1", true).include("yes").exclude("no");
        run("10 -> 20, 20 -> 30, 30 -> 40, 40 -> 50, 50 -> 60", true).include("no").exclude("yes");
        run("5 -> 5", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5, 2 -> 5", true).include("no").exclude("yes");
        run("1 -> 2, 1 -> 3, 2 -> 4, 3 -> 4", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 2", true).include("yes").exclude("no");
        run("1 -> 2, 2 -> 3, 4 -> 5, 5 -> 6, 6 -> 4", true).include("yes").exclude("no");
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
        run("A->Z, Z->X, X->Y, Y->Z", true)
                .include("A\nXYZ");

        run("A->B, B->C, C->D, D->E", true)
                .include("A\nB\nC\nD\nE");

        run("A->B, B->C, C->D, D->B, D->E", true)
                .include("A\nBCD\nE");

        run("A->B, B->C, C->B, A->D, D->E, E->D", true)
                .include("A\nDE\nBC");

        run("M->N, M->O, M->P", true)
                .include("M\nP\nO\nN");

        run("D->C, C->B, B->A, A->D", true)
                .include("ABCD");
    }


}