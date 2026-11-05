package br.com.pucminas.aluguelcarros.config;

import br.com.pucminas.aluguelcarros.model.Perfil;
import br.com.pucminas.aluguelcarros.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Usuário logado, guardado na sessão. */
public record UsuarioAutenticado(Long id, String login, String senha, Perfil perfil) implements UserDetails {

    public static UsuarioAutenticado de(Usuario u) {
        return new UsuarioAutenticado(u.getId(), u.getLogin(), u.getSenha(), u.getPerfil());
    }

    public boolean isAgente() { return perfil == Perfil.AGENTE; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil));
    }

    @Override public String getPassword() { return senha; }
    @Override public String getUsername() { return login; }
}
