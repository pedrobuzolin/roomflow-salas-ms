package br.com.roomflow.salas_ms.repository;

import br.com.roomflow.salas_ms.IntegrationTestBase;
import br.com.roomflow.salas_ms.model.Sala;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SalaRepositoryIT extends IntegrationTestBase {

    @Autowired
    private SalaRepository repository;

    @BeforeEach
    void limparSalas() {
        repository.deleteAll();
    }

    @DisplayName("Então deve executar com sucesso")
    @Nested
    class Sucesso {
        @DisplayName("Dado salas ativas e inativas, então a consulta devolve só as ativas, ordenadas por nome")
        @Test
        void listaSomenteAtivasOrdenadasPorNome() {
            repository.saveAndFlush(new Sala("Sala Verde", 10));
            repository.saveAndFlush(new Sala("Sala Azul", 20));
            Sala inativa = new Sala("Sala Amarela", 5);
            inativa.desativarSala();
            repository.saveAndFlush(inativa);

            List<Sala> ativas = repository.findAllByAtivaTrue(Sort.by(Sort.Direction.ASC, "nome"));

            assertEquals(List.of("Sala Azul", "Sala Verde"), ativas.stream().map(Sala::getNome).toList());
        }
        @DisplayName("Dado duas salas, então a checagem de nome em uso ignora a própria sala")
        @Test
        void existsByNomeAndIdNotIgnoraAPropriaSala() {
            Sala azul = repository.saveAndFlush(new Sala("Sala Azul", 20));
            Sala verde = repository.saveAndFlush(new Sala("Sala Verde", 10));

            assertFalse(repository.existsByNomeAndIdNot("Sala Azul", azul.getId()));
            assertTrue(repository.existsByNomeAndIdNot("Sala Azul", verde.getId()));
        }
    }

    @DisplayName("Então deve falhar")
    @Nested
    class Falha {
        @DisplayName("Dado um nome já usado, então o banco rejeita a segunda sala (constraint UNIQUE)")
        @Test
        void bancoRejeitaNomeDuplicado() {
            repository.saveAndFlush(new Sala("Sala Azul", 20));

            assertThrows(DataIntegrityViolationException.class,
                    () -> repository.saveAndFlush(new Sala("Sala Azul", 30)));
        }
    }
}