package com.example.meeting.web;

import com.example.meeting.entity.Room;
import com.example.meeting.repo.RoomRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomRepository roomRepo;

    public RoomController(RoomRepository roomRepo) {
        this.roomRepo = roomRepo;
    }

    @GetMapping
    public ApiResponse<List<Room>> list() {
        return ApiResponse.ok(roomRepo.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Room> get(@PathVariable Long id) {
        return ApiResponse.ok(roomRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("会议室不存在")));
    }
}
