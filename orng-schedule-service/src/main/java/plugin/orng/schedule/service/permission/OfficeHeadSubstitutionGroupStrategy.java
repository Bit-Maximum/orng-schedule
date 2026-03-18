package plugin.orng.schedule.service.permission;

import java.util.*;
import java.util.stream.*;

import lombok.*;
import org.springframework.core.annotation.*;
import org.springframework.security.core.authority.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.*;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.exception.*;

@Component
@RequiredArgsConstructor
public class OfficeHeadSubstitutionGroupStrategy implements SchedulePermissionStrategy {

    private static final String ROLE = "ROLE_OFFICE_HEAD";

    private final EmployeeClient employeeClient;

    @Override
    public boolean supports(SchedulePermissionContext ctx) {
        return ctx.hasAuthority(ROLE);
    }

    @Override
    public void check(SchedulePermissionContext ctx) {

        var found = employeeClient.findEmployees(
            new EmployeeFilterRequestDto()
                .setId(ctx.employeeIds())
                .setPage(0)
                .setSize(ctx.employeeIds().size())
        ).getContent();

        boolean hasSubstitutionGroup = found.stream()
            .anyMatch(EmployeeResponseDto::isSubstitutionGroup);

        if (hasSubstitutionGroup) {
            throw ScheduleExceptionFabric.forbidden(
                "Нельзя выставлять/изменять/снимать смену сотруднику из группы подмены"
            );
        }
    }

}
