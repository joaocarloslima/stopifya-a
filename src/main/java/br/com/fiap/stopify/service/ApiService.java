package br.com.fiap.stopify.service;

import br.com.fiap.stopify.controller.ApiController;
import br.com.fiap.stopify.model.Player;
import br.com.fiap.stopify.model.Room;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ApiService {

    private List<Room> rooms = new ArrayList<>();
    private Map<String, List<SseEmitter>> emitters = new ConcurrentHashMap<>(); //thread-safe

    public ApiController.RoomResponse createRoom(String playerName) {
        var player = new Player(playerName);
        var room = new Room(generateRoomCode(), player);
        rooms.add(room);
        return new ApiController.RoomResponse(room.getCode(), room.getPlayers(), player.getId());
    }

    public Room getRoom(String code) {
        return findRoomByCode(code);
    }

    public ApiController.RoomResponse joinRoom(String code, String playerName) {
        var room = findRoomByCode(code);
        var player = new Player(playerName);
        room.addPlayer(player);
        sendSseEvent("player.joined", player, code);
        return new ApiController.RoomResponse(room.getCode(), room.getPlayers(), player.getId());
    }

    private void sendSseEvent(String eventName, Player player, String code) {
        var emittersList = emitters.get(code);
        if (emittersList == null) return;
        for(var emitter: emittersList){
            try {
                emitter.send(SseEmitter.event()
                        .name(eventName)
                        .data(player)); //payload
            } catch (IOException e) {
                removeEmitter(code, emitter);
            }
        }
    }

    private Room findRoomByCode(String code){
        return rooms.stream()
                .filter(room -> room.getCode().equals(code))
                .findFirst()
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found")
                );
    }

    private String generateRoomCode() {
        return UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    public SseEmitter getEmitter(String code) {
        var emitter = new SseEmitter(0L);
        emitter.onError( (e) -> removeEmitter(code, emitter));
        emitter.onTimeout(() -> removeEmitter(code, emitter));
        //adicionando o emmiter na lista de emitters da sala
        emitters.computeIfAbsent(code, key -> new CopyOnWriteArrayList<>()).add(emitter);
        return emitter;
    }

    private void removeEmitter(String code, SseEmitter emitter) {
        var emittersList = emitters.get(code);
        if (emittersList != null) {
            emittersList.remove(emitter);
            if (emittersList.isEmpty()) {
                emitters.remove(code);
            }
        }
    }

    public void leaveRoom(String code, UUID playerId) {
        var room = findRoomByCode(code);
        System.out.println("Player " + playerId + " leaving room " + code);
        var player = room.getPlayers().stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst()
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found")
                );
        room.removePlayer(player);
        sendSseEvent("player.left", player, code);
    }
}
