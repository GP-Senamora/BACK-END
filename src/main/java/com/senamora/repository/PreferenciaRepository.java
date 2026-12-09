package com.senamora.repository;

import com.senamora.Entitys.Preferencia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreferenciaRepository extends JpaRepository<Preferencia, Long> {

    Preferencia findByUsuarioId(Long usuarioId);

    void deleteByUsuarioId(Long usuarioId);
}
