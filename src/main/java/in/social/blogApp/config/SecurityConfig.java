package in.social.blogApp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // only logged in authors and admins can write posts
                        .requestMatchers("/posts/new", "/posts/create",
                                "/posts/edit/**", "/posts/update/**", "/posts/delete/**")
                        .hasAnyRole("AUTHOR", "ADMIN")
                        // comments can be changed only by logged in users
                        // (the controller checks that it is their own post)
                        .requestMatchers("/comments/update/**", "/comments/delete/**")
                        .authenticated()
                        // everything else (list, view post, add comment, login, register) is public
                        .anyRequest().permitAll())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/home", true))
                .logout(logout -> logout
                        .logoutSuccessUrl("/home"));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
