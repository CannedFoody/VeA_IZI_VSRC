package eu.virac.vea_izi_vsrc.service.impl;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import eu.virac.vea_izi_vsrc.model.Enums.KPIStatus;
import eu.virac.vea_izi_vsrc.model.Enums.TaskStatus;
import eu.virac.vea_izi_vsrc.repo.IDepartmentRepo;
import eu.virac.vea_izi_vsrc.repo.IKPIRepo;
import eu.virac.vea_izi_vsrc.repo.ITaskRepo;
import eu.virac.vea_izi_vsrc.repo.IUserRepo;
import eu.virac.vea_izi_vsrc.service.IAdminPanelService;

@Service
public class AdminPanelServiceImpl implements IAdminPanelService {

	@Autowired
	private IUserRepo userRepo;

	@Autowired
	private IDepartmentRepo departmentRepo;

	@Autowired
	private IKPIRepo kpiRepo;

	@Autowired
	private ITaskRepo taskRepo;

	@Override
	public Map<String, Object> getStats() {
		Map<String, Object> stats = new LinkedHashMap<>();

		stats.put("userCount", userRepo.count());
		stats.put("adminCount", userRepo.countByRole("Admin"));
		stats.put("departmentHeadCount", userRepo.countByRole("DepartmentHead"));
		stats.put("workerCount", userRepo.countByRole("Worker"));

		stats.put("departmentCount", departmentRepo.count());
		stats.put("kpiCount", kpiRepo.count());
		stats.put("taskCount", taskRepo.count());
		stats.put("pastDeadlineKpiCount", kpiRepo.countByDeadlineBefore(LocalDate.now()));

		Map<String, Long> kpiByStatus = new LinkedHashMap<>();
		for (KPIStatus status : KPIStatus.values()) {
			kpiByStatus.put(status.name(), kpiRepo.countByStatus(status));
		}
		stats.put("kpiByStatus", kpiByStatus);

		Map<String, Long> taskByStatus = new LinkedHashMap<>();
		for (TaskStatus status : TaskStatus.values()) {
			taskByStatus.put(status.name(), taskRepo.countByStatus(status));
		}
		stats.put("taskByStatus", taskByStatus);

		return stats;
	}
}