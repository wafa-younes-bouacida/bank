package com.bank.bank.infrastructure.driven.jpa;


import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @Column(name = "iduser")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idUser;
    @Column(name = "login", length = 25, nullable = false, unique = true)
    private String login;
    @Column(name = "password", length = 255 , nullable = false)
    private String password;
    @Column(name = "clientid" , nullable = false)
    private String clientId;

    public UserEntity() {

    }

    public void setId(int idUser) {
        this.idUser = idUser;
    }
    public void setLogin(String login) {
        this.login = login;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public void setClientId(String clientId) {
        this.clientId = clientId;

    }
    public int getIdUser() {
        return idUser;
    }
    public String getLogin() {
        return login;
    }
    public String getPassword() {
        return password;

    }

    public String getClientId() {
        return clientId;
    }
}
