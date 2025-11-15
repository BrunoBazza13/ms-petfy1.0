package br.com.petfy.ms_authentication.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "Users")
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    private String login;

    private String password;

    private UserRole role;


    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean accountVerified = false; // (Step 3)

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean loginDisabled = false; // (Step 3)

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<SecureToken> tokens = new HashSet<>(); // (Step 3)

    // --- CAMPOS 'AUDITABLE' (STEP 3) ---
    @CreatedDate
    @Column(nullable = true, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = true)
    private LocalDateTime updatedAt;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean profilePending = false;

    public Usuario(String login, String encryptedPassword, UserRole role) {
        this.login = login; // MUDANÇA 2
        this.password = encryptedPassword;
        this.role = role;
        // Padrões de registro

    }

    public Usuario(){

    }


    public Usuario(@NotBlank(message = "Email é obrigatório") @Email(message = "Formato de email inválido") String email, String encode) {
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if(this.role == UserRole.ADMIN) return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_USER"));
        else return List.of(new SimpleGrantedAuthority("ROLE_USER")); //verificar a ruler do tutor
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isAccountVerified() {
        return accountVerified;
    }

    public void setAccountVerified(boolean accountVerified) {
        this.accountVerified = accountVerified;
    }

    public boolean isLoginDisabled() {
        return loginDisabled;
    }

    public void setLoginDisabled(boolean loginDisabled) {
        this.loginDisabled = loginDisabled;
    }

    public Set<SecureToken> getTokens() {
        return tokens;
    }

    public void setTokens(Set<SecureToken> tokens) {
        this.tokens = tokens;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }


    @Override
    public boolean isEnabled() {
        // Esta é a lógica de verificação
        return this.accountVerified;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !this.loginDisabled;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Deixamos como true por padrão
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Deixamos como true por padrão
    }

    public boolean isProfilePending() {
        return profilePending;
    }

    public void setProfilePending(boolean profilePending) {
        this.profilePending = profilePending;
    }
}
