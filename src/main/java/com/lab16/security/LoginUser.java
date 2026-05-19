package com.lab16.security;

import java.util.Collection;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Security component for login user handling.
 */
@Data
@AllArgsConstructor
public class LoginUser implements UserDetails {

    private Long userId;
    private String username;
    private String role;

    /**
     * Returns authorities.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    /**
     * Returns password.
     */
    @Override
    public String getPassword() {
        return "";
    }

    /**
     * Handles the is account non expired flow.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Handles the is account non locked flow.
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Handles the is credentials non expired flow.
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Handles the is enabled flow.
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
