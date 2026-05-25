package vallegrande.edu.pe.arona.service.impl;

import vallegrande.edu.pe.arona.model.Cosecha;
import vallegrande.edu.pe.arona.model.RevisionCalidad;
import vallegrande.edu.pe.arona.model.Usuario;
import vallegrande.edu.pe.arona.repository.CosechaRepository;
import vallegrande.edu.pe.arona.repository.RevisionCalidadRepository;
import vallegrande.edu.pe.arona.repository.UsuarioRepository;
import vallegrande.edu.pe.arona.service.RevisionCalidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
public class RevisionCalidadServiceImpl implements RevisionCalidadService {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    @Autowired
    private RevisionCalidadRepository repository;

    @Autowired
    private CosechaRepository cosechaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public List<RevisionCalidad> listarTodos() {
        return repository.findAll();
    }

    @Override
    public Optional<RevisionCalidad> listarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<RevisionCalidad> listarPorCosecha(Long idCosecha) {
        return repository.findByIdCosecha(idCosecha);
    }

    @Override
    public RevisionCalidad crear(RevisionCalidad revision) {
        // Resolver cosecha
        if (revision.getCosecha() != null && revision.getCosecha().getIdCosecha() != null) {
            Cosecha cosecha = cosechaRepository.findById(revision.getCosecha().getIdCosecha())
                    .orElseThrow(() -> new RuntimeException("Cosecha no encontrada con ID: "
                            + revision.getCosecha().getIdCosecha()));
            revision.setCosecha(cosecha);
        }
        // Resolver supervisor
        if (revision.getSupervisor() != null && revision.getSupervisor().getIdUsuario() != null) {
            Usuario supervisor = usuarioRepository.findById(revision.getSupervisor().getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario supervisor no encontrado con ID: "
                            + revision.getSupervisor().getIdUsuario()));
            revision.setSupervisor(supervisor);
        }
        revision.setEstado(true);
        revision.setCreatedAt(LocalDateTime.now(ZONA_LIMA));
        // HU6: Si no cumple requisitos, se notifica automáticamente al encargado
        if (!Boolean.TRUE.equals(revision.getCumpleRequisitos())) {
            revision.setNotificado(true);
        }
        return repository.save(revision);
    }

    @Override
    public RevisionCalidad editar(Long id, RevisionCalidad datos) {
        return repository.findById(id).map(r -> {
            // Resolver cosecha
            if (datos.getCosecha() != null && datos.getCosecha().getIdCosecha() != null) {
                Cosecha cosecha = cosechaRepository.findById(datos.getCosecha().getIdCosecha())
                        .orElseThrow(() -> new RuntimeException("Cosecha no encontrada"));
                r.setCosecha(cosecha);
            }
            // Resolver supervisor
            if (datos.getSupervisor() != null && datos.getSupervisor().getIdUsuario() != null) {
                Usuario supervisor = usuarioRepository.findById(datos.getSupervisor().getIdUsuario())
                        .orElseThrow(() -> new RuntimeException("Supervisor no encontrado"));
                r.setSupervisor(supervisor);
            }
            r.setCumpleRequisitos(datos.getCumpleRequisitos());
            r.setObservaciones(datos.getObservaciones());
            r.setFecha(datos.getFecha());
            // Si no cumple, notificar
            if (!Boolean.TRUE.equals(datos.getCumpleRequisitos())) {
                r.setNotificado(true);
            }
            r.setUpdatedAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(r);
        }).orElseThrow(() -> new RuntimeException("Revisión de calidad no encontrada con ID: " + id));
    }

    @Override
    public RevisionCalidad eliminar(Long id) {
        return repository.findById(id).map(r -> {
            r.setEstado(false);
            r.setDeletedAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(r);
        }).orElse(null);
    }

    @Override
    public RevisionCalidad restaurar(Long id) {
        return repository.findById(id).map(r -> {
            r.setEstado(true);
            r.setRestoredAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(r);
        }).orElse(null);
    }
}
