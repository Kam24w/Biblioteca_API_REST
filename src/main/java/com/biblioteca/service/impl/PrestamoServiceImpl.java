package com.biblioteca.service.impl;

import com.biblioteca.dto.PrestamoRequest;
import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.model.Ejemplar;
import com.biblioteca.model.Prestamo;
import com.biblioteca.repository.EjemplarRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.service.PrestamoService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrestamoServiceImpl implements PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final EjemplarRepository ejemplarRepository;

    public PrestamoServiceImpl(
            PrestamoRepository prestamoRepository,
            EjemplarRepository ejemplarRepository
    ) {
        this.prestamoRepository = prestamoRepository;
        this.ejemplarRepository = ejemplarRepository;
    }

    @Override
    public PrestamoResponse crearPrestamo(PrestamoRequest request) {

        Ejemplar ejemplar = ejemplarRepository.findById(request.getEjemplarId())
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado"));

        if (!ejemplar.getEstado().equals("DISPONIBLE")) {
            throw new RuntimeException("El ejemplar no está disponible");
        }

        ejemplar.setEstado("PRESTADO");

        ejemplarRepository.save(ejemplar);

        Prestamo prestamo = new Prestamo();

        prestamo.setUsuarioId(request.getUsuarioId());
        prestamo.setEjemplarId(request.getEjemplarId());
        prestamo.setFechaPrestamo(request.getFechaPrestamo());
        prestamo.setFechaDevolucionEsperada(request.getFechaDevolucionEsperada());

        prestamo.setEstado("ACTIVO");

        Prestamo prestamoGuardado = prestamoRepository.save(prestamo);

        return mapToResponse(prestamoGuardado);
    }

    @Override
    public PrestamoResponse devolverPrestamo(String id) {

        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));

        Ejemplar ejemplar = ejemplarRepository.findById(prestamo.getEjemplarId())
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado"));

        ejemplar.setEstado("DISPONIBLE");

        ejemplarRepository.save(ejemplar);

        prestamo.setEstado("DEVUELTO");

        Prestamo prestamoActualizado = prestamoRepository.save(prestamo);

        return mapToResponse(prestamoActualizado);
    }

    @Override
    public List<PrestamoResponse> listarPrestamos() {

        return prestamoRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PrestamoResponse consultarPrestamo(String id) {

        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));

        return mapToResponse(prestamo);
    }

    private PrestamoResponse mapToResponse(Prestamo prestamo) {

        return new PrestamoResponse(
                prestamo.getId(),
                prestamo.getUsuarioId(),
                prestamo.getEjemplarId(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucionEsperada(),
                prestamo.getEstado()
        );
    }
}