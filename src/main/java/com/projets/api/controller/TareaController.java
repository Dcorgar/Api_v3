package com.projets.api.controller;

import com.projets.api.dto.TareaDashboardDTO;
import com.projets.api.model.Tarea;
import com.projets.api.model.Usuario; // ¡NUEVO IMPORT!
import com.projets.api.repository.TareaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder; // ¡NUEVO IMPORT!
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable; // Ya no lo usamos
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tareas")
@CrossOrigin(origins = "*")
public class TareaController {

    @Autowired
    private TareaRepository tareaRepository;

    /**
     * --- ¡ENDPOINT MODIFICADO Y SEGURO! ---
     * Endpoint para obtener las 5 próximas tareas del dashboard.
     * Ya no acepta un ID por la URL. En su lugar, obtiene el ID del
     * usuario autenticado directamente desde el token JWT.
     */
    @GetMapping("/dashboard/mis-tareas") // <-- ¡URL CAMBIADA!
    public ResponseEntity<List<TareaDashboardDTO>> getMisTareasDashboard() {

        // 1. Obtener el usuario autenticado (el que viene en el token)
        Usuario usuarioAutenticado = (Usuario) SecurityContextHolder.getContext()
                                                    .getAuthentication()
                                                    .getPrincipal();

        // 2. Usar el ID de ese usuario (¡100% seguro!)
        Integer idUsuarioSeguro = usuarioAutenticado.getId();

        // 3. Definimos el estado que queremos excluir
        final String ESTADO_EXCLUIDO = "completada";

        // 4. Llamamos al método del repositorio con el ID seguro
        List<Tarea> tareas = tareaRepository
                .findTop5ByUsuarioAsignadoIdAndEstadoNotOrderByFechaVencimientoAsc(
                        idUsuarioSeguro, ESTADO_EXCLUIDO);

        // 5. Convertimos a DTOs
        List<TareaDashboardDTO> dtos = tareas.stream()
                .map(TareaDashboardDTO::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * --- ¡ENDPOINT ANTIGUO ELIMINADO! ---
     * El método 'getTareasDashboard(@PathVariable Integer idUsuario)'
     * se ha eliminado para cerrar el agujero de seguridad IDOR.
     */
}