package com.example.taskManager.dto.RoomDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoomRequestDto(
        @NotBlank @Size(min = 0, max = 255) String name
) {
}
