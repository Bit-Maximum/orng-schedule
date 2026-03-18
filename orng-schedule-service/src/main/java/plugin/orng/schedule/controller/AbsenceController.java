package plugin.orng.schedule.controller;

import java.util.*;

import lombok.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.api.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.*;
import plugin.orng.schedule.service.permission.*;

@RestController
@RequiredArgsConstructor
public class AbsenceController implements AbsenceApi {

    private final AbsenceService absenceService;

    private final AbsenceMapper absenceMapper;

    private final SchedulePermissionService schedulePermissionService;

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public List<AbsenceResponseDto> create(String authHeader, AbsencesCreateRequestDto request) {
        AbsencesCreateModel model = absenceMapper.toModel(request);
        schedulePermissionService.check(authHeader, PermissionAction.CREATE_ABSENCE, model);
        return absenceService.create(model).stream()
            .map(absenceMapper::toDto)
            .toList();
    }

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public void delete(String authHeader, List<Long> absenceIds) {
        schedulePermissionService.checkAbsenceIds(authHeader, PermissionAction.DELETE_ABSENCE, absenceIds);
        absenceService.delete(absenceIds);
    }

}
