package plugin.orng.schedule.controller;

import java.time.*;
import java.util.*;

import lombok.*;
import org.springframework.security.access.prepost.*;
import org.springframework.validation.annotation.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.api.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.*;
import plugin.orng.schedule.service.permission.*;

@Validated
@RestController
@RequiredArgsConstructor
public class ShiftController implements ShiftApi {

    private final ShiftService shiftService;

    private final ShiftMapper shiftMapper;

    private final SchedulePermissionService schedulePermissionService;

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public List<ShiftResponseDto> create(String authHeader, ShiftsCreateRequestDto request) {
        ShiftsCreateModel model = shiftMapper.toModel(request);
        schedulePermissionService.check(authHeader, PermissionAction.CREATE_SHIFT, model);
        return shiftService.create(model).stream()
            .map(shiftMapper::toDto)
            .toList();
    }

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public List<EmployeeShiftsResponseDto> getShifts(
        Long officeId,
        List<Long> employeeIds,
        LocalDate from,
        LocalDate to
    ) {
        var shifts = shiftService
            .getShifts(officeId, employeeIds, from, to);

        var resp = shifts.stream()
            .map(shiftMapper::toDto)
            .toList();

        return resp;
    }

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public List<ShiftResponseDto> update(
        String authHeader,
        List<Long> shiftIds,
        ShiftUpdateRequestDto request
    ) {
        ShiftUpdateModel model = shiftMapper.toModel(request);
        schedulePermissionService.checkShiftIds(authHeader, PermissionAction.UPDATE_SHIFT, shiftIds);
        return shiftService.update(shiftIds, model).stream()
            .map(shiftMapper::toDto)
            .toList();
    }

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public void delete(String authHeader, List<Long> shiftIds) {
        schedulePermissionService.checkShiftIds(authHeader, PermissionAction.DELETE_SHIFT, shiftIds);
        shiftService.delete(shiftIds);
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public List<ShiftExtendedDto> getUpdatedAfter(Long employeeId, ZonedDateTime changedAfter) {
        return shiftMapper.toDtosList(
            shiftService.getUpdatedAfter(employeeId, changedAfter)
        );
    }

}
