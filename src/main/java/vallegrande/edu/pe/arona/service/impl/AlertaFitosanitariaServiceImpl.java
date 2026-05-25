package vallegrande.edu.pe.arona.service.impl;

import vallegrande.edu.pe.arona.model.AlertaFitosanitaria;
import vallegrande.edu.pe.arona.model.Campo;
import vallegrande.edu.pe.arona.model.Cultivo;
import vallegrande.edu.pe.arona.model.Usuario;
import vallegrande.edu.pe.arona.repository.AlertaFitosanitariaRepository;
import vallegrande.edu.pe.arona.repository.CampoRepository;
import vallegrande.edu.pe.arona.repository.CultivoRepository;
import vallegrande.edu.pe.arona.repository.UsuarioRepository;
import vallegrande.edu.pe.arona.service.AlertaFitosanitariaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
public class AlertaFitosanitariaServiceImpl implements AlertaFitosanitariaService {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    @Autowired
    private AlertaFitosanitariaRepository repository;

    @Autowired
    private CampoRepository campoRepository;

    @Autowired
    private CultivoRepository cultivoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public List<AlertaFitosanitaria> listarTodos() {
        return repository.findAll();
    }

    @Override
    public Optional<AlertaFitosanitaria> listarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<AlertaFitosanitaria> listarPendientes() {
        return repository.findByEstadoAlerta("PENDIENTE");
    }

    @Override
    public List<AlertaFitosanitaria> listarPorCampo(Long idCampo) {
        return repository.findByIdCampo(idCampo);
    }

    @Override
    public AlertaFitosanitaria crear(AlertaFitosanitaria alerta) {
        // Resolver campo
        if (alerta.getCampo() != null && alerta.getCampo().getIdCampo() != null) {
            Campo campo = campoRepository.findById(alerta.getCampo().getIdCampo())
                    .orElseThrow(() -> new RuntimeException("Campo no encontrado con ID: "
                            + alerta.getCampo().getIdCampo()));
            alerta.setCampo(campo);
        }
        // Resolver cultivo (opcional)
        if (alerta.getCultivo() != null && alerta.getCultivo().getIdCultivo() != null) {
            Cultivo cultivo = cultivoRepository.findById(alerta.getCultivo().getIdCultivo())
                    .orElseThrow(() -> new RuntimeException("Cultivo no encontrado con ID: "
                            + alerta.getCultivo().getIdCultivo()));
            alerta.setCultivo(cultivo);
        }
        // Resolver usuario que reporta
        if (alerta.getUsuarioReporta() != null && alerta.getUsuarioReporta().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(alerta.getUsuarioReporta().getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: "
                            + alerta.getUsuarioReporta().getIdUsuario()));
            alerta.setUsuarioReporta(usuario);
        }
        alerta.setEstadoAlerta("PENDIENTE");
        alerta.setEstado(true);
        alerta.setCreatedAt(LocalDateTime.now(ZONA_LIMA));
        return repository.save(alerta);
    }

    @Override
    public AlertaFitosanitaria editar(Long id, AlertaFitosanitaria datos) {
        return repository.findById(id).map(a -> {
            // Resolver campo
            if (datos.getCampo() != null && datos.getCampo().getIdCampo() != null) {
                Campo campo = campoRepository.findById(datos.getCampo().getIdCampo())
                        .orElseThrow(() -> new RuntimeException("Campo no encontrado"));
                a.setCampo(campo);
            }
            // Resolver cultivo
            if (datos.getCultivo() != null && datos.getCultivo().getIdCultivo() != null) {
                Cultivo cultivo = cultivoRepository.findById(datos.getCultivo().getIdCultivo())
                        .orElseThrow(() -> new RuntimeException("Cultivo no encontrado"));
                a.setCultivo(cultivo);
            } else {
                a.setCultivo(null);
            }
            a.setDescripcionProblema(datos.getDescripcionProblema());
            a.setTipoProblema(datos.getTipoProblema());
            a.setFechaDeteccion(datos.getFechaDeteccion());
            a.setUpdatedAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(a);
        }).orElseThrow(() -> new RuntimeException("Alerta no encontrada con ID: " + id));
    }

    @Override
    public AlertaFitosanitaria atender(Long id, String solucionAplicada) {
        return repository.findById(id).map(a -> {
            a.setEstadoAlerta("ATENDIDO");
            a.setSolucionAplicada(solucionAplicada);
            a.setFechaResolucion(LocalDate.now(ZONA_LIMA));
            a.setUpdatedAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(a);
        }).orElseThrow(() -> new RuntimeException("Alerta no encontrada"));
    }

    @Override
    public AlertaFitosanitaria eliminar(Long id) {
        return repository.findById(id).map(a -> {
            a.setEstado(false);
            a.setDeletedAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(a);
        }).orElse(null);
    }

    @Override
    public AlertaFitosanitaria restaurar(Long id) {
        return repository.findById(id).map(a -> {
            a.setEstado(true);
            a.setRestoredAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(a);
        }).orElse(null);
    }
}
