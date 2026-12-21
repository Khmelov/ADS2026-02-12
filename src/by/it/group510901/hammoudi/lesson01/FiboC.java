package by.it.group510901.hammoudi.lesson01;

/*
 * Даны целые числа 1<=n<=1E18 и 2<=m<=1E5,
 * необходимо найти остаток от деления n-го числа Фибоначчи на m
 * время расчета должно быть не более 2 секунд
 */

public class FiboC {

    private long startTime = System.currentTimeMillis();

    public static void main(String[] args) {
        FiboC fibo = new FiboC();
        int n = 55555;
        int m = 1000;
        System.out.printf("fasterC(%d)=%d \n\t time=%d \n\n", n, fibo.fasterC(n, m), fibo.time());
    }

    private long time() {
        return System.currentTimeMillis() - startTime;
    }

    long fasterC(long n, int m) {
        if (m == 1) return 0;

        long prev = 0, curr = 1;
        long period = 0;
        for (int i = 0; i < 6 * m; i++) {
            long next = (prev + curr) % m;
            prev = curr;
            curr = next;
            if (prev == 0 && curr == 1) {
                period = i + 1;
                break;
            }
        }

        long r = n % period; //сводит n
        if (r == 0) return 0;
        long a = 0, b = 1;
        for (long i = 2; i <= r; i++) {
            long c = (a + b) % m;
            a = b;
            b = c;
        }
        return b;

    }


}

