package eu.virac.vea_izi_vsrc.config;

import java.io.IOException;
import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RoleBasedSuccessHandler implements AuthenticationSuccessHandler {

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException {

		Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());

		String target;
		if (roles.contains("ADMIN")) {
			target = "/admin/kpi/show/all";
		} else if (roles.contains("DHEAD")) {
			target = "/admin/kpi/show/all";
		} else {
			target = "/User/kpis";
		}

		response.sendRedirect(request.getContextPath() + target);
	}
}