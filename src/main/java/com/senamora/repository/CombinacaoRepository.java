package com.senamora.repository;

import com.senamora.Entitys.match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CombinacaoRepository extends JpaRepository<match, Long> {

    boolean existsByUsuario1IdAndUsuario2Id(Long usuario1Id, Long usuario2Id);

    List<match> findByUsuario1IdOrUsuario2IdOrderByCriadoEmDesc(Long usuario1Id, Long usuario2Id);

    void deleteByUsuario1IdOrUsuario2Id(Long usuario1Id, Long usuario2Id);
}
