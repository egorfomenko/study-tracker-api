package com.example.taskManager.service;

import com.example.taskManager.dto.RoomDto.RoomRequestDto;
import com.example.taskManager.dto.RoomDto.RoomResponseDto;
import com.example.taskManager.exception.UserNotFoundException;
import com.example.taskManager.model.Room;
import com.example.taskManager.model.User;
import com.example.taskManager.repository.RoomRepository;
import com.example.taskManager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;

    @Autowired
    public RoomService(UserRepository userRepository, RoomRepository roomRepository) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public RoomResponseDto createRoom(String email, RoomRequestDto roomDto) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
        String name = roomDto.name();
        Room room = new Room(name, user);

        return toResponse(roomRepository.save(room));
    }

    private RoomResponseDto toResponse(Room entity){
        return new RoomResponseDto(entity.getId(),entity.getName());
    }
}
