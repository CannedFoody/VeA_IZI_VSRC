package eu.virac.vea_izi_vsrc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

	// localhost:8080/login
	@GetMapping("/login")
	public String loginPage() {
		return "login-page";
	}
}