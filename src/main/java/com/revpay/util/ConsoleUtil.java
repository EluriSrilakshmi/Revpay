package com.revpay.util;

import java.util.Scanner;

public class ConsoleUtil {

    private static final Scanner scanner = new Scanner(System.in);

    public static String readString(String msg) {
        System.out.print(msg);
        return scanner.nextLine();
    }

    public static Long readLong(String msg) {
        System.out.print(msg);
        return Long.parseLong(scanner.nextLine());
    }

    public static double readDouble(String msg) {
        System.out.print(msg);
        return Double.parseDouble(scanner.nextLine());
    }

    public static int readInt(String msg) {
        System.out.print(msg);
        return Integer.parseInt(scanner.nextLine());
    }

    public static void printSuccess(String msg) {
        System.out.println("[SUCCESS] " + msg);
    }

    public static void printError(String msg) {
        System.err.println("[ERROR] " + msg);
    }

    public static void printInfo(String msg) {
        System.out.println("[INFO] " + msg);
    }

    // Generic print without any prefix
    public static void print(String msg) {
        System.out.println(msg);
    }
}
