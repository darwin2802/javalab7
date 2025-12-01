package task_1_2;

import java.util.stream.LongStream;

public class Factorial {


    public static long factorial(long i) {
        // implement function body in order all test to complete successfully
        if (i < 0) {
            throw new IllegalArgumentException("Факторіал не визначений для від'ємних чисел.");
        }
        if (i == 0) {
            return 1;
        }
        // Використовуємо LongStream для нерекурсивного обчислення факторіалу
        return LongStream.rangeClosed(1, i)
                .reduce(1, (a, b) -> a * b);
    }
}
