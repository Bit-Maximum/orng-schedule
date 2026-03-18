package plugin.orng.schedule.aggregator.utils;

import java.time.*;
import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.config.*;
import plugin.orng.schedule.model.*;

@Component
@RequiredArgsConstructor
public class TimeSheetAggregationSupport {

    private final ScheduleTimeProperties props;

    public List<LocalDate> allDaysOfMonth(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate endExclusive = yearMonth.atEndOfMonth().plusDays(1);
        return start.datesUntil(endExclusive).toList();
    }

    public DateRange resolveShiftDateRange(int year, int month) {
        LocalDate today = LocalDate.now(
            props.getDayBarrierTimezone().toZoneId()
        );

        YearMonth target = YearMonth.of(year, month);
        LocalDate start = target.atDay(1);

        LocalDate end = target.equals(YearMonth.from(today))
            ? today
            : target.atEndOfMonth();

        return new DateRange(start, end, today);
    }

    public long countWorkingDaysInMonth(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        return start.datesUntil(end.plusDays(1))
            .filter(date -> props.getWorkDaysOfWeek().contains(date.getDayOfWeek()))
            .count();
    }

}
