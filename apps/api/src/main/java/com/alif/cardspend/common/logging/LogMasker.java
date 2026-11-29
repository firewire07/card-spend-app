package com.alif.cardspend.common.logging;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LogMasker {

    // 13 to 19 digits, optionally split by single spaces or dashes: the shape of a card number.
    // Not touching a dash on either side, so all-digit UUID segments are left alone.
    private static final Pattern CARD_NUMBER = Pattern.compile("(?<![\\d-])\\d(?:[ -]?\\d){12,18}(?![\\d-])");

    private LogMasker() {}

    public static String mask(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher matcher = CARD_NUMBER.matcher(text);
        StringBuilder masked = new StringBuilder();
        while (matcher.find()) {
            String digits = matcher.group().replaceAll("[ -]", "");
            matcher.appendReplacement(masked, "****" + digits.substring(digits.length() - 4));
        }
        matcher.appendTail(masked);
        return masked.toString();
    }
}
