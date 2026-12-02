package com.example.taskManager.controller;

import com.example.taskManager.dto.RoomDto.RoomRequestDto;
import com.example.taskManager.dto.RoomDto.RoomResponseDto;
import com.example.taskManager.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoomController {

    private final RoomService roomService;

    @Autowired
    public RoomController(RoomService roomService) {

        this.roomService = roomService;
    }

    @PostMapping("/rooms")
    public ResponseEntity<RoomResponseDto> createRoom(
            Authentication authentication,
            @RequestBody @Valid RoomRequestDto roomDto
    ){
        String email = authentication.getName();
        return ResponseEntity.status(201).body(roomService.createRoom(email, roomDto));
    }

}
