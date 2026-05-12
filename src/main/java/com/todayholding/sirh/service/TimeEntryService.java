package com.todayholding.sirh.service;


import com.todayholding.sirh.dto.request.TimeEntryRequest;
import com.todayholding.sirh.dto.response.TimeEntryResponse;
import com.todayholding.sirh.model.Employee;
import com.todayholding.sirh.model.TimeEntry;
import com.todayholding.sirh.model.TimeEntryStatus;
import com.todayholding.sirh.repository.EmployeeRepository;
import com.todayholding.sirh.repository.TimeEntryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TimeEntryService {
    @Autowired
    private TimeEntryRepository timeEntryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public TimeEntryResponse startTimeEntry(TimeEntryRequest timeEntryRequest) {
        Employee employee = employeeRepository.findById(timeEntryRequest.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Optional<TimeEntry> openSession = timeEntryRepository.findByEmployeeIdAndEndTimeIsNull(employee.getId());
        if (openSession.isPresent()) {
            throw new RuntimeException("Une session de travail est déjà ouverte pour cet employé");
        }

        TimeEntry timeEntry = new TimeEntry();
        timeEntry.setEmployee(employee);
        timeEntry.setStartTime(LocalDateTime.now());
        timeEntry.setSite(timeEntryRequest.getSite());
        timeEntry.setActivity(timeEntryRequest.getActivity());
        timeEntry.setStatus(TimeEntryStatus.NORMAL);

        TimeEntry savedTimeEntry = timeEntryRepository.save(timeEntry);
        return mapToTimeEntryResponse(savedTimeEntry);
    }

    @Transactional
    public TimeEntryResponse stopTimeEntry(Long employeeId) {
        TimeEntry timeEntry = timeEntryRepository.findByEmployeeIdAndEndTimeIsNull(employeeId)
                .orElseThrow(() -> new RuntimeException("Aucune session ouverte trouvée pour cet employé"));

        timeEntry.setEndTime(LocalDateTime.now());
        timeEntry.setDurationSeconds(Duration.between(timeEntry.getStartTime(), timeEntry.getEndTime()).getSeconds());

        TimeEntry updatedTimeEntry = timeEntryRepository.save(timeEntry);
        return mapToTimeEntryResponse(updatedTimeEntry);
    }

    public List<TimeEntryResponse> getTimeEntriesByEmployeeId(Long employeeId) {
        return timeEntryRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToTimeEntryResponse)
                .collect(Collectors.toList());
    }

    public List<TimeEntryResponse> getTimeEntriesByDateRange(Long employeeId, LocalDateTime from, LocalDateTime to) {
        return timeEntryRepository.findByEmployeeIdAndStartTimeBetween(employeeId, from, to).stream()
                .map(this::mapToTimeEntryResponse)
                .collect(Collectors.toList());
    }

    private TimeEntryResponse mapToTimeEntryResponse(TimeEntry timeEntry) {
        TimeEntryResponse response = modelMapper.map(timeEntry, TimeEntryResponse.class);
        if (timeEntry.getEmployee() != null) {
            response.setEmployeeId(timeEntry.getEmployee().getId());
            response.setEmployeeMatricule(timeEntry.getEmployee().getMatricule());
            response.setEmployeeName(timeEntry.getEmployee().getFirstName() + " " + timeEntry.getEmployee().getLastName());
        }
        return response;
    }
}
