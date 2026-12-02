package br.com.roomflow.salas_ms.service;

import br.com.roomflow.salas_ms.dto.AtualizacaoSalaDto;
import br.com.roomflow.salas_ms.dto.CadastroSalaDto;
import br.com.roomflow.salas_ms.dto.SalaDto;
import br.com.roomflow.salas_ms.exception.ConflitoException;
import br.com.roomflow.salas_ms.exception.RecursoNaoEncontradoException;
import br.com.roomflow.salas_ms.model.Sala;
import br.com.roomflow.salas_ms.repository.SalaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class SalaServiceTest {

    @Mock
    private SalaRepository repository;

    private SalaService service;

    @BeforeEach
    void configurar() {
        service = new SalaService(repository);
    }

    @DisplayName("Quando cadastrar sala")
    @Nested
    class CadastrarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {
            @DisplayName("Dado uma sala com todos os dados")
            @Test
            void dadosValidos() {
                CadastroSalaDto dto = new CadastroSalaDto("Sala Azul", 20);
                Sala salaSalva = criarSala(1L, "Sala Azul", 20);
                when(repository.existsByNome("Sala Azul")).thenReturn(false);
                when(repository.save(any(Sala.class))).thenReturn(salaSalva);

                Long id = service.cadastrarSala(dto);

                assertEquals(1L, id);
                verify(repository, times(1)).save(any(Sala.class));
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Dado um nome ja cadastrado")
            @Test
            void nomeJaCadastrado() {
                CadastroSalaDto dto = new CadastroSalaDto("Sala Azul", 20);
                when(repository.existsByNome("Sala Azul")).thenReturn(true);

                assertThrows(ConflitoException.class, () -> service.cadastrarSala(dto));
                verify(repository, never()).save(any());
            }
        }
    }

    @DisplayName("Quando atualizar sala")
    @Nested
    class AtualizarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Dado um sala com dados válidos")
            @Test
            void dadosValidos() {
                Sala sala = criarSala(1L, "Sala Azul", 20);
                when(repository.findById(1L)).thenReturn(Optional.of(sala));

                AtualizacaoSalaDto dto = new AtualizacaoSalaDto("Sala Amarela", 30);
                when(repository.existsByNomeAndIdNot("Sala Amarela", 1L)).thenReturn(false);

                service.atualizarSala(1L, dto);

                assertEquals("Sala Amarela", sala.getNome());
                assertEquals(30, sala.getCapacidade());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Dado um nome ja cadastrado")
            @Test
            void nomeJaCadastrado() {
                Sala sala = criarSala(1L, "Sala Azul", 20);
                when(repository.findById(1L)).thenReturn(Optional.of(sala));

                AtualizacaoSalaDto dto = new AtualizacaoSalaDto("Sala Amarela", 30);
                when(repository.existsByNomeAndIdNot("Sala Amarela", 1L)).thenReturn(true);

                assertThrows(ConflitoException.class, () -> service.atualizarSala(1L, dto));
                assertEquals("Sala Azul", sala.getNome());
                assertEquals(20, sala.getCapacidade());
            }

            @DisplayName("Dado uma sala inexistente")
            @Test
            void salaInexistente() {
                AtualizacaoSalaDto dto = new AtualizacaoSalaDto("Sala Amarela", 30);
                when(repository.findById(1L)).thenReturn(Optional.empty());

                assertThrows(RecursoNaoEncontradoException.class, () -> service.atualizarSala(1L, dto));
            }
        }
    }

    @DisplayName("Quando buscar sala")
    @Nested
    class BuscarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Ao buscar uma sala com ID existente")
            @Test
            void idExistente() {
                Sala sala = criarSala(1L, "Sala Azul", 20);
                when(repository.findById(1L)).thenReturn(Optional.of(sala));

                SalaDto dto = service.buscarSalaPorId(1L);

                assertEquals("Sala Azul", dto.nome());
                assertEquals(20, dto.capacidade());
            }

            @DisplayName("Ao trazer lista de salas ativas")
            @Test
            void listaSalasAtivas() {
                Sala sala = criarSala(1L, "Sala Azul", 20);
                Sala sala2 = criarSala(2L, "Sala Rosa", 30);
                when(repository.findAllByAtivaTrue(Sort.by(Sort.Direction.ASC,"nome"))).thenReturn(List.of(sala, sala2));

                List<SalaDto> listaSalas = service.buscarSalasAtivas();

                assertEquals(2, listaSalas.size());
                assertEquals("Sala Azul", listaSalas.get(0).nome());
                assertEquals(20, listaSalas.get(0).capacidade());
                assertEquals("Sala Rosa", listaSalas.get(1).nome());
                assertEquals(30, listaSalas.get(1).capacidade());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Ao tentar buscar sala desativada")
            @Test
            void salaDesativada() {
                when(repository.findById(1L)).thenReturn(Optional.empty());

                assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarSalaPorId(1L));
            }
        }
    }

    @DisplayName("Quando desativar sala")
    @Nested
    class DesativarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {
            @DisplayName("Dado uma sala com dados válidos e ativo")
            @Test
            void dadosValidos() {
                Sala sala = criarSala(1L, "Sala Azul", 20);
                when(repository.findById(1L)).thenReturn(Optional.of(sala));

                service.desativarSala(1L);

                assertFalse(sala.isAtiva());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Dado uma sala inexistente")
            @Test
            void salaInexistente() {
                when(repository.findById(1L)).thenReturn(Optional.empty());

                assertThrows(RecursoNaoEncontradoException.class, () -> service.desativarSala(1L));
            }
        }
    }

    @DisplayName("Quando ativar sala")
    @Nested
    class AtivarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {
            @DisplayName("Dado uma sala com dados válidos e ativo")
            @Test
            void dadosValidosEAtivo() {
                Sala sala = criarSala(1L, "Sala Azul", 20);
                setField(sala,"ativa", false);
                when(repository.findById(1L)).thenReturn(Optional.of(sala));

                service.ativarSala(1L);

                assertTrue(sala.isAtiva());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Dado uma sala inexistente")
            @Test
            void salaInexistente() {
                when(repository.findById(1L)).thenReturn(Optional.empty());

                assertThrows(RecursoNaoEncontradoException.class, () -> service.ativarSala(1L));
            }
        }
    }

    private Sala criarSala(Long id, String nome, Integer capacidade) {
        Sala sala = new Sala(nome, capacidade);
        setField(sala, "id", id);

        return sala;
    }
}