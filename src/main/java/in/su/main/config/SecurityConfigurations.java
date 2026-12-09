package in.su.main.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import in.su.main.security_service.CustomUserDetailService;

@Configuration
@EnableWebSecurity
public class SecurityConfigurations {
	
	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	@Bean
	public UserDetailsService getUserDetailsService() {
		return new CustomUserDetailService();
	}
	@Bean
	public DaoAuthenticationProvider AuthProvider() {
		DaoAuthenticationProvider provider=new DaoAuthenticationProvider(getUserDetailsService());
		provider.setPasswordEncoder(passwordEncoder());
		return provider;
	}
	@Bean
	public SecurityFilterChain costomizeFilterChain(HttpSecurity httpsec) throws Exception {
		httpsec.csrf(Customizer->Customizer.disable());
		httpsec.authorizeHttpRequests(httpObj->httpObj
				.requestMatchers("/",
						"/loginPage",
						"/register",
						"/CSS/**",
						"/videos/**",
						"/images/**"
						).permitAll()
				.anyRequest().authenticated()
				);
		//httpsec.httpBasic(Customizer.withDefaults());
		httpsec.formLogin(Customizer->Customizer.loginPage("/loginPage")
				.loginProcessingUrl("/login")
				.defaultSuccessUrl("/ImageUploadPage")
				//.failureUrl("/invalid")
				.permitAll()
				);
		httpsec.logout(logout -> logout
				.logoutSuccessUrl("/loginPage?logout")
				.permitAll()
				);
		return httpsec.build();
	}
}
