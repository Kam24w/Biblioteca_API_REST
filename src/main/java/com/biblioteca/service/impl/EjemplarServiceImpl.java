package com.biblioteca.service.impl;

import com.biblioteca.dto.EjemplarRequest;
import com.biblioteca.dto.EjemplarResponse;
import com.biblioteca.model.Ejemplar;
import com.biblioteca.repository.EjemplarRepository;
import com.biblioteca.service.EjemplarService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EjemplarServiceImpl implements EjemplarService {

    private final EjemplarRepository ejemplarRepository;

    public EjemplarServiceImpl(EjemplarRepository ejemplarRepository) {
        this.ejemplarRepository = ejemplarRepository;
    }

    @Override
    public EjemplarResponse crearEjemplar(EjemplarRequest request) {

        Ejemplar ejemplar = new Ejemplar();

        ejemplar.setLibroId(request.getLibroId());
        ejemplar.setCodigoEjemplar(request.getCodigoEjemplar());
        ejemplar.setUbicacion(request.getUbicacion());

        ejemplar.setEstado("DISPONIBLE");

        Ejemplar ejemplarGuardado = ejemplarRepository.save(ejemplar);

        return mapToResponse(ejemplarGuardado);
    }

    @Override
    public EjemplarResponse actualizarEjemplar(String id, EjemplarRequest request) {

        Ejemplar ejemplar = ejemplarRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado"));

        ejemplar.setLibroId(request.getLibroId());
        ejemplar.setCodigoEjemplar(request.getCodigoEjemplar());
        ejemplar.setUbicacion(request.getUbicacion());

        Ejemplar ejemplarActualizado = ejemplarRepository.save(ejemplar);

        return mapToResponse(ejemplarActualizado);
    }

    @Override
    public void eliminarEjemplar(String id) {

        if (!ejemplarRepository.existsById(id)) {
            throw new RuntimeException("Ejemplar no encontrado");
        }

        ejemplarRepository.deleteById(id);
    }

    @Override
    public EjemplarResponse consultarEjemplar(String id) {

        Ejemplar ejemplar = ejemplarRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado"));

        return mapToResponse(ejemplar);
    }

    @Override
    public List<EjemplarResponse> listarEjemplares() {

        return ejemplarRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private EjemplarResponse mapToResponse(Ejemplar ejemplar) {

        return new EjemplarResponse(
                ejemplar.getId(),
                ejemplar.getLibroId(),
                ejemplar.getCodigoEjemplar(),
                ejemplar.getEstado(),
                ejemplar.getUbicacion()
        );
    }
}