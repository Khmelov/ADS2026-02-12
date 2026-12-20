package by.it.group510901.haurilyuk.lesson13;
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

        // Дополнительные тесты (всего 20):
        run("A -> B, B -> C, C -> D, D -> E", true).include("A B C D E");
        run("E -> D, D -> C, C -> B, B -> A", true).include("E D C B A");
        run("A -> C, B -> C, C -> D, C -> E", true).include("A B C D E");
        run("X -> Y, Y -> Z, W -> Z, V -> W", true).include("V W X Y Z");
        run("M -> N, N -> O, O -> P, P -> Q", true).include("M N O P Q");
        run("A -> B, C -> D, E -> F, B -> G, D -> G, F -> G", true).include("A B C D E F G");
        run("A -> C, B -> C, C -> E, D -> E, E -> F", true).include("A B C D E F");
        run("Z -> Y, Y -> X, X -> W, W -> V", true).include("Z Y X W V");
        run("A -> B, C -> D, E -> F, G -> H", true).include("A B C D E F G H");
        run("A -> E, B -> E, C -> E, D -> E, E -> F", true).include("A B C D E F");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5, 5 -> 6", true).include("1 2 3 4 5 6");
        run("6 -> 5, 5 -> 4, 4 -> 3, 3 -> 2, 2 -> 1", true).include("6 5 4 3 2 1");
    }
    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 12 (сейчас их 3).

        // Дополнительные тесты (всего 12):
        run("A -> B, B -> C, C -> A", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> D", true).include("no").exclude("yes");
        run("A -> A", true).include("yes").exclude("no");
        run("A -> B, B -> A", true).include("yes").exclude("no");
        run("A -> B, C -> D", true).include("no").exclude("yes");
        run("A -> B, B -> C, C -> D, D -> B", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> D, D -> E", true).include("no").exclude("yes");
        run("A -> B, B -> C, C -> A, D -> E", true).include("yes").exclude("no");
        run("A -> B, B -> C, D -> E, E -> F", true).include("no").exclude("yes");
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

        // Дополнительные тесты (всего 8):
        run("A->B, B->C, C->A, D->E, E->F, F->D, A->D", true)
                .include("ABC\nDEF");
        run("A->B, B->A, C->D, D->C, B->C", true)
                .include("AB\nCD");
        run("A->B, B->C, C->D, D->E, E->C", true)
                .include("A\nB\nCDE");
        run("A->C, A->B, B->C, C->D, D->E, E->C, D->F", true)
                .include("A\nB\nCDE\nF");
        run("X->Y, Y->Z, Z->X, A->B, B->C, C->A, X->A", true)
                .include("XYZ\nABC");
        run("A->B, B->C, C->A, D->E, E->F, F->D, G->H, H->I, I->G, A->D, D->G", true)
                .include("ABC\nDEF\nGHI");
    }
}