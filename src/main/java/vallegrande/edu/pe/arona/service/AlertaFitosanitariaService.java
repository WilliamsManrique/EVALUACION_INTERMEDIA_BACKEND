package vallegrande.edu.pe.arona.service;

import vallegrande.edu.pe.arona.model.AlertaFitosanitaria;

import java.util.List;
import java.util.Optional;

public interface AlertaFitosanitariaService {
    List<AlertaFitosanitaria> listarTodos();
    Optional<AlertaFitosanitaria> listarPorId(Long id);
    List<AlertaFitosanitaria> listarPendientes();
    List<AlertaFitosanitaria> listarPorCampo(Long idCampo);
    AlertaFitosanitaria crear(AlertaFitosanitaria alerta);
    AlertaFitosanitaria editar(Long id, AlertaFitosanitaria alerta);
    AlertaFitosanitaria atender(Long id, String solucionAplicada);
    AlertaFitosanitaria eliminar(Long id);
    AlertaFitosanitaria restaurar(Long id);
}
