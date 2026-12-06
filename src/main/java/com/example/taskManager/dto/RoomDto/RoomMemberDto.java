package com.example.taskManager.dto.RoomDto;

public record RoomMemberDto(
        Long userId,
        String name,
        Boolean owner,
        Long totalDurationSeconds
) {}
