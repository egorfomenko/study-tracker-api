package com.example.taskManager.controller;

import com.example.taskManager.dto.RoomDto.RoomMemberDto;
import com.example.taskManager.dto.RoomDto.RoomRequestDto;
import com.example.taskManager.dto.RoomDto.RoomResponseDto;
import com.example.taskManager.model.Room;
import com.example.taskManager.repository.RoomRepository;
import com.example.taskManager.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
public class RoomController {
    private final RoomService roomService;

    @Autowired
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public ResponseEntity<List<RoomResponseDto>> getAllRooms(
            Authentication authentication
    ){
        String email = authentication.getName();
        return ResponseEntity.status(200).body(roomService.getAllRooms(email));
    }

    @GetMapping("/search")
    public List<RoomResponseDto> searchRooms(
            @RequestParam("name") String name,
            Authentication authentication
    ) {
        return roomService.searchRooms(name, authentication.getName());
    }

    @PostMapping
    public ResponseEntity<RoomResponseDto> createRoom(
            Authentication authentication,
            @RequestBody @Valid RoomRequestDto roomDto
    ){
        String email = authentication.getName();
        return ResponseEntity.status(201).body(roomService.createRoom(email, roomDto));
    }

    @GetMapping("/{roomId}/members")
    public List<RoomMemberDto> getRoomMembers(
            @PathVariable("roomId") Long roomId,
            Authentication authentication
    ) {
        return roomService.getRoomMembers(roomId, authentication.getName());
    }

    @PostMapping("/{roomId}/members")
    public ResponseEntity<RoomResponseDto> enterToTheRoom(
            @PathVariable("roomId") Long roomId,
            Authentication authentication
    ){
        String email = authentication.getName();
        return ResponseEntity.status(201).body(roomService.enterToTheRoom(email, roomId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<RoomResponseDto> deleteRoom(
            @PathVariable Long id,
            Authentication authentication
    ){
        String email = authentication.getName();
        return ResponseEntity.status(200).body(roomService.deleteRoom(id, email));
    }

    @DeleteMapping("/{roomId}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveTheRoom(
            @PathVariable Long roomId,
            Authentication authentication
    ){
        String email = authentication.getName();
        roomService.leaveTheRoom(roomId, email);
    }

}
