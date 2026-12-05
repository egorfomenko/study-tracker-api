package com.example.taskManager.service;

import com.example.taskManager.dto.RoomDto.RoomRequestDto;
import com.example.taskManager.dto.RoomDto.RoomResponseDto;
import com.example.taskManager.exception.ConflictExсeption;
import com.example.taskManager.exception.RoomAccessDeniedException;
import com.example.taskManager.exception.RoomNotFoundException;
import com.example.taskManager.exception.UserNotFoundException;
import com.example.taskManager.model.Room;
import com.example.taskManager.model.User;
import com.example.taskManager.repository.RoomRepository;
import com.example.taskManager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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



    @Transactional
    public RoomResponseDto deleteRoom(Long id, String email) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException("Комната не найдена"));
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));


        if(!room.getOwner().getId().equals(user.getId())){
            throw new RoomAccessDeniedException("Комната не принадлежит этому пользователю");
        }
        roomRepository.delete(room);
        return toResponse(room);
    }


    public List<RoomResponseDto> getAllRooms(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        List<Room> list = roomRepository.findAllByMembers_Id(user.getId());
        List<RoomResponseDto> listOfReponse = list.stream().map(this::toResponse).toList();

        return listOfReponse;
    }

    @Transactional
    public RoomResponseDto enterToTheRoom(String email, Long roomId){
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException("Комната не найдена"));
        boolean alreadyMember = room.getMembers().stream()
                .anyMatch(member -> member.getId().equals(user.getId()));
        if(alreadyMember){
            throw new ConflictExсeption("Пользователь уже добавлен");
        }

        room.addMember(user);

        return toResponse(room);
    }



    private RoomResponseDto toResponse(Room entity){
        return new RoomResponseDto(entity.getId(),entity.getName());
    }

}
