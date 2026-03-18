package plugin.orng.schedule.aggregator.utils;

import java.time.*;
import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.config.*;
import plugin.orng.schedule.model.*;

@ExtendWith(MockitoExtension.class)
class TimeSheetAggregationSupportTest {

    @Mock
    ScheduleTimeProperties props;

    @InjectMocks
    TimeSheetAggregationSupport support;

    @Test
    void allDaysOfMonth_shouldReturnAllDaysInclusive() {
        int year = 2026;
        int month = 2;

        List<LocalDate> days = support.allDaysOfMonth(year, month);

        YearMonth ym = YearMonth.of(year, month);

        assertThat(days).isNotEmpty();
        assertThat(days.getFirst()).isEqualTo(ym.atDay(1));
        assertThat(days.getLast()).isEqualTo(ym.atEndOfMonth());
        assertThat(days).hasSize(ym.lengthOfMonth());
    }

    @Test
    void resolveShiftDateRange_shouldEndAtToday() {
        when(props.getDayBarrierTimezone()).thenReturn(TimeZone.getTimeZone("UTC"));

        LocalDate today = LocalDate.now(TimeZone.getTimeZone("UTC").toZoneId());
        YearMonth current = YearMonth.from(today);

        DateRange range = support.resolveShiftDateRange(current.getYear(), current.getMonthValue());

        assertThat(range.startDate()).isEqualTo(current.atDay(1));
        assertThat(range.endDate()).isEqualTo(today);
    }

    @Test
    void resolveShiftDateRange_shouldEndAtEndOfMonth() {
        when(props.getDayBarrierTimezone()).thenReturn(TimeZone.getTimeZone("UTC"));

        LocalDate today = LocalDate.now(TimeZone.getTimeZone("UTC").toZoneId());
        YearMonth current = YearMonth.from(today);
        YearMonth other = current.minusMonths(1);

        DateRange range = support.resolveShiftDateRange(other.getYear(), other.getMonthValue());

        assertThat(range.startDate()).isEqualTo(other.atDay(1));
        assertThat(range.endDate()).isEqualTo(other.atEndOfMonth());
    }

}
