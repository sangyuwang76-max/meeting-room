package com.example.meeting.web;

import com.example.meeting.entity.Booking;
import com.example.meeting.repo.BookingRepository;
import com.example.meeting.repo.RoomRepository;
import com.example.meeting.repo.UserRepository;
import com.example.meeting.security.AuthUser;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingRepository bookingRepo;
    private final RoomRepository roomRepo;
    private final UserRepository userRepo;

    public BookingController(BookingRepository bookingRepo, RoomRepository roomRepo, UserRepository userRepo) {
        this.bookingRepo = bookingRepo;
        this.roomRepo = roomRepo;
        this.userRepo = userRepo;
    }

    @Data
    public static class CreateBookingRequest {
        private Long roomId;
        private String title;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
    }

    /** 查询某会议室某天的所有预定（用于前端时间段展示） */
    @GetMapping
    public ApiResponse<List<Booking>> listByRoomAndDate(
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return ApiResponse.ok(bookingRepo.findOverlapping(roomId, start, end));
    }

    @GetMapping("/mine")
    public ApiResponse<List<Map<String, Object>>> mine(@AuthenticationPrincipal AuthUser user) {
        if (user == null) throw new IllegalArgumentException("请先登录");
        List<Booking> list = bookingRepo.findByUserIdOrderByStartTimeDesc(user.id());
        List<Map<String, Object>> result = list.stream().map(b -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", b.getId());
            m.put("roomId", b.getRoomId());
            m.put("roomName", roomRepo.findById(b.getRoomId()).map(r -> r.getName()).orElse("已删除"));
            m.put("title", b.getTitle());
            m.put("startTime", b.getStartTime());
            m.put("endTime", b.getEndTime());
            return m;
        }).toList();
        return ApiResponse.ok(result);
    }

    @PostMapping
    public ApiResponse<Booking> create(@AuthenticationPrincipal AuthUser user,
                                       @RequestBody CreateBookingRequest req) {
        if (user == null) throw new IllegalArgumentException("请先登录");
        if (req.getRoomId() == null || req.getStartTime() == null || req.getEndTime() == null) {
            throw new IllegalArgumentException("参数不完整");
        }
        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }
        if (req.getStartTime().isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new IllegalArgumentException("不能预定过去的时间");
        }
        roomRepo.findById(req.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("会议室不存在"));

        List<Booking> conflicts = bookingRepo.findOverlapping(req.getRoomId(), req.getStartTime(), req.getEndTime());
        if (!conflicts.isEmpty()) {
            throw new IllegalArgumentException("该时间段已被预定，请选择其他时段");
        }

        Booking b = new Booking();
        b.setRoomId(req.getRoomId());
        b.setUserId(user.id());
        b.setTitle(req.getTitle() == null ? "会议" : req.getTitle());
        b.setStartTime(req.getStartTime());
        b.setEndTime(req.getEndTime());
        return ApiResponse.ok(bookingRepo.save(b));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> cancel(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        if (user == null) throw new IllegalArgumentException("请先登录");
        Booking b = bookingRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("预定不存在"));
        if (!b.getUserId().equals(user.id())) {
            throw new IllegalArgumentException("无权取消他人预定");
        }
        bookingRepo.delete(b);
        return ApiResponse.ok("已取消");
    }
}
