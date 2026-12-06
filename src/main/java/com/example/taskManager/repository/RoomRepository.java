package com.example.taskManager.repository;

import com.example.taskManager.dto.RoomDto.RoomMemberDto;
import com.example.taskManager.enums.SessionStatus;
import com.example.taskManager.model.Room;
import com.example.taskManager.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findAllByMembers_Id(Long userId);

    @Query("""
            select new com.example.taskManager.dto.RoomDto.RoomMemberDto(
                participant.id,
                participant.name,
                case when participant.id = room.owner.id then true else false end,
                coalesce(sum(study.durationSeconds), 0L)
            )
            from Room room
            join room.members participant
            left join StudySession study on study.user = participant and study.status = :status
            where room.id = :roomId and :viewer member of room.members
            group by participant.id, participant.name, room.owner.id
            order by coalesce(sum(study.durationSeconds), 0L) desc, participant.id
            """)
    List<RoomMemberDto> findMemberStats(
            @Param("roomId") Long roomId,
            @Param("viewer") User viewer,
            @Param("status") SessionStatus status
    );

    @Query("""
    select room
    from Room room
    where locate(lower(:name), lower(room.name)) > 0
      and :user not member of room.members
    """)
    List<Room> searchAvailableRooms(
            @Param("name") String name,
            @Param("user") User user
    );
}
