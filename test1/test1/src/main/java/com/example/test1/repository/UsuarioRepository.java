package com.example.test1.repository;

import com.example.test1.model.Habitacion;
import com.example.test1.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends  JpaRepository<Usuario,Integer> {
}
