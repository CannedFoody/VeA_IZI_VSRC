package eu.virac.vea_izi_vsrc.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import eu.virac.vea_izi_vsrc.model.Department;
import eu.virac.vea_izi_vsrc.model.User;
import eu.virac.vea_izi_vsrc.model.security.RegisterForm;
import eu.virac.vea_izi_vsrc.model.security.SecAuthority;
import eu.virac.vea_izi_vsrc.model.security.SecUser;
import eu.virac.vea_izi_vsrc.repo.IDepartmentRepo;
import eu.virac.vea_izi_vsrc.repo.IUserRepo;
import eu.virac.vea_izi_vsrc.repo.security.ISecAuthorityRepo;
import eu.virac.vea_izi_vsrc.repo.security.ISecUserRepo;
import eu.virac.vea_izi_vsrc.service.IRegistrationService;
import jakarta.validation.Validator;

@Service
public class RegistrationServiceImpl implements IRegistrationService {

	@Autowired
	private ISecUserRepo secUserRepo;

	@Autowired
	private ISecAuthorityRepo authorityRepo;

	@Autowired
	private IUserRepo userRepo;

	@Autowired
	private IDepartmentRepo departmentRepo;

	@Autowired
	private PasswordEncoder encoder;

	@Autowired
	private Validator validator;

	@Override
	@Transactional
	public void register(RegisterForm form) throws Exception {
		if (form == null) {
			throw new Exception("Passed registration form is null...");
		}

		if (form.getUsername() == null || form.getUsername().isBlank() || form.getPassword() == null
				|| form.getPassword().isBlank() || form.getName() == null || form.getSurname() == null
				|| form.getEmail() == null || form.getRole() == null || form.getDepartmentId() == null) {
			throw new Exception("One of the registration fields is empty...");
		}

		if (form.getPassword().length() < 5) {
			throw new Exception("Password must be at least 5 characters long...");
		}

		if (!form.getPassword().equals(form.getConfirmPassword())) {
			throw new Exception("Passwords do not match...");
		}

		if (secUserRepo.existsByUsername(form.getUsername())) {
			throw new Exception("That username is already taken...");
		}

		String domainRole;
		String authorityTitle;
		switch (form.getRole()) {
		case "Worker" -> {
			domainRole = "Worker";
			authorityTitle = "WORKER";
		}
		case "DepartmentHead" -> {
			domainRole = "DepartmentHead";
			authorityTitle = "DHEAD";
		}
		default -> throw new Exception("Selected role is not allowed for registration...");
		}

		if (!departmentRepo.existsById(form.getDepartmentId())) {
			throw new Exception("Selected department does not exist...");
		}
		Department department = departmentRepo.findById(form.getDepartmentId()).get();

		SecAuthority authority = authorityRepo.findByTitle(authorityTitle);
		if (authority == null) {
			throw new Exception("Authority " + authorityTitle + " does not exist in the system...");
		}

		User user = new User(form.getName(), form.getSurname(), form.getEmail(), domainRole, department);
		if (!validator.validate(user).isEmpty()) {
			throw new Exception(
					"Invalid name, surname or email. Names must start with a capital letter (e.g. John)...");
		}
		user = userRepo.save(user);

		SecUser secUser = new SecUser(form.getUsername(), encoder.encode(form.getPassword()), authority);
		secUser.setUser(user);
		secUser = secUserRepo.save(secUser);

		authority.addUser(secUser);
		authorityRepo.save(authority);
	}

}
