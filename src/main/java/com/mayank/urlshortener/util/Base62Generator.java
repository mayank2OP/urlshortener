package com.mayank.urlshortener.util;

import java.security.SecureRandom;

public class Base62Generator {

    private static final String BASE62 =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final SecureRandom RANDOM =
            new SecureRandom();

    public static String generate(int length) {

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            sb.append(
                    BASE62.charAt(
                            RANDOM.nextInt(BASE62.length())
                    )
            );
        }

        return sb.toString();
    }
}