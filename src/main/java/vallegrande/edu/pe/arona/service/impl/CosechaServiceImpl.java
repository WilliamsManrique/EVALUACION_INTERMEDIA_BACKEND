package vallegrande.edu.pe.arona.service.impl;

import vallegrande.edu.pe.arona.model.Campo;
import vallegrande.edu.pe.arona.model.Cosecha;
import vallegrande.edu.pe.arona.model.Cultivo;
import vallegrande.edu.pe.arona.model.Usuario;
import vallegrande.edu.pe.arona.repository.CampoRepository;
import vallegrande.edu.pe.arona.repository.CosechaRepository;
import vallegrande.edu.pe.arona.repository.CultivoRepository;
import vallegrande.edu.pe.arona.repository.UsuarioRepository;
import vallegrande.edu.pe.arona.service.CosechaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CosechaServiceImpl implements CosechaService {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    @Autowired
    private CosechaRepository repository;

    @Autowired
    private CampoRepository campoRepository;

    @Autowired
    private CultivoRepository cultivoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public List<Cosecha> listarTodos() {
        return repository.findAll();
    }

    @Override
    public Optional<Cosecha> listarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Cosecha> listarPorEstado(Boolean estado) {
        return repository.findByEstado(estado);
    }

    @Override
    public List<Map<String, Object>> obtenerResumen() {
        // Resumen agrupado por tipo de cultivo
        List<Cosecha> cosechas = repository.findByEstado(true);
        Map<String, List<Cosecha>> porTipo = cosechas.stream()
                .collect(Collectors.groupingBy(Cosecha::getTipoCultivo));

        List<Map<String, Object>> resumen = new ArrayList<>();
        porTipo.forEach((tipo, lista) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("tipoCultivo", tipo);
            item.put("totalCosechas", lista.size());
            item.put("totalKg", lista.stream()
                    .map(Cosecha::getCantidadKg)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            item.put("totalUnidades", lista.stream()
                    .map(Cosecha::getCantidadUnidades)
                    .filter(Objects::nonNull)
                    .reduce(0, Integer::sum));
            resumen.add(item);
        });
        return resumen;
    }

    @Override
    public Cosecha crear(Cosecha cosecha) {
        // Validar que el campo existe
        if (cosecha.getCampo() != null && cosecha.getCampo().getIdCampo() != null) {
            Campo campo = campoRepository.findById(cosecha.getCampo().getIdCampo())
                    .orElseThrow(() -> new RuntimeException("Campo no encontrado con ID: "
                            + cosecha.getCampo().getIdCampo()));
            cosecha.setCampo(campo);
        }
        // Resolver cultivo
        if (cosecha.getCultivo() != null && cosecha.getCultivo().getIdCultivo() != null) {
            Cultivo cultivo = cultivoRepository.findById(cosecha.getCultivo().getIdCultivo())
                    .orElseThrow(() -> new RuntimeException("Cultivo no encontrado con ID: "
                            + cosecha.getCultivo().getIdCultivo()));
            cosecha.setCultivo(cultivo);
        }
        // Resolver usuario
        if (cosecha.getUsuario() != null && cosecha.getUsuario().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(cosecha.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: "
                            + cosecha.getUsuario().getIdUsuario()));
            cosecha.setUsuario(usuario);
        }
        cosecha.setEstado(true);
        cosecha.setCreatedAt(LocalDateTime.now(ZONA_LIMA));
        return repository.save(cosecha);
    }

    @Override
    public Cosecha editar(Long id, Cosecha datos) {
        return repository.findById(id).map(c -> {
            c.setFecha(datos.getFecha());
            // Resolver campo
            if (datos.getCampo() != null && datos.getCampo().getIdCampo() != null) {
                Campo campo = campoRepository.findById(datos.getCampo().getIdCampo())
                        .orElseThrow(() -> new RuntimeException("Campo no encontrado"));
                c.setCampo(campo);
            }
            // Resolver cultivo
            if (datos.getCultivo() != null && datos.getCultivo().getIdCultivo() != null) {
                Cultivo cultivo = cultivoRepository.findById(datos.getCultivo().getIdCultivo())
                        .orElseThrow(() -> new RuntimeException("Cultivo no encontrado"));
                c.setCultivo(cultivo);
            }
            // Resolver usuario
            if (datos.getUsuario() != null && datos.getUsuario().getIdUsuario() != null) {
                Usuario usuario = usuarioRepository.findById(datos.getUsuario().getIdUsuario())
                        .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                c.setUsuario(usuario);
            }
            c.setCantidadKg(datos.getCantidadKg());
            c.setCantidadUnidades(datos.getCantidadUnidades());
            c.setTipoCultivo(datos.getTipoCultivo());
            c.setObservaciones(datos.getObservaciones());
            c.setUpdatedAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(c);
        }).orElseThrow(() -> new RuntimeException("Cosecha no encontrada"));
    }

    @Override
    public Cosecha eliminar(Long id) {
        return repository.findById(id).map(c -> {
            c.setEstado(false);
            c.setDeletedAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(c);
        }).orElse(null);
    }

    @Override
    public Cosecha restaurar(Long id) {
        return repository.findById(id).map(c -> {
            c.setEstado(true);
            c.setRestoredAt(LocalDateTime.now(ZONA_LIMA));
            return repository.save(c);
        }).orElse(null);
    }
}
