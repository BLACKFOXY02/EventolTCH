package itch.tspw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import itch.tspw.model.Notificacion;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {

    // Buscar todas las notificaciones de un usuario (de la más reciente a la más antigua)
    List<Notificacion> findByUsuarioOrderByFechaEnvioDesc(String usuario);

    // Contar cuántas notificaciones no leídas tiene un usuario
    long countByUsuarioAndLeidoFalse(String usuario);
}