package br.com.roomflow.salas_ms.dto;

import br.com.roomflow.salas_ms.model.Sala;

public record SalaDto(Long id, String nome, Integer capacidade, Boolean ativa) {
    public SalaDto(Sala sala) {this(sala.getId(), sala.getNome(), sala.getCapacidade(), sala.isAtiva());}
}