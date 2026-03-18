package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.time.*;
import java.util.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.*;

class PastSearchStrategyTest {

    @Test
    void shouldReturnTrue_whenCurrentDateAfterEndDate() {
        ShiftService shiftService = mock(ShiftService.class);
        PastSearchStrategy strategy = new PastSearchStrategy(shiftService);

        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.searchRange()).thenReturn(range);
        when(range.currentDate()).thenReturn(LocalDate.of(2026, 3, 10));
        when(range.endDate()).thenReturn(LocalDate.of(2026, 3, 9));

        boolean result = strategy.supports(context);

        assertThat(result).isTrue();
    }

    @Test
    void shouldReturnFalse_whenCurrentDateEqualsEndDate() {
        ShiftService shiftService = mock(ShiftService.class);
        PastSearchStrategy strategy = new PastSearchStrategy(shiftService);

        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.searchRange()).thenReturn(range);
        when(range.currentDate()).thenReturn(LocalDate.of(2026, 3, 9));
        when(range.endDate()).thenReturn(LocalDate.of(2026, 3, 9));

        boolean result = strategy.supports(context);

        assertThat(result).isFalse();
    }

    @Test
    void shouldReturnUniqueEmployeeIdsFromShiftService() {
        ShiftService shiftService = mock(ShiftService.class);
        PastSearchStrategy strategy = new PastSearchStrategy(shiftService);

        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.officeId()).thenReturn(100L);
        when(context.searchRange()).thenReturn(range);
        when(range.startDate()).thenReturn(LocalDate.of(2026, 3, 1));
        when(range.endDate()).thenReturn(LocalDate.of(2026, 3, 31));

        when(shiftService.getEmployeeIdsByShiftPeriod(
            100L,
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 31)
        )).thenReturn(List.of(1L, 2L, 2L, 3L));

        Set<Long> result = strategy.search(context);

        assertThat(result).containsExactlyInAnyOrder(1L, 2L, 3L);
        verify(shiftService).getEmployeeIdsByShiftPeriod(
            100L,
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 31)
        );
    }

}
