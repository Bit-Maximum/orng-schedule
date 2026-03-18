package plugin.orng.schedule.service;

import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;
import plugin.orng.schedule.service.base.*;

@Service
@RequiredArgsConstructor
public class WorkTimeServiceImpl implements WorkTimeService {

    private final WorkTimeRepository repository;

    private final WorkTimeMapper mapper;

    @Override
    @Transactional
    public List<WorkTimeModel> createWorkTimes(List<WorkTimeModel> items) {
        return items.stream()
            .map(this::upsert)
            .toList();
    }

    @Override
    public List<WorkTimeModel> findAllByEmployeesInOffice(
        Long officeId,
        List<Long> employeeIds,
        DateRange dateRange
    ) {
        return mapper.entityToModelList(
            repository.findAllByEmployeesInOffice(
                officeId,
                employeeIds,
                dateRange.startDate(),
                dateRange.endDate()
            )
        );
    }

    @Override
    public List<WorkTimeModel> findAllByEmployees(
        List<Long> employeeIds,
        DateRange dateRange
    ) {
        return mapper.entityToModelList(
            repository.findAllByEmployees(
                employeeIds,
                dateRange.startDate(),
                dateRange.endDate()
            )
        );
    }

    private WorkTimeModel upsert(WorkTimeModel item) {
        WorkTimeEntity saved = repository.findOne(
                item.employeeId(),
                item.dateOn(),
                item.officeId()
            )
            .map(existing -> update(existing, item))
            .orElseGet(() -> mapper.toEntity(item));

        return mapper.entityToModel(repository.save(saved));
    }

    private WorkTimeEntity update(WorkTimeEntity existing, WorkTimeModel item) {
        existing.setWorkedMinutes(item.workedMinutes());
        return existing;
    }

}
