package plugin.orng.schedule.service;

import java.util.*;
import java.util.stream.*;

import lombok.*;
import org.springframework.security.core.authority.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.*;
import org.springframework.util.*;

import plugin.orng.auth.*;
import plugin.orng.auth.utils.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.exception.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;
import plugin.orng.schedule.service.permission.*;

@Service
@RequiredArgsConstructor
public class SchedulePermissionService {

    private final List<SchedulePermissionStrategy> strategies;

    private final JwtParser jwtParser;

    private final ShiftService shiftService;

    private final AbsenceService absenceService;

    public void check(String authHeader, PermissionAction action, ShiftsCreateModel model) {
        checkByEmployeeIds(
            authHeader,
            action,
            model.getOfficeId(),
            List.of(model.getEmployeeId())
        );
    }

    public void check(String authHeader, PermissionAction action, AbsencesCreateModel model) {
        checkByEmployeeIds(
            authHeader,
            action,
            null,
            List.of(model.getEmployeeId())
        );
    }

    public void checkShiftIds(String authHeader, PermissionAction action, List<Long> shiftIds) {
        List<Long> employeeIds = shiftService.loadActiveShiftsByIdsOrThrow(shiftIds).stream()
            .map(ShiftEntity::getEmployeeId)
            .distinct()
            .toList();

        checkByEmployeeIds(authHeader, action, null, employeeIds);
    }

    public void checkAbsenceIds(String authHeader, PermissionAction action, List<Long> absenceIds) {
        List<Long> employeeIds = absenceService.loadActiveAbsencesByIdsOrThrow(absenceIds).stream()
            .map(AbsenceEntity::getEmployeeId)
            .distinct()
            .toList();

        checkByEmployeeIds(authHeader, action, null, employeeIds);
    }

    private void checkByEmployeeIds(
        String authHeader,
        PermissionAction action,
        Long officeId,
        List<Long> employeeIds
    ) {
        List<SimpleGrantedAuthority> authorities =
            jwtParser.extractAuthorities(JwtTokenExtractor.extractToken(authHeader));

        var ctx = new SchedulePermissionContext(
            action,
            officeId,
            employeeIds,
            authorities
        );

        runStrategies(ctx);
    }

    private void runStrategies(SchedulePermissionContext ctx) {
        for (SchedulePermissionStrategy strategy : strategies) {
            if (strategy.supports(ctx)) {
                strategy.check(ctx);
            }
        }
    }

}
