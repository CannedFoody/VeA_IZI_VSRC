package eu.virac.vea_izi_vsrc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Bean
	public PasswordEncoder getEncoder() {
		PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
		return encoder;
	}
	
	@Bean
	public UserDetailsManager getUserDerailsManager() {
		SecUserDetailsManager manager = new SecUserDetailsManager();
		return manager;
	}
	
	@Bean
	public DaoAuthenticationProvider setProvider() {
		DaoAuthenticationProvider dao = new DaoAuthenticationProvider(getUserDerailsManager());
		dao.setPasswordEncoder(getEncoder());
		return dao;
	}
	
	@Bean
	public SecurityFilterChain httpPermissions(HttpSecurity http) {
		http.authorizeHttpRequests(
				auth->auth
				.requestMatchers("/error").permitAll()
				.requestMatchers("/home").authenticated()
				.requestMatchers("/admin/kpi/show/all").permitAll()
				.requestMatchers("/admin/kpi/add").hasAnyAuthority("ADMIN", "DHEAD")
				.requestMatchers("/admin/department/add").hasAuthority("ADMIN")
				.requestMatchers("/admin/task/filter").authenticated()
				.requestMatchers("/admin/kpi/update/**").authenticated()
				.requestMatchers("/admin/task/update/**").authenticated()
				.requestMatchers("/admin/**").hasAuthority("ADMIN")
				.requestMatchers("/User/**").permitAll()
				.requestMatchers("/api/**").permitAll()
				.requestMatchers("/register").permitAll()
				.requestMatchers("/admin/panel").hasAuthority("ADMIN"));
		http.formLogin(form -> form
				.loginPage("/login")
				.successHandler(new RoleBasedSuccessHandler())
				.failureUrl("/login?error")
				.permitAll());
		http.logout(logout -> logout
				.logoutSuccessUrl("/login?logout")
				.permitAll());
		
		return http.build();
	}
}
