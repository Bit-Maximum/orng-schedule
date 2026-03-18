package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.time.*;
import java.util.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.client.facade.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.*;

class PresentSearchStrategyTest {

    @Test
    void shouldReturnTrue_whenCurrentDateInsideRangeIncludingBounds() {
        OfficeFacade officeFacade = mock(OfficeFacade.class);
        ShiftService shiftService = mock(ShiftService.class);
        PresentSearchStrategy strategy = new PresentSearchStrategy(officeFacade, shiftService);

        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.searchRange()).thenReturn(range);
        when(range.currentDate()).thenReturn(LocalDate.of(2026, 3, 15));
        when(range.startDate()).thenReturn(LocalDate.of(2026, 3, 1));
        when(range.endDate()).thenReturn(LocalDate.of(2026, 3, 31));

        boolean result = strategy.supports(context);

        assertThat(result).isTrue();
    }

    @Test
    void shouldReturnTrue_whenCurrentDateEqualsStartDate() {
        OfficeFacade officeFacade = mock(OfficeFacade.class);
        ShiftService shiftService = mock(ShiftService.class);
        PresentSearchStrategy strategy = new PresentSearchStrategy(officeFacade, shiftService);

        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.searchRange()).thenReturn(range);
        when(range.currentDate()).thenReturn(LocalDate.of(2026, 3, 1));
        when(range.startDate()).thenReturn(LocalDate.of(2026, 3, 1));
        when(range.endDate()).thenReturn(LocalDate.of(2026, 3, 31));

        boolean result = strategy.supports(context);

        assertThat(result).isTrue();
    }

    @Test
    void shouldReturnFalse_whenCurrentDateBeforeStartDate() {
        OfficeFacade officeFacade = mock(OfficeFacade.class);
        ShiftService shiftService = mock(ShiftService.class);
        PresentSearchStrategy strategy = new PresentSearchStrategy(officeFacade, shiftService);

        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.searchRange()).thenReturn(range);
        when(range.currentDate()).thenReturn(LocalDate.of(2026, 2, 28));
        when(range.startDate()).thenReturn(LocalDate.of(2026, 3, 1));
        when(range.endDate()).thenReturn(LocalDate.of(2026, 3, 31));

        boolean result = strategy.supports(context);

        assertThat(result).isFalse();
    }

    @Test
    void shouldMergeOfficeAndShiftEmployeeIdsIntoUniqueSet() {
        OfficeFacade officeFacade = mock(OfficeFacade.class);
        ShiftService shiftService = mock(ShiftService.class);
        PresentSearchStrategy strategy = new PresentSearchStrategy(officeFacade, shiftService);

        EmployeeSearchContext context = mock(EmployeeSearchContext.class);
        DateRange range = mock(DateRange.class);

        when(context.officeId()).thenReturn(100L);
        when(context.searchRange()).thenReturn(range);
        when(range.startDate()).thenReturn(LocalDate.of(2026, 3, 1));
        when(range.endDate()).thenReturn(LocalDate.of(2026, 3, 31));

        when(officeFacade.findEmployeeIdsOfOffice(100L)).thenReturn(List.of(1L, 2L, 3L));
        when(shiftService.getEmployeeIdsByShiftPeriod(
            100L,
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 31)
        )).thenReturn(List.of(3L, 4L, 5L));

        Set<Long> result = strategy.search(context);

        assertThat(result).containsExactlyInAnyOrder(1L, 2L, 3L, 4L, 5L);

        verify(officeFacade).findEmployeeIdsOfOffice(100L);
        verify(shiftService).getEmployeeIdsByShiftPeriod(
            100L,
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 31)
        );
    }

}
