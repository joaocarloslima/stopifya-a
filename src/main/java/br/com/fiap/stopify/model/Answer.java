package br.com.fiap.stopify.model;

import java.util.Map;

public record Answer(
    String roomCode,
    String letter,
    Player player,
    Map<Category, String> answers

) { }
