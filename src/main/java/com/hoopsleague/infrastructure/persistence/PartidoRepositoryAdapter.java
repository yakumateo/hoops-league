package com.hoopsleague.infrastructure.persistence;

import com.hoopsleague.domain.partido.EstadoPartido;
import com.hoopsleague.domain.partido.Partido;
import com.hoopsleague.domain.partido.PartidoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Adaptador del puerto {@link PartidoRepository} sobre Spring Data JPA. */
@Repository
class PartidoRepositoryAdapter implements PartidoRepository {

    private final PartidoJpaRepository partidos;
    private final PartidoMapper mapper;

    PartidoRepositoryAdapter(PartidoJpaRepository partidos, PartidoMapper mapper) {
        this.partidos = partidos;
        this.mapper = mapper;
    }

    @Override
    public Partido guardar(Partido partido) {
        PartidoEntity existente = partidos.findById(partido.id()).orElse(null);
        PartidoEntity entity = mapper.toEntity(partido, existente);
        return mapper.toDomain(partidos.save(entity));
    }

    @Override
    public Optional<Partido> buscarPorId(UUID id) {
        return partidos.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Partido> buscarTodos() {
        return partidos.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Partido> buscarFinalizados() {
        return partidos.findByEstado(EstadoPartido.FINALIZADO).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existePartidoParaEquipoEnFecha(UUID equipoId, LocalDate fecha) {
        return partidos.existePartidoParaEquipoEnFecha(equipoId, fecha);
    }
}
