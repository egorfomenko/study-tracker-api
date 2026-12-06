package com.example.taskManager.service;

import com.example.taskManager.dto.RoomDto.RoomMemberDto;
import com.example.taskManager.dto.RoomDto.RoomRequestDto;
import com.example.taskManager.dto.RoomDto.RoomResponseDto;
import com.example.taskManager.enums.SessionStatus;
import com.example.taskManager.exception.*;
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
            throw new RoomAccessDeniedException("Только владелец может удалить комнату");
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
    public List<RoomResponseDto> searchRooms(String name, String email) {
        String nameStrip = name.strip();
        if(nameStrip.isBlank()){
            throw new InvalidRequestException("Передана некорректная строка");
        }
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));


        List<Room> list = roomRepository.searchAvailableRooms(nameStrip, user);
        List<RoomResponseDto> responseList = list.stream().map(this::toResponse).toList();

        return responseList;
    }


    @Transactional
    public void leaveTheRoom(Long roomId, String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException("Комната не найдена"));

        if(user.getId().equals(room.getOwner().getId())){
            throw new ConflictExсeption("Владельцу нельзя выйти из комнаты");
        }

        room.removeMember(user);

    }

    @Transactional(readOnly = true)
    public List<RoomMemberDto> getRoomMembers(Long roomId, String email) {
        User viewer = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        List<RoomMemberDto> members = roomRepository.findMemberStats(roomId, viewer, SessionStatus.COMPLETED);
        if (members.isEmpty()) {
            if (!roomRepository.existsById(roomId)) {
                throw new RoomNotFoundException("Комната не найдена");
            }
            throw new RoomAccessDeniedException("Список участников доступен только участникам комнаты");
        }
        return members;
    }

    private RoomResponseDto toResponse(Room entity){
        return new RoomResponseDto(entity.getId(),entity.getName());
    }

}
