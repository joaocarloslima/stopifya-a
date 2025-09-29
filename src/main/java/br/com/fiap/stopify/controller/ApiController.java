package br.com.fiap.stopify.controller;

import br.com.fiap.stopify.model.Player;
import br.com.fiap.stopify.model.Room;
import br.com.fiap.stopify.service.ApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Set;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ApiController {

    private final ApiService apiService;

    public record RoomRequest(String playerName){};
    public record RoomResponse(String code, Set<Player> players, UUID playerId){};
    public record RoomLeaveRequest(UUID playerId){};

    @PostMapping("/room")
    public RoomResponse createRoom(@RequestBody RoomRequest request){
        return apiService.createRoom(request.playerName);
    }

    @GetMapping("/room/{code}")
    public Room getRoom(@PathVariable String code){
        return apiService.getRoom(code);
    }

    @PostMapping("/room/{code}/join")
    public RoomResponse joinRoom(@PathVariable String code, @RequestBody RoomRequest request){
        return apiService.joinRoom(code, request.playerName);
    }

    @GetMapping("/stream/room/{code}")
    public SseEmitter getEmitter(@PathVariable String code){
        return apiService.getEmitter(code);
    }

    @PostMapping("/room/{code}/leave")
    public void leaveRoom(@PathVariable String code, @RequestBody RoomLeaveRequest request){
        System.out.println("Player " + request.playerId + " is leaving room " + code);
        apiService.leaveRoom(code, request.playerId);
    }

}
