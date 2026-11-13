package br.com.roomflow.salas_ms.repository;

import br.com.roomflow.salas_ms.model.Sala;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalaRepository extends JpaRepository<Sala, Long> {
    List<Sala> findAllByAtivaTrue(Sort sort);

    boolean existsByNome(String nome);

    boolean existsByNomeAndIdNot(String nome, Long id);
}