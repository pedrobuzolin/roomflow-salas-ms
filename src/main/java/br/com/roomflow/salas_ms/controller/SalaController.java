package br.com.roomflow.salas_ms.controller;

import br.com.roomflow.salas_ms.dto.AtualizacaoSalaDto;
import br.com.roomflow.salas_ms.dto.CadastroSalaDto;
import br.com.roomflow.salas_ms.dto.SalaDto;
import br.com.roomflow.salas_ms.service.SalaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Salas", description = "Consultas para qualquer usuário autenticado. Cadastro, edição, ativação e desativação só para ADMIN.")
public class SalaController {
    private final SalaService service;

    @GetMapping
    @Operation(summary = "Lista as salas ativas", description = "Ordenadas por nome, sem paginação. Qualquer usuário autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de salas ativas"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
    })
    public ResponseEntity<List<SalaDto>> listarTodasSalasAtivas() {
        List<SalaDto> salas = service.buscarSalasAtivas();
        return ResponseEntity.ok().body(salas);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma sala por id", description = "Devolve a sala ativa ou inativa. O campo ativa informa o estado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala encontrada"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado"),
            @ApiResponse(responseCode = "404", description = "Sala inexistente")
    })
    public ResponseEntity<SalaDto> buscarSalaPorId(@PathVariable Long id) {
        return ResponseEntity.ok().body(service.buscarSalaPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra uma sala", description = "Somente ADMIN. O nome é único. O id da nova sala vem no header Location.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Sala criada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado"),
            @ApiResponse(responseCode = "403", description = "O usuário não é ADMIN"),
            @ApiResponse(responseCode = "409", description = "Já existe uma sala com esse nome")
    })
    public ResponseEntity<Void> cadastrarSala(@RequestBody @Valid CadastroSalaDto dto,
                                              @Parameter(hidden = true) UriComponentsBuilder uriBuilder) {
        Long id = service.cadastrarSala(dto);
        URI location = uriBuilder.path("/api/v1/salas/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza nome e capacidade", description = "Somente ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado"),
            @ApiResponse(responseCode = "403", description = "O usuário não é ADMIN"),
            @ApiResponse(responseCode = "404", description = "Sala inexistente"),
            @ApiResponse(responseCode = "409", description = "Já existe outra sala com esse nome")
    })
    public ResponseEntity<Void> atualizarSala(@PathVariable Long id, @RequestBody @Valid AtualizacaoSalaDto dto){
        service.atualizarSala(id, dto);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/ativar/{id}")
    @Operation(summary = "Ativa uma sala", description = "Somente ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala ativada"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado"),
            @ApiResponse(responseCode = "403", description = "O usuário não é ADMIN"),
            @ApiResponse(responseCode = "404", description = "Sala inexistente")
    })
    public ResponseEntity<Void> ativarSala(@PathVariable Long id){
        service.ativarSala(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/desativar/{id}")
    @Operation(summary = "Desativa uma sala", description = "Somente ADMIN. A sala deixa de aparecer na lista e não aceita novas reservas. As reservas futuras dela ainda não são canceladas automaticamente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala desativada"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado"),
            @ApiResponse(responseCode = "403", description = "O usuário não é ADMIN"),
            @ApiResponse(responseCode = "404", description = "Sala inexistente")
    })
    public ResponseEntity<Void> desativarSala(@PathVariable Long id){
        service.desativarSala(id);
        return ResponseEntity.ok().build();
    }
}