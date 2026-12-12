package pe.edu.upsjb.soporte.ejercicio03;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.*;
import pe.edu.upsjb.soporte.ejercicio02.Notificador;

@SpringBootTest(properties = {"app.seed=false"})
@AutoConfigureMockMvc
class IntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired JdbcTemplate jdbc;
  @MockitoSpyBean Notificador notificador;
  final String crear =
      "{\"clienteId\":1,\"tipo\":\"SOFTWARE\",\"equipos\":3,\"prioridad\":\"CRITICA\"}";

  @BeforeEach
  void setup() {
    jdbc.execute(
        "TRUNCATE idempotencias,historial_estados,solicitudes,clientes,tecnicos RESTART IDENTITY"
            + " CASCADE");
    jdbc.execute(
        "INSERT INTO clientes(nombre,documento,correo,tipo) VALUES ('Cliente"
            + " Corp','DEMO00001','demo@example.com','CORPORATIVO')");
    jdbc.execute(
        "INSERT INTO tecnicos(nombre,especialidad,activo) VALUES"
            + " ('Software','SOFTWARE',true),('Hardware','HARDWARE',true),('Inactivo','AMBAS',false)");
    clearInvocations(notificador);
  }

  JsonNode body(MvcResult r) throws Exception {
    return json.readTree(r.getResponse().getContentAsString());
  }

  MvcResult postSolicitud(String clave, String content) throws Exception {
    return mvc.perform(
            post("/api/solicitudes")
                .header("Idempotency-Key", clave)
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
        .andReturn();
  }

  long crear() throws Exception {
    var r = postSolicitud(UUID.randomUUID().toString(), crear);
    assertEquals(201, r.getResponse().getStatus());
    return body(r).get("id").asLong();
  }

  MvcResult cambiar(long id, String content) throws Exception {
    return mvc.perform(
            patch("/api/solicitudes/" + id + "/estado")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
        .andReturn();
  }

  int cambio(long id, String destino, int version, String extras) throws Exception {
    return cambiar(id, "{\"destino\":\"" + destino + "\",\"version\":" + version + extras + "}")
        .getResponse()
        .getStatus();
  }

  long count(String tabla) {
    return jdbc.queryForObject("SELECT count(*) FROM " + tabla, Long.class);
  }

  @Test
  void registroYDesglose() throws Exception {
    long id = crear();
    mvc.perform(get("/api/solicitudes/" + id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estado").value("REGISTRADA"))
        .andExpect(jsonPath("$.version").value(0))
        .andExpect(jsonPath("$.costoTotal").value(223.90));
    assertEquals(1, count("historial_estados"));
  }

  @Test
  void idempotenciaSecuencialYConflicto() throws Exception {
    var a = postSolicitud("misma", crear);
    var b = postSolicitud("misma", crear);
    assertEquals(201, a.getResponse().getStatus());
    assertEquals(200, b.getResponse().getStatus());
    assertEquals(body(a).get("id"), body(b).get("id"));
    assertEquals(
        409, postSolicitud("misma", crear.replace(":3,", ":5,")).getResponse().getStatus());
    assertEquals(1, count("solicitudes"));
    assertEquals(1, count("idempotencias"));
  }

  @Test
  void idempotenciaConcurrente() throws Exception {
    try (var pool = Executors.newFixedThreadPool(6)) {
      var ready = new CountDownLatch(6);
      var start = new CountDownLatch(1);
      List<Future<MvcResult>> jobs = new ArrayList<>();
      for (int i = 0; i < 6; i++)
        jobs.add(
            pool.submit(
                () -> {
                  ready.countDown();
                  start.await();
                  return postSolicitud("concurrente", crear);
                }));
      assertTrue(ready.await(10, TimeUnit.SECONDS));
      start.countDown();
      List<Integer> codes = new ArrayList<>();
      Set<Long> ids = new HashSet<>();
      for (var f : jobs) {
        var r = f.get(30, TimeUnit.SECONDS);
        codes.add(r.getResponse().getStatus());
        ids.add(body(r).get("id").asLong());
      }
      assertEquals(1, Collections.frequency(codes, 201));
      assertEquals(5, Collections.frequency(codes, 200));
      assertEquals(1, ids.size());
      assertEquals(1, count("solicitudes"));
      assertEquals(1, count("historial_estados"));
    }
  }

  @Test
  void validacionesEntrada() throws Exception {
    mvc.perform(post("/api/solicitudes").contentType(MediaType.APPLICATION_JSON).content(crear))
        .andExpect(status().isBadRequest());
    for (String input :
        List.of(
            crear.replace(":3,", ":0,"),
            crear.replace(":3,", ":11,"),
            crear.replace("SOFTWARE", "REDES"),
            crear.replace("\"CRITICA\"", "null"),
            crear.substring(0, crear.length() - 1) + ",\"costoTotal\":0}"))
      assertEquals(
          400, postSolicitud(UUID.randomUUID().toString(), input).getResponse().getStatus());
    assertEquals(0, count("solicitudes"));
  }

  @Test
  void inexistenteYErrorNormalizado() throws Exception {
    mvc.perform(get("/api/solicitudes/99999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"))
        .andExpect(jsonPath("$.mensaje").exists())
        .andExpect(jsonPath("$.fecha").exists());
  }

  @Test
  void transicionAuditoriaYNotificacionUnaVez() throws Exception {
    long id = crear();
    assertEquals(200, cambio(id, "ASIGNADA", 0, ",\"tecnicoId\":1"));
    assertEquals(2, count("historial_estados"));
    verify(notificador, times(1))
        .notificar(eq("demo@example.com"), contains("REGISTRADA → ASIGNADA"));
    assertEquals(409, cambio(id, "ASIGNADA", 1, ",\"tecnicoId\":1"));
    assertEquals(2, count("historial_estados"));
    verifyNoMoreInteractions(notificador);
  }

  @Test
  void incompatibilidadEInactividadNoEmiten() throws Exception {
    long id = crear();
    assertEquals(409, cambio(id, "ASIGNADA", 0, ",\"tecnicoId\":2"));
    assertEquals(409, cambio(id, "ASIGNADA", 0, ",\"tecnicoId\":3"));
    assertEquals(1, count("historial_estados"));
    verifyNoInteractions(notificador);
  }

  @Test
  void rollbackRealDeEstadoEHistorial() throws Exception {
    long id = crear();
    jdbc.execute(
        "ALTER TABLE historial_estados ADD CONSTRAINT prueba_rollback CHECK(detalle <>"
            + " 'FORZAR_ROLLBACK')");
    try {
      assertEquals(409, cambio(id, "CANCELADA", 0, ",\"motivo\":\"FORZAR_ROLLBACK\""));
      assertEquals(
          "REGISTRADA",
          jdbc.queryForObject("select estado from solicitudes where id=?", String.class, id));
      assertEquals(
          0L, jdbc.queryForObject("select version from solicitudes where id=?", Long.class, id));
      assertEquals(1, count("historial_estados"));
      verifyNoInteractions(notificador);
    } finally {
      jdbc.execute("ALTER TABLE historial_estados DROP CONSTRAINT prueba_rollback");
    }
  }

  @Test
  void versionObsoleta() throws Exception {
    long id = crear();
    assertEquals(200, cambio(id, "ASIGNADA", 0, ",\"tecnicoId\":1"));
    assertEquals(409, cambio(id, "EN_ATENCION", 0, ""));
    assertEquals(2, count("historial_estados"));
    verify(notificador, times(1)).notificar(anyString(), anyString());
  }

  @Test
  void actualizacionesSimultaneas() throws Exception {
    long id = crear();
    try (var pool = Executors.newFixedThreadPool(2)) {
      var start = new CountDownLatch(1);
      Callable<Integer> task =
          () -> {
            start.await();
            return cambio(id, "ASIGNADA", 0, ",\"tecnicoId\":1");
          };
      var a = pool.submit(task);
      var b = pool.submit(task);
      start.countDown();
      var codes = List.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS));
      assertTrue(codes.contains(200));
      assertTrue(codes.contains(409));
      assertEquals(2, count("historial_estados"));
      verify(notificador, times(1)).notificar(anyString(), anyString());
    }
  }

  @Test
  void flujoEsperaConservaTecnicoYTerminal() throws Exception {
    long id = crear();
    assertEquals(200, cambio(id, "ASIGNADA", 0, ",\"tecnicoId\":1"));
    assertEquals(200, cambio(id, "EN_ATENCION", 1, ""));
    assertEquals(409, cambio(id, "RESUELTA", 2, ""));
    assertEquals(200, cambio(id, "EN_ESPERA", 2, ",\"motivo\":\"Repuesto\""));
    assertEquals(409, cambio(id, "EN_ATENCION", 3, ""));
    assertEquals(200, cambio(id, "EN_ATENCION", 3, ",\"observacion\":\"Repuesto disponible\""));
    assertEquals(200, cambio(id, "RESUELTA", 4, ",\"diagnostico\":\"Reparado\""));
    assertEquals(409, cambio(id, "CANCELADA", 5, ",\"motivo\":\"Otro\""));
    mvc.perform(get("/api/solicitudes/" + id)).andExpect(jsonPath("$.tecnicoId").value(1));
    assertEquals(6, count("historial_estados"));
  }

  @Test
  void documentoUnicoYEliminacionRestringida() throws Exception {
    String c =
        "{\"nombre\":\"Otro\",\"documento\":\"DEMO00001\",\"correo\":\"otro@example.com\",\"tipo\":\"REGULAR\"}";
    mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(c))
        .andExpect(status().isConflict());
    long id = crear();
    mvc.perform(delete("/api/clientes/1")).andExpect(status().isConflict());
    assertEquals(200, cambio(id, "ASIGNADA", 0, ",\"tecnicoId\":1"));
    mvc.perform(delete("/api/tecnicos/1")).andExpect(status().isConflict());
    mvc.perform(delete("/api/tecnicos/2")).andExpect(status().isOk());
  }

  @Test
  void crudClientesYTecnicos() throws Exception {
    String c =
        "{\"nombre\":\"Nuevo\",\"documento\":\"DEMO00002\",\"correo\":\"nuevo@example.com\",\"tipo\":\"REGULAR\"}";
    var r =
        mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(c))
            .andExpect(status().isCreated())
            .andReturn();
    long id = body(r).get("id").asLong();
    mvc.perform(
            put("/api/clientes/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(c.replace("Nuevo", "Editado")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Editado"));
    mvc.perform(delete("/api/clientes/" + id)).andExpect(status().isOk());
    String t = "{\"nombre\":\"Nuevo\",\"especialidad\":\"AMBAS\",\"activo\":true}";
    var tr =
        mvc.perform(post("/api/tecnicos").contentType(MediaType.APPLICATION_JSON).content(t))
            .andExpect(status().isCreated())
            .andReturn();
    long tid = body(tr).get("id").asLong();
    mvc.perform(
            put("/api/tecnicos/" + tid)
                .contentType(MediaType.APPLICATION_JSON)
                .content(t.replace("true", "false")))
        .andExpect(status().isOk());
    mvc.perform(delete("/api/tecnicos/" + tid)).andExpect(status().isOk());
  }

  @Test
  void filtrosCombinadosYDiasInclusivos() throws Exception {
    long a = crear();
    long b = crear();
    long c = crear();
    assertEquals(200, cambio(a, "ASIGNADA", 0, ",\"tecnicoId\":1"));
    assertEquals(200, cambio(b, "ASIGNADA", 0, ",\"tecnicoId\":1"));
    jdbc.update("update solicitudes set fecha_registro='2026-12-12T05:00:00Z' where id=?", a);
    jdbc.update(
        "update solicitudes set fecha_registro='2026-12-13T04:59:59.999999Z' where id=?", b);
    jdbc.update("update solicitudes set fecha_registro='2026-12-13T05:00:00Z' where id=?", c);
    mvc.perform(
            get("/api/solicitudes")
                .param("estado", "ASIGNADA")
                .param("prioridad", "CRITICA")
                .param("tecnicoId", "1")
                .param("clienteId", "1")
                .param("desde", "2026-12-12")
                .param("hasta", "2026-12-12")
                .param("size", "1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(2))
        .andExpect(jsonPath("$.content[0].id").value(b))
        .andExpect(jsonPath("$.totalPages").value(2));
    mvc.perform(get("/api/solicitudes").param("desde", "2026-12-13").param("hasta", "2026-12-12"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void dashboardDinamico() throws Exception {
    long id = crear();
    mvc.perform(get("/api/dashboard"))
        .andExpect(jsonPath("$.total").value(1))
        .andExpect(jsonPath("$.urgentesCriticasAbiertas").value(1))
        .andExpect(jsonPath("$.ingresosResueltas").value(0));
    cambio(id, "ASIGNADA", 0, ",\"tecnicoId\":1");
    cambio(id, "EN_ATENCION", 1, "");
    cambio(id, "RESUELTA", 2, ",\"diagnostico\":\"OK\"");
    mvc.perform(get("/api/dashboard"))
        .andExpect(jsonPath("$.porEstado.RESUELTA").value(1))
        .andExpect(jsonPath("$.urgentesCriticasAbiertas").value(0))
        .andExpect(jsonPath("$.ingresosResueltas").value(223.90));
  }

  @Test
  void vistasThymeleafYMismoRegistroApi() throws Exception {
    long id = crear();
    for (String url :
        List.of(
            "/",
            "/clientes",
            "/tecnicos",
            "/solicitudes",
            "/solicitudes/nueva",
            "/solicitudes/" + id))
      mvc.perform(get(url))
          .andExpect(status().isOk())
          .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
    mvc.perform(get("/solicitudes/" + id))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("223.90")));
    mvc.perform(get("/solicitudes").param("estado", "REGISTRADA").param("prioridad", "CRITICA"))
        .andExpect(status().isOk());
  }

  @Test
  void seedSesentaHistorialCoherenteYPaginacion() throws Exception {
    jdbc.execute(
        "TRUNCATE idempotencias,historial_estados,solicitudes,clientes,tecnicos RESTART IDENTITY"
            + " CASCADE");
    String seed =
        new ClassPathResource("db/seed.sql")
            .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
    jdbc.execute(seed);
    assertEquals(12, count("clientes"));
    assertEquals(6, count("tecnicos"));
    assertEquals(60, count("solicitudes"));
    assertEquals(160, count("historial_estados"));
    for (String st :
        List.of("REGISTRADA", "ASIGNADA", "EN_ATENCION", "EN_ESPERA", "RESUELTA", "CANCELADA"))
      assertEquals(
          10L,
          jdbc.queryForObject("select count(*) from solicitudes where estado=?", Long.class, st));
    assertEquals(
        0L,
        jdbc.queryForObject(
            "select count(*) from solicitudes s join historial_estados h on h.solicitud_id=s.id and"
                + " h.version_resultante=s.version where h.estado_nuevo<>s.estado",
            Long.class));
    mvc.perform(get("/api/solicitudes"))
        .andExpect(jsonPath("$.size").value(10))
        .andExpect(jsonPath("$.totalPages").value(6))
        .andExpect(jsonPath("$.content.length()").value(10));
    mvc.perform(get("/api/dashboard")).andExpect(jsonPath("$.total").value(60));
  }
}
