package com.senamora.Entitys;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "preferencias")
public class Preferencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("userId")
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @JsonProperty("preferredGender")
    @Column(name = "genero_preferido", length = 20)
    private String generoPreferido;

    @JsonProperty("minAge")
    @Column(name = "idade_minima")
    private Integer idadeMinima;

    @JsonProperty("maxAge")
    @Column(name = "idade_maxima")
    private Integer idadeMaxima;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getGeneroPreferido() {
        return generoPreferido;
    }

    public void setGeneroPreferido(String generoPreferido) {
        this.generoPreferido = generoPreferido;
    }

    public Integer getIdadeMinima() {
        return idadeMinima;
    }

    public void setIdadeMinima(Integer idadeMinima) {
        this.idadeMinima = idadeMinima;
    }

    public Integer getIdadeMaxima() {
        return idadeMaxima;
    }

    public void setIdadeMaxima(Integer idadeMaxima) {
        this.idadeMaxima = idadeMaxima;
    }
}
