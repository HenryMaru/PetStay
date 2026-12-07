package br.com.petstay.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Usuário do sistema. A senha é armazenada apenas como hash SHA-256 com salt.
 */
@Entity
@Table(name = "usuario")
public class Usuario implements Identificavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String login;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "senha_hash", nullable = false, length = 64)
    private String senhaHash;

    @Column(nullable = false, length = 32)
    private String salt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Perfil perfil;

    public Usuario() {
    }

    public Usuario(String login, String nome, String senhaHash, String salt, Perfil perfil) {
        this.login = login;
        this.nome = nome;
        this.senhaHash = senhaHash;
        this.salt = salt;
        this.perfil = perfil;
    }

    public boolean isAdministrador() {
        return perfil == Perfil.ADMINISTRADOR;
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getNome() {
        return nome;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public String getSalt() {
        return salt;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    @Override
    public String toString() {
        return nome;
    }
}
