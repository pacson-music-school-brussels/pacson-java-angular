package com.pacsonmusicschool.backend.catalog.room;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.utilities.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {

    private final RoomRepository repo;

    public RoomService(RoomRepository repo){
        this.repo = repo;
    }

    // GET
    public Room findRoomById(Long id){
        return repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Room not found: " + id));
    }

    // CREATE
    public Room createRoom(String name) {
        Room room = new Room( StringUtils.capitalize(name));
        return repo.save(room);
    }

}
