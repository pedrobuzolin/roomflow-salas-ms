package br.com.roomflow.salas_ms.model;

import br.com.roomflow.salas_ms.exception.ValidacaoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.util.ReflectionTestUtils.setField;

class SalaTest {

    @DisplayName("Quando criar uma sala")
    @Nested
    class CriarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Dado uma sala com dados validos")
            @Test
            void dadosValidos() {
                Sala sala = criarSala();

                assertEquals("Sala Azul", sala.getNome());
                assertEquals(20, sala.getCapacidade());
                assertTrue(sala.isAtiva());
            }
        }

        @DisplayName("Então deve lançar exceção")
        @Nested
        class Falha {
            @DisplayName("Dado uma sala com nome em branco")
            @Test
            void nomeEmBranco() {
                assertThrows(ValidacaoException.class, () -> new Sala("", 20));
            }

            @DisplayName("Dado uma sala com capacidade nula")
            @Test
            void capacidadeNula() {
                assertThrows(ValidacaoException.class, () -> new Sala("Sala Azul", null));
            }

            @DisplayName("Dado uma sala com capacidade igual a zero")
            @Test
            void capacidadeIgualZero() {
                assertThrows(ValidacaoException.class, () -> new Sala("Sala Azul", 0));
            }

            @DisplayName("Dado uma sala com capacidade negativa")
            @Test
            void capacidadeNegativa() {
                assertThrows(ValidacaoException.class, () -> new Sala("Sala Azul", -5));
            }

            @DisplayName("Dado uma sala com nome null")
            @Test
            void nomeNull() {
                assertThrows(ValidacaoException.class, () -> new Sala(null, 20));
            }
        }
    }

    @DisplayName("Quando atualizar uma sala")
    @Nested
    class AtualizarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Dado uma sala com dados válidos")
            @Test
            void dadosValidos() {
                Sala sala = criarSala();

                sala.atualizarDados("Sala Verde", 30);

                assertEquals("Sala Verde", sala.getNome());
                assertEquals(30, sala.getCapacidade());
            }
        }

        @DisplayName("Então deve lançar exceção")
        @Nested
        class Falha {

            @DisplayName("Dado uma sala com nome em branco")
            @Test
            void nomeEmBranco() {
                Sala sala = criarSala();

                assertThrows(ValidacaoException.class, () -> sala.atualizarDados("", 20));
                assertEquals("Sala Azul", sala.getNome());
            }

            @DisplayName("Dado uma sala com capacidade nula")
            @Test
            void capacidadeNula() {
                Sala sala = criarSala();

                assertThrows(ValidacaoException.class, () -> sala.atualizarDados("Sala Azul", null));
                assertEquals(20, sala.getCapacidade());
            }

            @DisplayName("Dado uma sala com capacidade igual a zero")
            @Test
            void capacidadeIgualZero() {
                Sala sala = criarSala();

                assertThrows(ValidacaoException.class, () -> sala.atualizarDados("Sala Azul", 0));
                assertEquals(20, sala.getCapacidade());
            }

            @DisplayName("Dado uma sala com capacidade negativa")
            @Test
            void capacidadeNegativa() {
                Sala sala = criarSala();

                assertThrows(ValidacaoException.class, () -> sala.atualizarDados("Sala Azul", -30));
                assertEquals(20, sala.getCapacidade());
            }

            @DisplayName("Dado uma sala com nome nulo")
            @Test
            void nomeNulo() {
                Sala sala = criarSala();

                assertThrows(ValidacaoException.class, () -> sala.atualizarDados(null, 20));
                assertEquals("Sala Azul", sala.getNome());
            }
        }
    }

    @DisplayName("Quando desativar uma sala")
    @Nested
    class DesativarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {
            @DisplayName("Dado uma sala com dados válidos")
            @Test
            void dadosValidos() {
                Sala sala = criarSala();

                sala.desativarSala();
                assertFalse(sala.isAtiva());
            }
        }
    }

    @DisplayName("Quando ativar uma sala")
    @Nested
    class AtivarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {
            @DisplayName("Dado uma sala com dados válidos")
            @Test
            void dadosValidos() {
                Sala sala = criarSala();
                setField(sala, "ativa", false);

                sala.ativarSala();

                assertTrue(sala.isAtiva());
            }
        }
    }

    private Sala criarSala() {
        Sala sala = new Sala("Sala Azul", 20);
        setField(sala, "id", 1L);
        return sala;
    }
}