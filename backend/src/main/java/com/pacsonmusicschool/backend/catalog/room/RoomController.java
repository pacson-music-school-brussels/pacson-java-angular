package com.pacsonmusicschool.backend.catalog.room;

import org.mapstruct.Mapping;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/room")
public class RoomController {
    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }


// CREATE
    @PostMapping()
    public ResponseEntity<Room> createRoom(@RequestParam String name) {
        Room newRoom = service.createRoom(name);
        return ResponseEntity.ok().body(newRoom);
    }
}
