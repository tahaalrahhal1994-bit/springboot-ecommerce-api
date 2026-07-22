package com.store.ecommerce;

import com.store.ecommerce.entities.Role;
import com.store.ecommerce.repositories.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class EcommerceApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcommerceApplication.class, args);
	}



	@Bean
	public CommandLineRunner createDefaultRoles(
			RoleRepository roleRepository
	) {
		return args -> {
			roleRepository.findByName("CUSTOMER")
					.orElseGet(() ->
							roleRepository.save(new Role("CUSTOMER"))
					);

			roleRepository.findByName("ADMIN")
					.orElseGet(() ->
							roleRepository.save(new Role("ADMIN"))
					);
		};
	}
}