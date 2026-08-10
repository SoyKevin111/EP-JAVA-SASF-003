package com.microservicelab.accounting.repository;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;

import com.microservicelab.accounting.model.Asiento;
import com.microservicelab.accounting.model.AsientoId;

// El id (AsientoId) es compuesto, por eso PanacheRepositoryBase en vez de
// PanacheRepository (que asume id de tipo Long).
@ApplicationScoped
public class AsientoRepository implements PanacheRepositoryBase<Asiento, AsientoId> {

    // El id de asiento es incremental pero se resetea a 1 cada día: el
    // próximo id de hoy es max(id) para la fecha de hoy, +1.
    public int nextIdFor(LocalDate fecha) {
        Integer max = getEntityManager()
                .createQuery("select max(a.id.id) from Asiento a where a.id.fecha = :fecha", Integer.class)
                .setParameter("fecha", fecha)
                .getSingleResult();
        return max == null ? 1 : max + 1;
    }

    public List<Asiento> buscar(LocalDate fecha, Long dptoId, String descripcion) {
        StringBuilder query = new StringBuilder("1 = 1");
        Parameters params = new Parameters();

        if (fecha != null) {
            query.append(" and id.fecha = :fecha");
            params = params.and("fecha", fecha);
        }
        if (dptoId != null) {
            query.append(" and dptoId = :dptoId");
            params = params.and("dptoId", dptoId);
        }
        if (descripcion != null && !descripcion.isBlank()) {
            query.append(" and lower(descripcion) like :descripcion");
            params = params.and("descripcion", "%" + descripcion.toLowerCase() + "%");
        }

        return find(query.toString(), params).list();
    }
}
