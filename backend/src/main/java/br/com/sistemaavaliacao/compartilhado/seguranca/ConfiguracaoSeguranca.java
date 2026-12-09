package br.com.sistemaavaliacao.compartilhado.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * Regras de acesso às rotas HTTP.
 *
 * <p><b>Conceito — SecurityFilterChain:</b> o Spring Security funciona como uma corrente de
 * filtros que roda <i>antes</i> dos controllers. Aqui dizemos quais URLs são públicas e quais
 * exigem login. Qualquer rota não listada exige autenticação ("fechado por padrão").
 *
 * <p>Estado atual (T-02): ainda não existe login — ele chega na T-11, que vai adicionar o
 * filtro do JWT em cookie. Até lá, as rotas do admin respondem 401.
 */
@Configuration
public class ConfiguracaoSeguranca {

    @Bean
    SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
                // API sem sessão no servidor: cada requisição se autentica sozinha (JWT, na T-11).
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // CSRF clássico depende de sessão; a proteção será cookie SameSite=Strict +
                // header X-Requested-With (docs/api.md, seção 2), implementada na T-11.
                .csrf(csrf -> csrf.disable())
                // Desliga a tela de login e o popup "Basic" padrão do Spring.
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(rotas -> rotas
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").permitAll()
                        .requestMatchers("/api/totem/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                // Sem login: responde 401 em vez de redirecionar para uma página de login.
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }
}
