package plugin.orng.schedule.controller;

import java.util.*;
import java.util.stream.*;

import feign.*;
import lombok.*;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.catalog.dto.*;
import plugin.orng.catalog.filter.*;
import plugin.orng.office.dto.*;
import plugin.orng.office.filter.*;
import plugin.orng.schedule.api.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.exception.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.*;

@RestController
@RequiredArgsConstructor
public class ScheduleController implements ScheduleApi {

    private final ScheduleService scheduleService;

    private final ScheduleMapper scheduleMapper;

    private final ScheduleReferenceDataService referenceDataService;

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'MANAGER')")
    public ScheduleResponseDto getOfficeScheduleByOffice(
        Long officeId,
        Long positionId,
        int year,
        int month
    ) {

        ScheduleModel model = scheduleService.getOfficeScheduleByOffice(
            officeId,
            positionId,
            year,
            month);
        ScheduleReferenceDataService.ReferenceData ref = referenceDataService.fetchForSchedule(model);

        return scheduleMapper.toDto(model, ref.citiesById(), ref.officesById());
    }

    @Override
    @PreAuthorize("hasAnyRole('REGION_MANAGER', 'MANAGER')")
    public ScheduleResponseDto getOfficeScheduleByRegion(
        Long regionId,
        Long positionId,
        int year,
        int month
    ) {

        ScheduleModel model = scheduleService.getOfficeScheduleByRegion(
            regionId,
            positionId,
            year,
            month);
        ScheduleReferenceDataService.ReferenceData ref = referenceDataService.fetchForSchedule(model);

        return scheduleMapper.toDto(model, ref.citiesById(), ref.officesById());
    }

    @Override
    @PreAuthorize("hasRole('MANAGER')")
    public EmployeeScheduleResponseDto getEmployeeSchedule(Long employeeId, int year, int month) {

        EmployeeScheduleModel model = scheduleService.getEmployeeSchedule(employeeId, year, month);
        ScheduleReferenceDataService.ReferenceData ref = referenceDataService.fetchForEmployee(model);

        return scheduleMapper.toDto(model, ref.citiesById(), ref.officesById());
    }

}
