package br.com.roomflow.salas_ms.controller;

import br.com.roomflow.salas_ms.dto.AtualizacaoSalaDto;
import br.com.roomflow.salas_ms.dto.CadastroSalaDto;
import br.com.roomflow.salas_ms.dto.SalaDto;
import br.com.roomflow.salas_ms.service.SalaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/salas")
@RequiredArgsConstructor
public class SalaController {
    private final SalaService service;

    @GetMapping
    public ResponseEntity<List<SalaDto>> listarTodasSalasAtivas() {
        List<SalaDto> salas = service.buscarSalasAtivas();
        return ResponseEntity.ok().body(salas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalaDto> buscarSalaPorId(@PathVariable Long id) {
        return ResponseEntity.ok().body(service.buscarSalaPorId(id));
    }

    @PostMapping
    public ResponseEntity<Void> cadastrarSala(@RequestBody @Valid CadastroSalaDto dto, UriComponentsBuilder uriBuilder) {
        Long id = service.cadastrarSala(dto);
        URI location = uriBuilder.path("/api/v1/salas/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> atualizarSala(@PathVariable Long id, @RequestBody @Valid AtualizacaoSalaDto dto){
        service.atualizarSala(id, dto);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/ativar/{id}")
    public ResponseEntity<Void> ativarSala(@PathVariable Long id){
        service.ativarSala(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/desativar/{id}")
    public ResponseEntity<Void> desativarSala(@PathVariable Long id){
        service.desativarSala(id);
        return ResponseEntity.ok().build();
    }
}