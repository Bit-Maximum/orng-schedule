package plugin.orng.schedule.service.permission;

import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.client.*;
import plugin.orng.schedule.exception.*;

@Component
@RequiredArgsConstructor
public class OfficeHeadOfficeEmployeeStrategy implements SchedulePermissionStrategy {

    private static final String ROLE = "ROLE_OFFICE_HEAD";

    private final OfficeClient officeClient;

    @Override
    public boolean supports(SchedulePermissionContext ctx) {
        return ctx.hasAuthority(ROLE)
               && ctx.action() == PermissionAction.CREATE_SHIFT;
    }

    @Override
    public void check(SchedulePermissionContext ctx) {

        List<Long> officeEmployeeIds = Optional.ofNullable(
            officeClient.findEmployeeIdsByOffice(ctx.officeId()).getBody()
        ).orElseGet(List::of);

        Long employeeId = ctx.employeeIds().getFirst();

        if (!officeEmployeeIds.contains(employeeId)) {
            throw ScheduleExceptionFabric.forbidden(
                "Нельзя выставлять смену сотруднику, который не принадлежит офису"
            );
        }
    }

}
