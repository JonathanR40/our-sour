package cl.oursour.backend.service;

import cl.oursour.backend.dto.RecetaResponse;
import cl.oursour.backend.repository.RecetaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;

    public RecetaService(RecetaRepository recetaRepository) {
        this.recetaRepository = recetaRepository;
    }

    // La compatibilidad con "mis ingredientes" se calcula en la app (util/Compatibilidad.kt),
    // porque "mis ingredientes" se guarda en Room, en el teléfono.
    @Transactional(readOnly = true)
    public List<RecetaResponse> listar() {
        return recetaRepository.findAll(Sort.by("id")).stream().map(RecetaResponse::desde).toList();
    }
}
