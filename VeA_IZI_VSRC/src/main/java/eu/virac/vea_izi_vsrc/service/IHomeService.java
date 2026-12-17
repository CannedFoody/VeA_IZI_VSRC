package eu.virac.vea_izi_vsrc.service;

import java.util.Map;

public interface IHomeService {
	
	public abstract Map<String, Object> getHomeData(String username) throws Exception;
	
}
