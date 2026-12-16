package eu.virac.vea_izi_vsrc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import eu.virac.vea_izi_vsrc.service.IAdminPanelService;

@Controller
@RequestMapping("/admin")
public class AdminPanelController {

	@Autowired
	private IAdminPanelService adminPanelService;

	// localhost:8080/admin/panel
	@GetMapping("/panel")
	public String adminPanel(Model model) {
		try {
			model.addAttribute("stats", adminPanelService.getStats());
			return "admin-panel-page";
		} catch (Exception e) {
			model.addAttribute("package", e.getMessage());
			return "error-page";
		}
	}
}
