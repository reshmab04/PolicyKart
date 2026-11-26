package com.secureinsure.utils;

import java.util.Random;

public class TestDataUtils {

    private static final Random random = new Random();

    public static String randomEmail() {
        return "test" + System.currentTimeMillis() % 100000 + "@example.com";
    }

    public static String randomPhone() {
        return "98" + String.format("%08d", random.nextInt(100000000));
    }

    public static String randomName() {
        String[] names = {"Arjun", "Priya", "Rahul", "Sneha", "Vikram", "Anita", "Suresh", "Deepa"};
        return names[random.nextInt(names.length)];
    }

    public static String randomLastName() {
        String[] names = {"Sharma", "Patel", "Kumar", "Singh", "Reddy", "Nair", "Joshi", "Gupta"};
        return names[random.nextInt(names.length)];
    }
}
