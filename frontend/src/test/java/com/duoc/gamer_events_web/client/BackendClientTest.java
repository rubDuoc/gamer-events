package com.duoc.gamer_events_web.client;

import com.duoc.gamer_events_web.model.EventoForm;
import com.duoc.gamer_events_web.model.MarcaForm;
import com.duoc.gamer_events_web.model.NuevoUsuarioForm;
import com.duoc.gamer_events_web.model.Perfil;
import com.duoc.gamer_events_web.model.RegistroForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

// Cada metodo llama a la ruta correcta de la API y envia el JWT solo en las rutas privadas
class BackendClientTest {

    private static final String API = "http://api";
    private static final String BEARER = "Bearer jwt";

    private MockRestServiceServer servidor;
    private BackendClient cliente;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        cliente = new BackendClient(builder, API);
    }

    private void espera(HttpMethod metodo, String ruta, String respuesta) {
        servidor.expect(requestTo(API + ruta)).andExpect(method(metodo)).andExpect(header("Authorization", BEARER))
                .andRespond(withSuccess(respuesta, MediaType.APPLICATION_JSON));
    }

    @Test
    void elConstructorPublicoUsaLaUrlConfigurada() {
        assertThat(new BackendClient("http://localhost:8090")).isNotNull();
    }

    @Test
    void loginRegistroEInicioSonPublicos() {
        servidor.expect(requestTo(API + "/api/auth/login")).andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.email").value("ana@correo.cl"))
                .andRespond(withSuccess("{\"token\":\"jwt\",\"tipo\":\"Bearer\",\"expiraEnSegundos\":3600,\"email\":\"ana@correo.cl\",\"nombre\":\"Ana\",\"roles\":[\"ROLE_USER\"]}",
                        MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(API + "/api/auth/registro")).andRespond(withStatus(HttpStatus.CREATED));
        servidor.expect(requestTo(API + "/api/inicio"))
                .andRespond(withSuccess("{\"proximos\":[],\"destacados\":[],\"marcas\":[{\"nombre\":\"Pixel\",\"descripcion\":\"Perifericos\"}]}", MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(API + "/api/compartidos/recientes")).andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertThat(cliente.login("ana@correo.cl", "Clave#2026").token()).isEqualTo("jwt");
        cliente.registrar(new RegistroForm());
        assertThat(cliente.inicio().marcas()).extracting(Respuestas.MarcaPublica::nombre).containsExactly("Pixel");
        assertThat(cliente.compartidosRecientes()).isEmpty();
        servidor.verify();
    }

    @Test
    void eventosFiltrosPerfilYPublicacion() {
        servidor.expect(requestTo(API + "/api/eventos?categoria=Torneo&fecha=2026-12-20")).andExpect(header("Authorization", BEARER))
                .andRespond(withSuccess("[{\"id\":1,\"nombre\":\"Copa\"}]", MediaType.APPLICATION_JSON));
        espera(HttpMethod.GET, "/api/eventos/filtros", "{\"categorias\":[\"Torneo\"],\"ubicaciones\":[]}");
        espera(HttpMethod.GET, "/api/eventos/1", "{\"id\":1}");
        espera(HttpMethod.GET, "/api/perfil", "{\"nombreUsuario\":\"ana\"}");
        espera(HttpMethod.GET, "/api/perfil/opciones", "{\"juegos\":[],\"avatares\":[]}");
        espera(HttpMethod.PUT, "/api/perfil", "{}");
        espera(HttpMethod.POST, "/api/eventos", "{\"id\":9}");

        assertThat(cliente.eventos("jwt", " Torneo ", LocalDate.of(2026, 12, 20), " ")).hasSize(1);
        assertThat(cliente.filtros("jwt").categorias()).containsExactly("Torneo");
        assertThat(cliente.evento("jwt", 1L).getId()).isEqualTo(1L);
        assertThat(cliente.perfil("jwt").getNombreUsuario()).isEqualTo("ana");
        assertThat(cliente.opcionesPerfil("jwt").juegos()).isEmpty();
        cliente.guardarPerfil("jwt", new Perfil());
        assertThat(cliente.publicarEvento("jwt", new EventoForm()).getId()).isEqualTo(9L);
        servidor.verify();
    }

    @Test
    void funcionalidadesDeComunidad() {
        espera(HttpMethod.GET, "/api/eventos/1/media", "[]");
        espera(HttpMethod.POST, "/api/eventos/1/fotos", "{}");
        servidor.expect(requestTo(API + "/api/media/2/archivo")).andExpect(header("Authorization", BEARER))
                .andRespond(withSuccess(new byte[]{1, 2}, MediaType.IMAGE_PNG));
        espera(HttpMethod.POST, "/api/eventos/1/videos", "{}");
        espera(HttpMethod.DELETE, "/api/media/2", "");
        espera(HttpMethod.GET, "/api/eventos/1/comentarios", "[]");
        servidor.expect(requestTo(API + "/api/eventos/1/comentarios")).andExpect(jsonPath("$.texto").value(""))
                .andRespond(withSuccess());
        espera(HttpMethod.DELETE, "/api/comentarios/3", "");
        espera(HttpMethod.GET, "/api/eventos/1/valoracion", "{\"promedio\":4.5,\"cantidad\":2}");
        servidor.expect(requestTo(API + "/api/eventos/1/valoracion")).andExpect(jsonPath("$.puntaje").value(0))
                .andRespond(withSuccess());
        servidor.expect(requestTo(API + "/api/eventos/1/compartir")).andExpect(jsonPath("$.red").value("SITIO"))
                .andRespond(withSuccess());
        servidor.expect(requestTo(API + "/api/eventos/1/videos")).andExpect(content().json("{\"url\":\"\"}"))
                .andRespond(withSuccess());

        assertThat(cliente.media("jwt", 1L)).isEmpty();
        cliente.subirFoto("jwt", 1L, new MockMultipartFile("archivo", "foto.png", "image/png", new byte[]{1}));
        assertThat(cliente.foto("jwt", 2L).getBody()).containsExactly(1, 2);
        cliente.agregarVideo("jwt", 1L, "https://youtu.be/x");
        cliente.eliminarMedia("jwt", 2L);
        assertThat(cliente.comentarios("jwt", 1L)).isEmpty();
        cliente.comentar("jwt", 1L, null);
        cliente.eliminarComentario("jwt", 3L);
        assertThat(cliente.valoracion("jwt", 1L).promedio()).isEqualTo(4.5);
        cliente.valorar("jwt", 1L, null);
        cliente.compartir("jwt", 1L, "SITIO");
        cliente.agregarVideo("jwt", 1L, null);
        servidor.verify();
    }

    @Test
    void administracionDeUsuariosYComentarios() {
        espera(HttpMethod.GET, "/api/admin/usuarios", "[{\"id\":1,\"email\":\"a@b.cl\",\"rol\":\"USER\",\"bloqueado\":false}]");
        servidor.expect(requestTo(API + "/api/admin/usuarios")).andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.rol").value("ADMIN")).andRespond(withStatus(HttpStatus.CREATED));
        servidor.expect(requestTo(API + "/api/admin/usuarios/1/rol")).andExpect(jsonPath("$.rol").value("ADMIN"))
                .andRespond(withSuccess());
        servidor.expect(requestTo(API + "/api/admin/usuarios/1/bloqueo")).andExpect(jsonPath("$.bloqueado").value(true))
                .andRespond(withSuccess());
        espera(HttpMethod.GET, "/api/admin/comentarios", "[{\"id\":3,\"oculto\":true}]");
        servidor.expect(requestTo(API + "/api/admin/comentarios/3/moderacion")).andExpect(jsonPath("$.motivo").value(""))
                .andRespond(withSuccess());
        servidor.expect(requestTo(API + "/api/admin/comentarios/3/moderacion")).andExpect(jsonPath("$.motivo").value("Spam"))
                .andRespond(withSuccess());

        assertThat(cliente.adminUsuarios("jwt")).extracting(Respuestas.Usuario::email).containsExactly("a@b.cl");
        NuevoUsuarioForm form = new NuevoUsuarioForm();
        form.setNombre("Ana");
        form.setEmail("ana@correo.cl");
        form.setPassword("Segura#2026");
        form.setRol("ADMIN");
        cliente.adminCrearUsuario("jwt", form);
        cliente.adminCambiarRol("jwt", 1L, "ADMIN");
        cliente.adminCambiarBloqueo("jwt", 1L, true);
        assertThat(cliente.adminComentarios("jwt").get(0).oculto()).isTrue();
        cliente.adminModerarComentario("jwt", 3L, false, null);
        cliente.adminModerarComentario("jwt", 3L, true, "Spam");
        servidor.verify();
    }

    @Test
    void losErroresDeLaApiSePropaganYUnaFotoIlegibleFalla() throws IOException {
        servidor.expect(requestTo(API + "/api/eventos/99")).andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThatThrownBy(() -> cliente.evento("jwt", 99L)).isInstanceOf(HttpClientErrorException.NotFound.class);

        MultipartFile roto = mock(MultipartFile.class);
        when(roto.getBytes()).thenThrow(new IOException("disco"));
        assertThatThrownBy(() -> cliente.subirFoto("jwt", 1L, roto)).isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void renovarYCerrarSesionUsanElTokenDeRenovacion() {
        servidor.expect(requestTo(API + "/api/auth/refresh")).andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.refreshToken").value("r1"))
                .andRespond(withSuccess("{\"token\":\"jwt2\",\"tipo\":\"Bearer\",\"expiraEnSegundos\":900,\"refreshToken\":\"r2\",\"email\":\"ana@correo.cl\",\"nombre\":\"Ana\",\"roles\":[\"ROLE_USER\"]}",
                        MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(API + "/api/auth/logout")).andExpect(jsonPath("$.refreshToken").value("r2"))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        assertThat(cliente.renovar("r1").refreshToken()).isEqualTo("r2");
        cliente.cerrarSesion("r2");
        servidor.verify();
    }

    @Test
    void publicidadYMarcasDeLaEmpresa() {
        servidor.expect(requestTo(API + "/api/publicidad?seccion=EVENTOS"))
                .andRespond(withSuccess("[{\"nombre\":\"Pixel\",\"descripcion\":null}]", MediaType.APPLICATION_JSON));
        espera(HttpMethod.GET, "/api/eventos/1/marcas", "[]");
        espera(HttpMethod.GET, "/api/empresa/marcas",
                "[{\"id\":1,\"nombre\":\"Pixel\",\"descripcion\":\"x\",\"secciones\":[\"INICIO\"],\"eventos\":[{\"id\":2,\"nombre\":\"LAN\"}]}]");
        servidor.expect(requestTo(API + "/api/empresa/marcas")).andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", BEARER)).andExpect(jsonPath("$.nombre").value("Nueva"))
                .andRespond(withStatus(HttpStatus.CREATED));
        servidor.expect(requestTo(API + "/api/empresa/marcas/1")).andExpect(method(HttpMethod.PUT))
                .andExpect(header("Authorization", BEARER)).andRespond(withSuccess());
        servidor.expect(requestTo(API + "/api/empresa/marcas/1")).andExpect(method(HttpMethod.DELETE))
                .andExpect(header("Authorization", BEARER)).andRespond(withStatus(HttpStatus.NO_CONTENT));

        assertThat(cliente.publicidad("EVENTOS")).extracting(Respuestas.MarcaPublica::nombre).containsExactly("Pixel");
        assertThat(cliente.marcasDelEvento("jwt", 1L)).isEmpty();
        assertThat(cliente.misMarcas("jwt").get(0).eventos()).extracting(Respuestas.EventoResumen::nombre).containsExactly("LAN");
        MarcaForm form = new MarcaForm();
        form.setNombre("Nueva");
        cliente.crearMarca("jwt", form);
        cliente.actualizarMarca("jwt", 1L, form);
        cliente.eliminarMarca("jwt", 1L);
        servidor.verify();
    }
}
