package com.example.LLD.FlipkartLLD.GymFitness.entity;

public class TimeRange {
    private final int start;
    private final int end;

    public TimeRange(String range) {
        String[] parts = range.split("-");
        this.start = parseHour(parts[0]);
        this.end = parseHour(parts[1]);
    }

    /**
     * Parses a time token into a 24-hour integer.
     * Supports plain integers ("6", "18") and AM/PM ("6AM", "9PM", "12AM", "12PM").
     */
    private static int parseHour(String token) {
        token = token.trim().toUpperCase();
        if (token.endsWith("AM")) {
            return Integer.parseInt(token.replace("AM", ""));
        } else if (token.endsWith("PM")) {
            return Integer.parseInt(token.replace("PM", "")) + 12;
        } else {
            return Integer.parseInt(token);
        }
    }

    public boolean contains(int slotStart, int slotEnd) {
        return slotStart >= start && slotEnd <= end;
    }
}
