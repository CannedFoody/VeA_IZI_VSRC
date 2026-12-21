package eu.virac.vea_izi_vsrc.service.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import eu.virac.vea_izi_vsrc.model.KPI;
import eu.virac.vea_izi_vsrc.model.Task;
import eu.virac.vea_izi_vsrc.model.User;
import eu.virac.vea_izi_vsrc.model.Enums.KPIStatus;
import eu.virac.vea_izi_vsrc.model.Enums.TaskStatus;
import eu.virac.vea_izi_vsrc.repo.IKPIRepo;
import eu.virac.vea_izi_vsrc.repo.ITaskRepo;
import eu.virac.vea_izi_vsrc.repo.security.ISecUserRepo;
import eu.virac.vea_izi_vsrc.service.IHomeService;

@Service
public class HomeServiceImpl implements IHomeService {

	@Autowired
	private ISecUserRepo secUserRepo;

	@Autowired
	private IKPIRepo kpiRepo;

	@Autowired
	private ITaskRepo taskRepo;

	@Override
	public Map<String, Object> getHomeData(String username) throws Exception {
		if (username == null || username.isBlank()) {
			throw new Exception("No logged in user was passed...");
		}

		if (!secUserRepo.existsByUsername(username)) {
			throw new Exception("Logged in account does not exist in the system...");
		}

		User user = secUserRepo.findByUsername(username).getUser();
		if (user == null) {
			throw new Exception("This login account has no user profile linked to it...");
		}

		ArrayList<KPI> kpis = kpiRepo.findAllRelatedToUser(user);
		ArrayList<Task> tasks = kpis.isEmpty() ? new ArrayList<Task>() : taskRepo.findByKpiIn(kpis);

		LocalDate today = LocalDate.now();

		long openPastDeadline = kpis.stream().filter(k -> isOpen(k.getStatus()) && k.getDeadline().isBefore(today))
				.count();

		long tasksInProgress = tasks.stream().filter(t -> t.getStatus() == TaskStatus.InProgress).count();

		Map<Long, String> deadlineNotes = new HashMap<>();
		addDeadlineNotes(deadlineNotes, kpis, today);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("profile", user);
		data.put("kpis", kpis);
		data.put("tasks", tasks);
		data.put("kpiCount", (long) kpis.size());
		data.put("openPastDeadlineCount", openPastDeadline);
		data.put("tasksInProgressCount", tasksInProgress);
		data.put("deadlineNotes", deadlineNotes);

		if ("DepartmentHead".equals(user.getRole()) && user.getDepartment() != null) {
			ArrayList<KPI> departmentKpis = kpiRepo.findByDepartmentMembers(user.getDepartment());
			addDeadlineNotes(deadlineNotes, departmentKpis, today);
			data.put("departmentKpis", departmentKpis);
		}

		return data;
	}

	private boolean isOpen(KPIStatus status) {
		return status == KPIStatus.InProgress || status == KPIStatus.NeedChanges;
	}

	private void addDeadlineNotes(Map<Long, String> notes, ArrayList<KPI> kpis, LocalDate today) {
		for (KPI k : kpis) {
			if (!isOpen(k.getStatus())) {
				notes.put(k.getIdKPI(), "");
				continue;
			}

			long days = ChronoUnit.DAYS.between(today, k.getDeadline());
			String note;
			if (days > 0) {
				note = "(" + days + (days == 1 ? " day" : " days") + " left)";
			} else if (days == 0) {
				note = "(due today)";
			} else {
				note = "(overdue by " + (-days) + (days == -1 ? " day" : " days") + ")";
			}
			notes.put(k.getIdKPI(), note);
		}
	}
}
