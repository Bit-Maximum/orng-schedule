package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.time.*;
import java.util.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.model.*;

class FutureSearchStrategyTest {

    private final FutureSearchStrategy strategy = new FutureSearchStrategy();

    @Test
    void shouldReturnTrue_whenCurrentDateBeforeStartDate() {
        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.searchRange()).thenReturn(range);
        when(range.currentDate()).thenReturn(LocalDate.of(2026, 3, 1));
        when(range.startDate()).thenReturn(LocalDate.of(2026, 3, 2));

        boolean result = strategy.supports(context);

        assertThat(result).isTrue();
    }

    @Test
    void shouldReturnFalse_whenCurrentDateEqualsStartDate() {
        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.searchRange()).thenReturn(range);
        when(range.currentDate()).thenReturn(LocalDate.of(2026, 3, 2));
        when(range.startDate()).thenReturn(LocalDate.of(2026, 3, 2));

        boolean result = strategy.supports(context);

        assertThat(result).isFalse();
    }

    @Test
    void shouldReturnEmptySet() {
        EmployeeSearchContext context = mock(EmployeeSearchContext.class);

        Set<Long> result = strategy.search(context);

        assertThat(result).isEmpty();
    }

}
