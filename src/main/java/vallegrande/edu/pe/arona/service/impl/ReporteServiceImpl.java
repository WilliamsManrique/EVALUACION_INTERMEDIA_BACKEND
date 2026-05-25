package vallegrande.edu.pe.arona.service.impl;

import vallegrande.edu.pe.arona.model.Cosecha;
import vallegrande.edu.pe.arona.repository.CosechaRepository;
import vallegrande.edu.pe.arona.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio de reportes de producción.
 * HU9: Provee datos agregados (JSON) para que el frontend genere gráficos.
 * Nota: El reporte de exportación fue eliminado junto con el módulo de Envíos.
 */
@Service
public class ReporteServiceImpl implements ReporteService {

    @Autowired
    private CosechaRepository cosechaRepository;

    @Override
    public Map<String, Object> obtenerReporteProduccion(LocalDate fechaInicio, LocalDate fechaFin) {
        List<Cosecha> cosechas = cosechaRepository.findByFechaBetween(fechaInicio, fechaFin);

        Map<String, Object> reporte = new LinkedHashMap<>();
        reporte.put("periodo", Map.of("inicio", fechaInicio.toString(), "fin", fechaFin.toString()));
        reporte.put("totalCosechas", cosechas.size());
        reporte.put("totalKg", cosechas.stream()
                .map(Cosecha::getCantidadKg)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // Desglose por tipo de cultivo
        Map<String, List<Cosecha>> porTipo = cosechas.stream()
                .collect(Collectors.groupingBy(Cosecha::getTipoCultivo));

        List<Map<String, Object>> desglose = new ArrayList<>();
        porTipo.forEach((tipo, lista) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("tipoCultivo", tipo);
            item.put("cantidadCosechas", lista.size());
            item.put("totalKg", lista.stream()
                    .map(Cosecha::getCantidadKg)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            // Desglose por campo
            item.put("campos", lista.stream()
                    .filter(c -> c.getCampo() != null)
                    .collect(Collectors.groupingBy(
                            c -> c.getCampo().getNombre(),
                            Collectors.counting()
                    )));
            desglose.add(item);
        });
        reporte.put("desglosePorTipo", desglose);

        return reporte;
    }
}
