package com.example.taskManager.dto.TagDto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record TagUpdateRequestDto(
        @NotBlank String name,
        String colorHex,
        @Min(0) @Max(1440) Integer dailyGoalMinutes
) {
}
