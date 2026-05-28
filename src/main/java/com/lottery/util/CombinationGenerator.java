package com.lottery.util;

import java.util.concurrent.ThreadLocalRandom;

public class CombinationGenerator {
    public static String generate() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i > 0) sb.append("-");
            sb.append(ThreadLocalRandom.current().nextInt(1, 50));
        }
        return sb.toString();
    }
}