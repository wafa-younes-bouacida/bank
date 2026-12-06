package com.bank.bank.infrastructure.driven.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "action")
public class ActionEntity {

    @Id
    @Column(name = "id", length = 30, nullable = false)
    public String id;

    @Column(name = "nom", length = 100, nullable = false)
    public String nom;

    @Column(name = "symbole", length = 15, nullable = false, unique = true)
    public String symbole;

    @Column(name = "prix", precision = 19, scale = 6, nullable = false)
    public BigDecimal prix;

    public ActionEntity() {}
}
