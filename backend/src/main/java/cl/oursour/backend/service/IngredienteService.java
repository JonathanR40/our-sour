package cl.oursour.backend.service;

import cl.oursour.backend.dto.IngredienteResponse;
import cl.oursour.backend.repository.IngredienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngredienteService {

    private final IngredienteRepository ingredienteRepository;

    public IngredienteService(IngredienteRepository ingredienteRepository) {
        this.ingredienteRepository = ingredienteRepository;
    }

    public List<IngredienteResponse> listar() {
        return ingredienteRepository.findAll(Sort.by("id")).stream().map(IngredienteResponse::desde).toList();
    }
}
