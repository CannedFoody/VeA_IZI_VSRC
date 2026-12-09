package eu.virac.vea_izi_vsrc.controller;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import eu.virac.vea_izi_vsrc.model.Department;
import eu.virac.vea_izi_vsrc.model.security.RegisterForm;
import eu.virac.vea_izi_vsrc.service.ICRUDDepartmentService;
import eu.virac.vea_izi_vsrc.service.IRegistrationService;

@Controller
public class RegisterController {

	@Autowired
	private IRegistrationService registrationService;

	@Autowired
	private ICRUDDepartmentService departmentService;

	// localhost:8080/register
	@GetMapping("/register")
	public String registerGet(Model model) {
		model.addAttribute("registerForm", new RegisterForm());
		addDepartments(model);
		return "register-page";
	}

	@PostMapping("/register")
	public String registerPost(@ModelAttribute("registerForm") RegisterForm form, Model model) {
		try {
			registrationService.register(form);
			return "redirect:/login?registered";
		} catch (Exception e) {
			model.addAttribute("error", e.getMessage());
			addDepartments(model);
			return "register-page";
		}
	}

	private void addDepartments(Model model) {
        try {
            model.addAttribute("departments", departmentService.getAllDepartments());
        }
        catch (Exception e) {
            model.addAttribute("departments", new ArrayList<Department>());
        }
    }
}