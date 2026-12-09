package com.senamora.repository;

import com.senamora.Entitys.Curtida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurtidaRepository extends JpaRepository<Curtida, Long> {

    Curtida findByUsuarioIdAndAlvoId(Long usuarioId, Long alvoId);

    List<Curtida> findByUsuarioId(Long usuarioId);

    void deleteByUsuarioIdOrAlvoId(Long usuarioId, Long alvoId);
}
