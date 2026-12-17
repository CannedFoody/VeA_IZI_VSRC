package eu.virac.vea_izi_vsrc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import eu.virac.vea_izi_vsrc.service.IHomeService;

@Controller
@RequestMapping("/home")
public class HomeController {

	@Autowired
	private IHomeService homeService;

	// localhost:8080/home
	@GetMapping
	public String home(Authentication authentication, Model model) {
		try {
			model.addAllAttributes(homeService.getHomeData(authentication.getName()));
			return "home-page";
		} catch (Exception e) {
			model.addAttribute("package", e.getMessage());
			return "error-page";
		}
	}
}