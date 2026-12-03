package br.com.pucminas.matriculas.config;

import br.com.pucminas.matriculas.model.Usuario;
import br.com.pucminas.matriculas.repository.AlunoRepository;
import br.com.pucminas.matriculas.repository.ProfessorRepository;
import br.com.pucminas.matriculas.repository.SecretariaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Login por sessão para alunos, professores e secretaria.
 * As permissões de cada perfil estão nas regras de authorizeHttpRequests.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .securityContext(sc -> sc.securityContextRepository(securityContextRepository()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login").permitAll()
                        // Aluno: matricular-se e cancelar
                        .requestMatchers("/api/matriculas/**").hasRole("ALUNO")
                        // Professor e secretaria: ver alunos de uma disciplina
                        .requestMatchers(HttpMethod.GET, "/api/disciplinas/*/alunos").hasAnyRole("PROFESSOR", "SECRETARIA")
                        // Consultas comuns a todos os usuários logados
                        .requestMatchers(HttpMethod.GET, "/api/auth/me", "/api/disciplinas", "/api/periodo", "/api/cursos").authenticated()
                        .requestMatchers("/api/auth/logout").authenticated()
                        // Todo o resto (cadastros, período, cobranças): secretaria
                        .requestMatchers("/api/**").hasRole("SECRETARIA")
                        .anyRequest().permitAll())
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()));
        return http.build();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /** Procura o login entre alunos, professores e secretaria. */
    @Bean
    UserDetailsService userDetailsService(AlunoRepository alunos, ProfessorRepository professores,
                                          SecretariaRepository secretarias) {
        return login -> alunos.findByLogin(login).<Usuario>map(u -> u)
                .or(() -> professores.findByLogin(login).map(u -> u))
                .or(() -> secretarias.findByLogin(login).map(u -> (Usuario) u))
                .map(UsuarioAutenticado::de)
                .orElseThrow(() -> new UsernameNotFoundException(login));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService uds, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(uds);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    /** Libera o front-end em qualquer porta do localhost. */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
