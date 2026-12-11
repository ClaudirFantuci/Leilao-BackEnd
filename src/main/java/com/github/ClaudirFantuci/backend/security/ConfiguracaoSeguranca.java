package com.github.ClaudirFantuci.backend.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class ConfiguracaoSeguranca {

    private final JwtFiltroAutenticacao jwtRequestFilter;

    @Value("${app.cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173,http://localhost:3000}")
    private String origensCors;

    public ConfiguracaoSeguranca(JwtFiltroAutenticacao jwtRequestFilter) {
        this.jwtRequestFilter = jwtRequestFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/autenticacao/login", "/autenticacao/cadastro",
                                "/autenticacao/recuperar", "/autenticacao/redefinir").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET,"/ws/leiloes/*","/leiloes", "/leiloes/*", "/categorias", "/arquivos/*", "/vendedores/*/feedbacks").permitAll()
                        .requestMatchers("/pessoa/**", "/perfil/**", "/pessoa-perfil/**", "/imagem/**", "/feedback/**").denyAll()
                        .requestMatchers("/pessoa/**", "/perfil/**", "/pessoa-perfil/**", "/pagamento/**").hasAuthority("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(errors -> errors
                    .authenticationEntryPoint((req,res,ex) -> erro(req,res,401,"Autenticação necessária"))
                    .accessDeniedHandler((req,res,ex) -> erro(req,res,403,"Acesso negado")))
                .headers(headers -> headers
                    .contentSecurityPolicy(policy -> policy.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                    .referrerPolicy(policy -> policy.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void erro(jakarta.servlet.http.HttpServletRequest req,jakarta.servlet.http.HttpServletResponse res,int status,String mensagem) throws java.io.IOException {
        res.setStatus(status);res.setContentType("application/json");res.setCharacterEncoding("UTF-8");
        new com.fasterxml.jackson.databind.ObjectMapper().findAndRegisterModules().writeValue(res.getWriter(),new com.github.ClaudirFantuci.backend.dto.ErrorResponse(status,mensagem,mensagem,req.getRequestURI(),null));
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(java.util.Arrays.stream(origensCors.split(","))
                .map(String::trim).filter(origem -> !origem.isEmpty()).toList());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
