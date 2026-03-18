package plugin.orng.schedule.service;

import java.util.*;
import java.util.function.*;
import java.util.stream.*;

import feign.*;
import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.catalog.dto.*;
import plugin.orng.catalog.filter.*;
import plugin.orng.office.dto.*;
import plugin.orng.office.filter.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.exception.*;
import plugin.orng.schedule.model.*;

@Service
@RequiredArgsConstructor
public class ScheduleReferenceDataService {

    private final ScheduleExternalDataService scheduleExternalDataService;

    public ReferenceData fetchForSchedule(ScheduleModel model) {
        if (model == null || model.getData() == null || model.getData().isEmpty()) {
            return ReferenceData.empty();
        }

        Set<Long> cityIds = extractCityIds(model);
        Set<Long> officeIds = extractOfficeIds(model);

        Map<Long, CityDto> citiesById =
            scheduleExternalDataService.fetchCitiesOrThrow(cityIds);

        Map<Long, OfficeDto> officesById =
            scheduleExternalDataService.fetchOfficesOrThrow(officeIds);

        return new ReferenceData(citiesById, officesById);
    }

    public ReferenceData fetchForEmployee(EmployeeScheduleModel model) {
        if (model == null) {
            return ReferenceData.empty();
        }

        Set<Long> cityIds = model.getCityId() == null ? Set.of() : Set.of(model.getCityId());
        Set<Long> officeIds = extractOfficeIds(model);

        Map<Long, CityDto> citiesById =
            scheduleExternalDataService.fetchCitiesOrThrow(cityIds);

        Map<Long, OfficeDto> officesById =
            scheduleExternalDataService.fetchOfficesOrThrow(officeIds);

        return new ReferenceData(citiesById, officesById);
    }

    private Set<Long> extractCityIds(ScheduleModel model) {
        return model.getData().values().stream()
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .filter(Objects::nonNull)
            .map(EmployeeScheduleModel::getCityId)
            .filter(Objects::nonNull)
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<Long> extractOfficeIds(ScheduleModel model) {
        return model.getData().values().stream()
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .filter(Objects::nonNull)
            .flatMap(emp -> emp.getShifts() == null ? Stream.empty() : emp.getShifts().stream())
            .filter(Objects::nonNull)
            .map(ShiftEntity::getOfficeId)
            .filter(Objects::nonNull)
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<Long> extractOfficeIds(EmployeeScheduleModel model) {
        if (model.getShifts() == null || model.getShifts().isEmpty()) {
            return Set.of();
        }

        return model.getShifts().stream()
            .filter(Objects::nonNull)
            .map(ShiftEntity::getOfficeId)
            .filter(Objects::nonNull)
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public record ReferenceData(
        Map<Long, CityDto> citiesById,
        Map<Long, OfficeDto> officesById
    ) {

        public static ReferenceData empty() {
            return new ReferenceData(Map.of(), Map.of());
        }

    }

}
