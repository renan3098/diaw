package br.com.pucminas.matriculas.config;

import br.com.pucminas.matriculas.model.Perfil;
import br.com.pucminas.matriculas.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Usuário logado, guardado na sessão. */
public record UsuarioAutenticado(String id, String login, String senha, String nome, Perfil perfil) implements UserDetails {

    public static UsuarioAutenticado de(Usuario u) {
        return new UsuarioAutenticado(u.getId(), u.getLogin(), u.getSenha(), u.getNome(), u.getPerfil());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil));
    }

    @Override public String getPassword() { return senha; }
    @Override public String getUsername() { return login; }
}
