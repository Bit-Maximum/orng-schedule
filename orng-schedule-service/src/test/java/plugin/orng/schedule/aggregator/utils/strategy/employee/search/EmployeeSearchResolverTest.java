package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.util.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

class EmployeeSearchResolverTest {

    @Test
    void shouldUseFirstSupportingStrategy() {
        EmployeeSearchStrategy first = mock(EmployeeSearchStrategy.class);
        EmployeeSearchStrategy second = mock(EmployeeSearchStrategy.class);
        EmployeeSearchContext context = mock(EmployeeSearchContext.class);

        when(first.supports(context)).thenReturn(false);
        when(second.supports(context)).thenReturn(true);
        when(second.search(context)).thenReturn(Set.of(1L, 2L));

        EmployeeSearchResolver resolver = new EmployeeSearchResolver(List.of(first, second));

        Set<Long> result = resolver.resolve(context);

        assertThat(result).containsExactlyInAnyOrder(1L, 2L);

        verify(first).supports(context);
        verify(second).supports(context);
        verify(second).search(context);
        verify(first, never()).search(any());
    }

    @Test
    void shouldUseOnlyFirstMatchedStrategy() {
        EmployeeSearchStrategy first = mock(EmployeeSearchStrategy.class);
        EmployeeSearchStrategy second = mock(EmployeeSearchStrategy.class);
        EmployeeSearchContext context = mock(EmployeeSearchContext.class);

        when(first.supports(context)).thenReturn(true);
        when(first.search(context)).thenReturn(Set.of(10L));
        when(second.supports(context)).thenReturn(true);

        EmployeeSearchResolver resolver = new EmployeeSearchResolver(List.of(first, second));

        Set<Long> result = resolver.resolve(context);

        assertThat(result).containsExactly(10L);

        verify(first).supports(context);
        verify(first).search(context);
        verify(second, never()).supports(any());
        verify(second, never()).search(any());
    }

    @Test
    void shouldFallbackToFutureStrategyWhenNoStrategySupports() {
        EmployeeSearchStrategy first = mock(EmployeeSearchStrategy.class);
        EmployeeSearchStrategy second = mock(EmployeeSearchStrategy.class);
        EmployeeSearchContext context = mock(EmployeeSearchContext.class);

        when(first.supports(context)).thenReturn(false);
        when(second.supports(context)).thenReturn(false);

        EmployeeSearchResolver resolver = new EmployeeSearchResolver(List.of(first, second));

        Set<Long> result = resolver.resolve(context);

        assertThat(result).isEmpty();

        verify(first).supports(context);
        verify(second).supports(context);
        verify(first, never()).search(any());
        verify(second, never()).search(any());
    }

}
