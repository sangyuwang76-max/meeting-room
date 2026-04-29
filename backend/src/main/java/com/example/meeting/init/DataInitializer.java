package com.example.meeting.init;

import com.example.meeting.entity.Room;
import com.example.meeting.entity.User;
import com.example.meeting.repo.RoomRepository;
import com.example.meeting.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final RoomRepository roomRepo;
    private final PasswordEncoder encoder;

    public DataInitializer(UserRepository userRepo, RoomRepository roomRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.roomRepo = roomRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (userRepo.count() == 0) {
            userRepo.saveAll(List.of(
                    user("admin", "管理员"),
                    user("alice", "Alice")
            ));
        }
        if (roomRepo.count() == 0) {
            roomRepo.saveAll(List.of(
                    room("阳光会议室", "1F-101", 10, "适合小型讨论，配备投影仪"),
                    room("远见会议室", "2F-201", 20, "中型会议室，配备视频会议设备"),
                    room("星辰大会议室", "3F-301", 50, "大型会议室，可容纳全员会议"),
                    room("禅意书房", "2F-208", 6, "安静的小空间，适合 1on1")
            ));
        }
    }

    private User user(String username, String displayName) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(encoder.encode("123456"));
        u.setDisplayName(displayName);
        return u;
    }

    private Room room(String name, String location, int capacity, String desc) {
        Room r = new Room();
        r.setName(name);
        r.setLocation(location);
        r.setCapacity(capacity);
        r.setDescription(desc);
        return r;
    }
}
