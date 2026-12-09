package com.senamora.repository;

import com.senamora.Entitys.Interesse;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InteresseRepository extends JpaRepository<Interesse, Long> {

    Interesse findByNome(String nome);
}
