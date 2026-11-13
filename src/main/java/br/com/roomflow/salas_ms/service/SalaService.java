package br.com.roomflow.salas_ms.service;

import br.com.roomflow.salas_ms.dto.AtualizacaoSalaDto;
import br.com.roomflow.salas_ms.dto.CadastroSalaDto;
import br.com.roomflow.salas_ms.dto.SalaDto;
import br.com.roomflow.salas_ms.exception.ConflitoException;
import br.com.roomflow.salas_ms.exception.RecursoNaoEncontradoException;
import br.com.roomflow.salas_ms.model.Sala;
import br.com.roomflow.salas_ms.repository.SalaRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class SalaService {
    private final SalaRepository salaRepository;

    @Transactional(readOnly = true)
    public List<SalaDto> buscarSalasAtivas() {
        return salaRepository.findAllByAtivaTrue(Sort.by(Sort.Direction.ASC, "nome"))
                .stream()
                .map(SalaDto::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalaDto buscarSalaPorId(Long id) {
        return salaRepository.findById(id)
                .map(SalaDto::new)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada"));
    }

    public Long cadastrarSala(CadastroSalaDto dto) {
        boolean jaCadastrado = salaRepository.existsByNome(dto.nome());
        if (jaCadastrado) {
            throw new ConflitoException("Nome de sala já existente!");
        }
        Sala sala = salaRepository.save(new Sala(dto.nome(), dto.capacidade()));
        return sala.getId();
    }

    public void atualizarSala(Long id, AtualizacaoSalaDto dto) {
        Sala sala = verificarExistenciaSalaPorId(id);
        boolean nomeDeSalaEmUso = salaRepository.existsByNomeAndIdNot(dto.nome(), id);
        if (nomeDeSalaEmUso) {
            throw new ConflitoException("Nome de sala já existente!");
        }
        sala.atualizarDados(dto.nome(), dto.capacidade());
    }

    public void ativarSala(Long id) {
        Sala sala = verificarExistenciaSalaPorId(id);
        sala.ativarSala();
    }

    public void desativarSala(Long id) {
        Sala sala = verificarExistenciaSalaPorId(id);
        sala.desativarSala();
    }

    private Sala verificarExistenciaSalaPorId(Long id) {
        return salaRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada"));
    }
}