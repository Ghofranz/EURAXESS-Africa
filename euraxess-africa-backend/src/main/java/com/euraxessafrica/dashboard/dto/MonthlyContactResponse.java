package com.euraxessafrica.dashboard.dto;

public record MonthlyContactResponse(
        String month,
        long count
) {
}
