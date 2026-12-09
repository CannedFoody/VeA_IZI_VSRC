package eu.virac.vea_izi_vsrc.model.security;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterForm {
	private String username;
	private String password;
	private String confirmPassword;
	private String name;
	private String surname;
	private String email;
	private String role;
	private Long departmentId;
}