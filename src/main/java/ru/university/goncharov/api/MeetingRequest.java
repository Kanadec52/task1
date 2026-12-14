package ru.university.goncharov.api;

import java.time.LocalDate;
import java.time.LocalTime;

public record MeetingRequest(
        LocalDate date,
        String description,
        String interlocutor,
        LocalTime startTime
) {
}
