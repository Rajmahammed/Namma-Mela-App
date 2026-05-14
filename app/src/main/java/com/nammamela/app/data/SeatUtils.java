package com.nammamela.app.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public final class SeatUtils {
    private SeatUtils() {
    }

    public static String toSeatText(Set<String> seats) {
        if (seats == null || seats.isEmpty()) {
            return "";
        }
        return seats.stream().sorted().collect(Collectors.joining("|"));
    }

    public static Set<String> toSeatSet(String seatText) {
        if (seatText == null || seatText.trim().isEmpty()) {
            return Collections.emptySet();
        }
        return Arrays.stream(seatText.split("\\|"))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}