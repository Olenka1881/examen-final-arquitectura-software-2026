package pe.edu.upsjb.soporte.ejercicio03.service;

import static pe.edu.upsjb.soporte.shared.Dtos.*;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upsjb.soporte.ejercicio03.entity.*;
import pe.edu.upsjb.soporte.ejercicio03.repository.*;
import pe.edu.upsjb.soporte.shared.*;

@Service
@RequiredArgsConstructor
@Transactional
public class CatalogoService {
  private final ClienteRepository clientes;
  private final TecnicoRepository tecnicos;
  private final SolicitudRepository solicitudes;

  @Transactional(readOnly = true)
  public List<ClienteView> clientes() {
    return clientes.findAllByOrderByNombreAsc().stream().map(Dtos::view).toList();
  }

  @Transactional(readOnly = true)
  public List<TecnicoView> tecnicos() {
    return tecnicos.findAllByOrderByNombreAsc().stream().map(Dtos::view).toList();
  }

  public Cliente cliente(Long id) {
    return clientes
        .findById(id)
        .orElseThrow(() -> BusinessException.missing("Cliente inexistente"));
  }

  public Tecnico tecnico(Long id) {
    return tecnicos
        .findById(id)
        .orElseThrow(() -> BusinessException.missing("Técnico inexistente"));
  }

  public ClienteView guardarCliente(Long id, ClienteInput d) {
    Cliente c = id == null ? new Cliente() : cliente(id);
    clientes
        .findByDocumento(d.documento().trim())
        .filter(x -> !Objects.equals(x.getId(), id))
        .ifPresent(
            x -> {
              throw BusinessException.conflict("Documento duplicado");
            });
    c.setNombre(d.nombre().trim());
    c.setDocumento(d.documento().trim());
    c.setCorreo(d.correo().trim());
    c.setTipo(d.tipo());
    return Dtos.view(clientes.saveAndFlush(c));
  }

  public TecnicoView guardarTecnico(Long id, TecnicoInput d) {
    Tecnico t = id == null ? new Tecnico() : tecnico(id);
    t.setNombre(d.nombre().trim());
    t.setEspecialidad(d.especialidad());
    t.setActivo(d.activo());
    return Dtos.view(tecnicos.saveAndFlush(t));
  }

  public void eliminarCliente(Long id) {
    Cliente c = cliente(id);
    if (solicitudes.existsByClienteId(id))
      throw BusinessException.conflict("Cliente con solicitudes vinculadas");
    clientes.delete(c);
    clientes.flush();
  }

  public void eliminarTecnico(Long id) {
    Tecnico t = tecnico(id);
    if (solicitudes.existsByTecnicoId(id))
      throw BusinessException.conflict("Técnico con solicitudes vinculadas");
    tecnicos.delete(t);
    tecnicos.flush();
  }
}
