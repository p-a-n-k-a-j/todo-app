package com.pankaj.todoapp.security;

import com.pankaj.todoapp.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

//@Component hata do — because CustomUserDetails ko manually create karte ho UserDetailsService ke andar.
public class CustomUserDetails implements UserDetails {
    private final User user;
    public CustomUserDetails(User user){
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_"+ user.getRole()));
    }

    @Override
    public String getPassword() {
        return this.user.getPassword();
    }

    @Override
    public String getUsername() {
        return this.user.getEmail();
    }

    public Long getId(){
        return user.getId();
    }

    public String getRealName(){
        return this.user.getUsername();
    }

    public String getEmail(){
        return this.user.getEmail();
    }
    public boolean isActive(){
        return this.user.isActive();
    }
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.isActive(); // your active field
    }
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}
