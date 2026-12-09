package com.senamora.Entitys;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "match",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_1_id", "usuario_2_id"}))
public class match {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_1_id", nullable = false)
    private Long usuario1Id;

    @Column(name = "usuario_2_id", nullable = false)
    private Long usuario2Id;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuario1Id() {
        return usuario1Id;
    }

    public void setUsuario1Id(Long usuario1Id) {
        this.usuario1Id = usuario1Id;
    }

    public Long getUsuario2Id() {
        return usuario2Id;
    }

    public void setUsuario2Id(Long usuario2Id) {
        this.usuario2Id = usuario2Id;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }
}
