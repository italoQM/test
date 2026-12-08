package pe.utp.sanroque.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/css/**", "/error", "/error/**").permitAll()
                .requestMatchers("/pedidos/nuevo", "/pedidos/mis-pedidos").hasAnyRole("VENDEDOR", "DISTRIBUIDOR")
                .requestMatchers(HttpMethod.POST, "/pedidos").hasAnyRole("VENDEDOR", "DISTRIBUIDOR")
                .requestMatchers("/pedidos/confirmar", "/pedidos/confirmar/**").hasRole("ALMACEN")
                .requestMatchers(HttpMethod.POST, "/stock/planta/ingreso").hasAnyRole("ALMACEN", "PRODUCCION")
                .requestMatchers("/stock/planta").hasAnyRole("ALMACEN", "LOGISTICA", "PRODUCCION")
                .requestMatchers("/despachos/**").hasRole("LOGISTICA")
                .requestMatchers("/devoluciones/**").hasAnyRole("VENDEDOR", "DISTRIBUIDOR", "LOGISTICA")
                .requestMatchers("/reportes").hasAnyRole("ALMACEN", "LOGISTICA", "PRODUCCION")
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll())
            .logout(l -> l
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }
}
