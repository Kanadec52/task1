package ru.university.goncharov.api;
import java.time.LocalDate;
import java.time.LocalTime;

public record BirthdayRequest(
        LocalDate date,
        String description,
        String name,
        LocalTime timeBirth,
        String gift
)  {}
