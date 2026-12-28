package by.bsuir.dsa.csv2026.gr510901.Майзер;

import java.io.*;
import java.util.*;

public class Solution {
    static int n;
    static long[] t, s;

    // Симуляция буфера при скорости выгрузки r.
    // Возвращает максимальное заполнение буфера за всё время.
    static long peak(long r) {
        long level = 0, max = 0;
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                long dt = t[i] - t[i - 1];
                if (dt > 0 && level > 0) {
                    // r * dt может переполнить long, поэтому сначала проверяем,
                    // успевает ли буфер опустеть целиком: r * dt >= level
                    if (r > 0 && dt >= (level + r - 1) / r) {
                        level = 0;
                    } else {
                        level -= r * dt; // здесь r * dt < level, переполнения нет
                    }
                }
            }
            level += s[i];
            max = Math.max(max, level);
        }
        return max;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(in.readLine());
        n = Integer.parseInt(st.nextToken());
        long b = Long.parseLong(st.nextToken());
        long r0 = Long.parseLong(st.nextToken());
        t = new long[n];
        s = new long[n];
        long total = 0;
        for (int i = 0; i < n; i++) {
            st = new StringTokenizer(in.readLine());
            t[i] = Long.parseLong(st.nextToken());
            s[i] = Long.parseLong(st.nextToken());
            total += s[i];
        }

        // Вопрос 1: минимальная скорость r, при которой peak(r) <= b.
        // При r = total любой промежуток dt >= 1 опустошает буфер целиком,
        // поэтому если не подходит total, не подходит никакая скорость.
        long answer1;
        if (peak(total) > b) {
            answer1 = -1;
        } else {
            long lo = 0, hi = total;
            while (lo < hi) {
                long mid = lo + (hi - lo) / 2;
                if (peak(mid) <= b) hi = mid;
                else lo = mid + 1;
            }
            answer1 = lo;
        }

        // Вопрос 2: минимальный буфер для текущего канала r0 — это пик заполнения.
        long answer2 = peak(r0);

        System.out.println(answer1);
        System.out.println(answer2);
    }
}