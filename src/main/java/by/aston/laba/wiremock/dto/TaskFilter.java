package by.aston.laba.wiremock.dto;

import by.aston.laba.wiremock.enums.Status;

public record TaskFilter(
        String name,
        Status status
) {
}
