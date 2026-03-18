package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.util.*;
import java.util.stream.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.client.facade.*;
import plugin.orng.schedule.service.*;

@Component
@RequiredArgsConstructor
public class PresentSearchStrategy implements EmployeeSearchStrategy {

    private final OfficeFacade officeFacade;

    private final ShiftService shiftService;

    @Override
    public boolean supports(EmployeeSearchContext c) {
        return !c.searchRange().currentDate().isBefore(c.searchRange().startDate())
               && !c.searchRange().currentDate().isAfter(c.searchRange().endDate());

    }

    @Override
    public Set<Long> search(EmployeeSearchContext context) {
        List<Long> officeEmployeeIds = officeFacade.findEmployeeIdsOfOffice(context.officeId());
        List<Long> shiftsEmployeeIds = shiftService.getEmployeeIdsByShiftPeriod(
            context.officeId(),
            context.searchRange().startDate(),
            context.searchRange().endDate()
        );

        return Stream.concat(
            officeEmployeeIds.stream(),
            shiftsEmployeeIds.stream()
        ).collect(Collectors.toSet());
    }

}
