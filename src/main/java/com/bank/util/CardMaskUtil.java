package com.bank.util;

public class CardMaskUtil {

    public static String maskCardNumber(String cardNumber) {

        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }

        String lastFour = cardNumber.substring(cardNumber.length() - 4);

        return "**** **** **** " + lastFour;
    }
}
