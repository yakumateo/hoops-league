package com.hoopsleague.infrastructure.persistence;

import com.hoopsleague.application.shared.DocumentoYaActivoException;
import com.hoopsleague.application.shared.NombreEquipoDuplicadoException;
import com.hoopsleague.domain.equipo.DorsalOcupadoException;
import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.EquipoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador del puerto {@link EquipoRepository} sobre Spring Data JPA. Guarda el equipo entero
 * (raíz + roster) y traduce las violaciones de índice único de Postgres a excepciones de dominio:
 * la verificación en memoria es optimista y la base es la que realmente serializa las carreras.
 * Sin esta traducción, una colisión bajo concurrencia saldría como 500 en vez del 409 correcto.
 */
@Repository
@Transactional
class EquipoRepositoryAdapter implements EquipoRepository {

    private final EquipoJpaRepository equipos;
    private final JugadorJpaRepository jugadores;
    private final EquipoMapper mapper;

    EquipoRepositoryAdapter(EquipoJpaRepository equipos, JugadorJpaRepository jugadores, EquipoMapper mapper) {
        this.equipos = equipos;
        this.jugadores = jugadores;
        this.mapper = mapper;
    }

    @Override
    public Equipo guardar(Equipo equipo) {
        EquipoEntity existente = equipos.findById(equipo.id()).orElse(null);
        EquipoEntity entity = mapper.toEntity(equipo, existente);
        try {
            EquipoEntity guardado = equipos.saveAndFlush(entity);
            return mapper.toDomain(guardado);
        } catch (DataIntegrityViolationException e) {
            throw traducir(e, equipo);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Equipo> buscarPorId(UUID id) {
        return equipos.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipo> buscarTodos() {
        return equipos.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existePorNombre(String nombre) {
        return equipos.existsByNombre(nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeDocumentoActivo(String documento) {
        return jugadores.existsByDocumentoAndActivoTrue(documento);
    }

    /** Mapea el nombre del constraint violado al 409 de dominio que le corresponde. */
    private RuntimeException traducir(DataIntegrityViolationException e, Equipo equipo) {
        String causa = e.getMostSpecificCause().getMessage();
        String detalle = causa == null ? "" : causa.toLowerCase();
        if (detalle.contains("uq_jugadores_equipo_dorsal_activo")) {
            return new DorsalOcupadoException();
        }
        if (detalle.contains("uq_jugadores_documento_activo")) {
            return new DocumentoYaActivoException();
        }
        if (detalle.contains("uq_equipos_nombre")) {
            return new NombreEquipoDuplicadoException(equipo.nombre());
        }
        return e; // un fallo de integridad no previsto: que suba tal cual
    }
}
