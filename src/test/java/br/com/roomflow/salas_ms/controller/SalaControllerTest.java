package br.com.roomflow.salas_ms.controller;

import br.com.roomflow.salas_ms.config.SecurityConfig;
import br.com.roomflow.salas_ms.dto.AtualizacaoSalaDto;
import br.com.roomflow.salas_ms.dto.CadastroSalaDto;
import br.com.roomflow.salas_ms.dto.SalaDto;
import br.com.roomflow.salas_ms.exception.ConflitoException;
import br.com.roomflow.salas_ms.exception.RecursoNaoEncontradoException;
import br.com.roomflow.salas_ms.security.RestAccessDeniedHandler;
import br.com.roomflow.salas_ms.security.RestAuthenticationEntryPoint;
import br.com.roomflow.salas_ms.service.SalaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(SalaController.class)
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class SalaControllerTest {
    @MockitoBean
    private SalaService salaService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static final SimpleGrantedAuthority ROLE_ADMIN = new SimpleGrantedAuthority("ROLE_ADMIN");

    @DisplayName("Quando listar as salas")
    @Nested
    class ListarSalas {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Ao listar todas as salas ativas")
            @Test
            void buscarTodasAtivas() throws Exception {
                when(salaService.buscarSalasAtivas()).thenReturn(List.of());

                MockHttpServletResponse response = mockMvc.perform(
                        get("/api/v1/salas").with(jwt().jwt(j -> j.subject("99")).authorities(ROLE_ADMIN))
                ).andReturn().getResponse();

                assertEquals(200, response.getStatus());
            }

            @DisplayName("Ao buscar sala por ID existente")
            @Test
            void buscarIdExistente() throws Exception {
                SalaDto salaDto = new SalaDto(1L, "Sala Azul", 20, true);
                when(salaService.buscarSalaPorId(1L)).thenReturn(salaDto);

                MockHttpServletResponse response = mockMvc.perform(
                        get("/api/v1/salas/{id}", 1).with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                ).andReturn().getResponse();

                assertEquals(200, response.getStatus());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Ao buscar sala com ID inexistente")
            @Test
            void idInexistente() throws Exception {
                Long id = 1L;
                when(salaService.buscarSalaPorId(id)).thenThrow(new RecursoNaoEncontradoException("Sala não encontrada!"));

                MockHttpServletResponse response = mockMvc.perform(
                        get("/api/v1/salas/{id}", id).with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                ).andReturn().getResponse();

                assertEquals(404, response.getStatus());
            }
        }
    }

    @DisplayName("Quando cadastrar sala")
    @Nested
    class CadastrarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Dado uma sala com todos os campos")
            @Test
            void dadosValidos() throws Exception {
                CadastroSalaDto dto = new CadastroSalaDto("Sala Azul", 20);
                when(salaService.cadastrarSala(dto)).thenReturn(1L);

                MockHttpServletResponse response = mockMvc.perform(
                        post("/api/v1/salas")
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                ).andReturn().getResponse();

                assertEquals(201, response.getStatus());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Dado uma sala com dados inválidos")
            @Test
            void dadosInvalidos() throws Exception {
                CadastroSalaDto dtoInvalido = new CadastroSalaDto("", -10);

                MockHttpServletResponse response = mockMvc.perform(
                        post("/api/v1/salas")
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dtoInvalido))
                ).andReturn().getResponse();

                assertEquals(400, response.getStatus());
            }

            @DisplayName("Dado uma sala com nome já cadastrado")
            @Test
            void nomeExistente() throws Exception {
                CadastroSalaDto dto = new CadastroSalaDto("Sala Azul", 20);
                when(salaService.cadastrarSala(dto)).thenThrow(new ConflitoException("Sala já cadastrada"));

                MockHttpServletResponse response = mockMvc.perform(
                        post("/api/v1/salas")
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                ).andReturn().getResponse();

                assertEquals(409, response.getStatus());
            }
        }
    }

    @DisplayName("Quando atualizar uma sala")
    @Nested
    class AtualizarSala {

        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Ao atualizar uma sala com todos os campos")
            @Test
            void dadosValidos() throws Exception {
                Long id = 1L;
                AtualizacaoSalaDto dto = new AtualizacaoSalaDto("Sala Azul", 30);

                MockHttpServletResponse response = mockMvc.perform(
                        put("/api/v1/salas/{id}", id)
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                ).andReturn().getResponse();

                assertEquals(200, response.getStatus());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Ao atualizar uma sala com dados inválidos")
            @Test
            void dadosInvalidos() throws Exception {
                Long id = 1L;
                AtualizacaoSalaDto dto = new AtualizacaoSalaDto("", -30);

                MockHttpServletResponse response = mockMvc.perform(
                        put("/api/v1/salas/{id}", id)
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                ).andReturn().getResponse();

                assertEquals(400, response.getStatus());
            }

            @DisplayName("Ao tentar atualizar uma sala inexistente")
            @Test
            void salaInexistente() throws Exception {
                Long id = 1L;
                AtualizacaoSalaDto dto = new AtualizacaoSalaDto("Sala Azul", 40);
                doThrow(new RecursoNaoEncontradoException("Sala não encontrada!"))
                        .when(salaService).atualizarSala(id, dto);

                MockHttpServletResponse response = mockMvc.perform(
                        put("/api/v1/salas/{id}", id)
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                ).andReturn().getResponse();

                assertEquals(404, response.getStatus());
            }
        }
    }

    @DisplayName("Quando desativar uma sala")
    @Nested
    class DesativarSala {
        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Ao desativar uma sala com ID válido")
            @Test
            void idValido() throws Exception {
                Long id = 1L;

                MockHttpServletResponse response = mockMvc.perform(
                        patch("/api/v1/salas/desativar/{id}", id)
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                ).andReturn().getResponse();

                assertEquals(200, response.getStatus());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Ao tentar desativar sala com ID inexistente")
            @Test
            void idInexistente() throws Exception {
                Long id = 1L;
                doThrow(new RecursoNaoEncontradoException("Sala não encontrada!"))
                        .when(salaService).desativarSala(id);

                MockHttpServletResponse response = mockMvc.perform(
                        patch("/api/v1/salas/desativar/{id}", id)
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                ).andReturn().getResponse();

                assertEquals(404, response.getStatus());
            }
        }
    }

    @DisplayName("Quando ativar uma sala")
    @Nested
    class AtivarSala {
        @DisplayName("Então deve executar com sucesso")
        @Nested
        class Sucesso {

            @DisplayName("Ao ativar uma sala com ID válido")
            @Test
            void idValido() throws Exception {
                Long id = 1L;

                MockHttpServletResponse response = mockMvc.perform(
                        patch("/api/v1/salas/ativar/{id}", id)
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                ).andReturn().getResponse();

                assertEquals(200, response.getStatus());
            }
        }

        @DisplayName("Então deve retornar erro")
        @Nested
        class Falha {

            @DisplayName("Ao tentar ativar sala com ID inexistente")
            @Test
            void idInexistente() throws Exception {
                Long id = 1L;
                doThrow(new RecursoNaoEncontradoException("Sala não encontrada!"))
                        .when(salaService).ativarSala(id);

                MockHttpServletResponse response = mockMvc.perform(
                        patch("/api/v1/salas/ativar/{id}", id)
                                .with(jwt().jwt(j -> j.subject("1")).authorities(ROLE_ADMIN))
                ).andReturn().getResponse();

                assertEquals(404, response.getStatus());
            }
        }
    }
}