package com.revpay.util;


import java.util.UUID;

public class IdGeneratorUtil {

    public static Long generateLongId() {
        return Math.abs(UUID.randomUUID().getMostSignificantBits());
    }
}
