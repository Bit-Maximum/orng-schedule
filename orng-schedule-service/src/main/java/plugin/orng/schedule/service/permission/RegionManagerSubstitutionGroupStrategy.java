package plugin.orng.schedule.service.permission;

import java.util.*;
import java.util.stream.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.exception.*;

@Component
@RequiredArgsConstructor
public class RegionManagerSubstitutionGroupStrategy implements SchedulePermissionStrategy {

    private static final String ROLE = "ROLE_REGION_MANAGER";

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

        boolean hasNonSubstitutionGroup = found.stream()
            .anyMatch(employee -> !employee.isSubstitutionGroup());

        if (hasNonSubstitutionGroup) {
            throw ScheduleExceptionFabric.forbidden(
                "Нельзя выставлять/изменять/снимать смену сотруднику не из группы подмены"
            );
        }
    }

}
