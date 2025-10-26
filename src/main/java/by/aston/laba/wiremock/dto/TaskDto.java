package by.aston.laba.wiremock.dto;

import by.aston.laba.wiremock.enums.Status;

import java.time.LocalDate;

public record TaskDto(
        String number,
        String title,
        String assignee,
        LocalDate creationDate,
        Status status
) {
}
