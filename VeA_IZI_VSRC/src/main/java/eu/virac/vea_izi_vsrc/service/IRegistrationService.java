package eu.virac.vea_izi_vsrc.service;

import eu.virac.vea_izi_vsrc.model.security.RegisterForm;

public interface IRegistrationService {
	public abstract void register(RegisterForm form) throws Exception;
}
