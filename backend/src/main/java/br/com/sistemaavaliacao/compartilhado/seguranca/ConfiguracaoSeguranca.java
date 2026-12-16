package br.com.sistemaavaliacao.compartilhado.seguranca;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.util.WebUtils;

import jakarta.servlet.http.Cookie;

/**
 * Regras de acesso às rotas HTTP e peças da autenticação do admin.
 *
 * <p><b>Conceito — SecurityFilterChain:</b> o Spring Security é uma corrente de filtros que
 * roda <i>antes</i> dos controllers. Aqui dizemos quais URLs são públicas, quais exigem login
 * e quais exigem um papel específico. Rota não listada exige login ("fechado por padrão").
 *
 * <p><b>Conceito — @Bean:</b> um método {@code @Bean} cria um objeto que o Spring passa a
 * gerenciar e injetar onde for pedido (ex.: o {@link PasswordEncoder} usado no login).
 *
 * <p>Como a sessão funciona (docs/arquitetura.md, "Segurança"):
 * <ol>
 *   <li>o login gera um JWT ({@link ServicoDeToken}) e o devolve num cookie HttpOnly
 *       ({@link CookieDeSessao});</li>
 *   <li>nas requisições seguintes, o "Resource Server" do Spring lê o token do cookie
 *       ({@link #leitorDoTokenNoCookie()}), confere assinatura e validade, e transforma a
 *       claim {@code papel} em permissão ({@code ROLE_ADMIN} / {@code ROLE_GERENTE}).</li>
 * </ol>
 */
@Configuration
@EnableConfigurationProperties(PropriedadesSeguranca.class)
public class ConfiguracaoSeguranca {

    static final String ROTA_LOGIN = "/api/admin/auth/login";

    @Bean
    SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
                // API sem sessão no servidor: cada requisição se autentica pelo token.
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // O CSRF "clássico" do Spring depende de sessão. Usamos SameSite=Strict +
                // cabeçalho X-Requested-With (FiltroCabecalhoAjax) no lugar dele.
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(new FiltroCabecalhoAjax(), CsrfFilter.class)
                .cors(cors -> { }) // usa o bean corsConfigurationSource abaixo
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(rotas -> rotas
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").permitAll()
                        .requestMatchers("/api/totem/**").permitAll()
                        .requestMatchers(HttpMethod.POST, ROTA_LOGIN).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/admin/auth/logout").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Gestão de usuários: só ADMIN (GERENTE recebe 403)
                        .requestMatchers("/api/admin/usuarios/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "GERENTE")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(servidor -> servidor
                        .bearerTokenResolver(leitorDoTokenNoCookie())
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorDePapeis()))
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                // Sem login: 401 (em vez de redirecionar para uma página de login).
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }

    /**
     * Onde procurar o token: no cookie "sessao", e só nas rotas do admin.
     * No login e no logout ignoramos o cookie: um token vencido não pode impedir
     * a pessoa de entrar de novo nem de sair.
     */
    static BearerTokenResolver leitorDoTokenNoCookie() {
        return requisicao -> {
            String uri = requisicao.getRequestURI();
            if (!uri.startsWith("/api/admin/") || uri.startsWith("/api/admin/auth/log")) {
                return null;
            }
            Cookie cookie = WebUtils.getCookie(requisicao, CookieDeSessao.NOME);
            return (cookie == null || cookie.getValue().isBlank()) ? null : cookie.getValue();
        };
    }

    /** Converte a claim "papel" do token em permissão do Spring ("ADMIN" → "ROLE_ADMIN"). */
    static JwtAuthenticationConverter conversorDePapeis() {
        JwtGrantedAuthoritiesConverter papeis = new JwtGrantedAuthoritiesConverter();
        papeis.setAuthoritiesClaimName(ServicoDeToken.CLAIM_PAPEL);
        papeis.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(papeis);
        return conversor;
    }

    @Bean
    JwtEncoder codificadorJwt(PropriedadesSeguranca propriedades) {
        return NimbusJwtEncoder.withSecretKey(chave(propriedades)).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtDecoder decodificadorJwt(PropriedadesSeguranca propriedades) {
        // O decoder confere a assinatura e a data de expiração ("exp") automaticamente.
        return NimbusJwtDecoder.withSecretKey(chave(propriedades)).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /**
     * <b>Conceito — BCrypt:</b> guardamos só o "hash" da senha, nunca a senha.
     * O BCrypt é lento de propósito e usa um "sal" aleatório, o que torna inviável
     * descobrir senhas por tentativa mesmo se o banco vazar.
     */
    @Bean
    PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }

    /**
     * CORS: só é necessário quando o frontend roda em outro endereço e chama a API direto.
     * Com o proxy do Vite (recomendado em dev) a lista fica vazia e nada é liberado.
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource(PropriedadesSeguranca propriedades) {
        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        if (!propriedades.corsOrigens().isEmpty()) {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedOrigins(propriedades.corsOrigens());
            config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
            config.setAllowedHeaders(List.of("Content-Type", FiltroCabecalhoAjax.CABECALHO));
            config.setAllowCredentials(true);
            fonte.registerCorsConfiguration("/api/**", config);
        }
        return fonte;
    }

    private static SecretKey chave(PropriedadesSeguranca propriedades) {
        return new SecretKeySpec(propriedades.jwtSegredo().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
