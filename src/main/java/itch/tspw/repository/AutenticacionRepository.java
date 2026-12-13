package itch.tspw.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import itch.tspw.model.Autenticacion;

@Repository
public interface AutenticacionRepository extends JpaRepository<Autenticacion, Integer> {
    Autenticacion findByUsername(String username);
    
    List<Autenticacion> findByRol(String rol);
}