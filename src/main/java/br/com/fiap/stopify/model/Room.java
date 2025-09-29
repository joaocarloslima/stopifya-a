package br.com.fiap.stopify.model;

import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class Room {

    private String code;
    private Set<Player> players = new HashSet<>();

    public Room(String code, Player player) {
        this.code = code;
        addPlayer(player);
    }

    public void addPlayer(Player player) {
        this.players.add(player);
    }

    public void removePlayer(Player player) {
        this.players.remove(player);
    }
}
