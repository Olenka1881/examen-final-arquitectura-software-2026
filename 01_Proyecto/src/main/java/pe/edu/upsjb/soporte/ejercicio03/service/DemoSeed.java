package pe.edu.upsjb.soporte.ejercicio03.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed", havingValue = "true")
public class DemoSeed implements ApplicationRunner {
  private final JdbcTemplate jdbc;

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    jdbc.execute("select pg_advisory_xact_lock(20261212)");
    Long cantidad = jdbc.queryForObject("select count(*) from clientes", Long.class);
    if (cantidad != null && cantidad == 0)
      jdbc.execute(
          (org.springframework.jdbc.core.ConnectionCallback<Void>)
              c -> {
                ScriptUtils.executeSqlScript(
                    c,
                    new org.springframework.core.io.support.EncodedResource(
                        new ClassPathResource("db/seed.sql"),
                        java.nio.charset.StandardCharsets.UTF_8));
                return null;
              });
  }
}
