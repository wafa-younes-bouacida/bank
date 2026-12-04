
package com.bank.bank.infrastructure.driven.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "account")
public class AccountEntity {

    @Id
    @Column(name = "id_account", length = 30)
    public String id;

    @Column(name = "id_client", length = 30, nullable = false)
    public String clientId;

    @Column(name = "solde")
    public float solde;

    @Column(name = "type_account", length = 30)
    public String type_account;

    @Column(name = "nom_account", length = 30)
    public String nom_account;

    public AccountEntity() {}

}
