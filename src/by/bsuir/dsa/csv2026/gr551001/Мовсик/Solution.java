package by.bsuir.dsa.csv2026.gr551001.Мовсик;

import java.io.BufferedInputStream;
import java.util.Scanner;

public class Solution {
    public static void main(String[] args) {
        Scanner input = new Scanner(new BufferedInputStream(System.in));
        int n = input.nextInt();
        int xor = 0;

        for (int i = 0; i < n; i++) {
            xor ^= grundy(input.nextLong());
        }

        System.out.println(xor == 0 ? "Bob" : "Alice");
    }

    private static int grundy(long x) {
        if (x <= 4) {
            return switch ((int) x) {
                case 1, 3 -> 1;
                case 4 -> 2;
                default -> 0;
            };
        }

        if (x % 2 != 0) {
            return 0;
        }

        return grundy(x / 2) == 1 ? 2 : 1;
    }
}