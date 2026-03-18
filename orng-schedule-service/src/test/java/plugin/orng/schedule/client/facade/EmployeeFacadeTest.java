package plugin.orng.schedule.client.facade;

import java.nio.charset.*;
import java.util.*;

import feign.*;
import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.employee.dto.*;
import plugin.orng.errors.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.client.mapper.*;
import plugin.orng.schedule.client.model.*;

@ExtendWith(MockitoExtension.class)
class EmployeeFacadeTest {

    @Mock
    EmployeeClient employeeClient;

    @Mock
    EmployeeMapper employeeMapper;

    @InjectMocks
    EmployeeFacade facade;

    private static FeignException.NotFound feignNotFound() {
        Request request = Request.create(
            Request.HttpMethod.POST,
            "/employees/search",
            Map.of(),
            null,
            StandardCharsets.UTF_8,
            null
        );
        return new FeignException.NotFound("not found", request, null, Map.of());
    }

    private static FeignException feignBadRequest() {
        Request request = Request.create(
            Request.HttpMethod.POST,
            "/employees/search",
            Map.of(),
            null,
            StandardCharsets.UTF_8,
            null
        );
        return new FeignException.BadRequest("bad request", request, null, Map.of());
    }

    private static EmployeeTimeSheetModel model(Long id) {
        EmployeeTimeSheetModel m = new EmployeeTimeSheetModel();
        m.setId(id);
        return m;
    }

    private static PageResponseDto<EmployeeResponseDto> page(
        int number,
        int totalPages,
        List<EmployeeResponseDto> content
    ) {
        PageResponseDto<EmployeeResponseDto> resp = new PageResponseDto<>();
        resp.setContent(content);

        PageInfoDto page = new PageInfoDto();
        page.setNumber(number);
        page.setTotalPages(totalPages);

        resp.setPage(page);
        return resp;
    }

    private static EmployeeResponseDto dto(Long id) {
        EmployeeResponseDto dto = new EmployeeResponseDto();
        dto.setId(id);
        return dto;
    }

    @Test
    void findForTimeSheet_shouldReturnEmptyList_whenResponseIsNull() {
        EmployeeFilterRequestDto filter = mock(EmployeeFilterRequestDto.class);

        when(employeeClient.findEmployees(filter)).thenReturn(null);

        List<EmployeeTimeSheetModel> result = facade.findForTimeSheet(filter);

        assertThat(result).isEmpty();
        verify(employeeClient).findEmployees(filter);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void findForTimeSheet_shouldMapAndReturnModels_whenResponseNotNull() {
        EmployeeFilterRequestDto filter = mock(EmployeeFilterRequestDto.class);

        @SuppressWarnings("unchecked")
        PageResponseDto<EmployeeResponseDto> response = mock(PageResponseDto.class);

        List<EmployeeResponseDto> content = List.of(
            mock(EmployeeResponseDto.class),
            mock(EmployeeResponseDto.class));
        List<EmployeeTimeSheetModel> mapped = List.of(mock(EmployeeTimeSheetModel.class));

        when(employeeClient.findEmployees(filter)).thenReturn(response);
        when(response.getContent()).thenReturn(content);
        when(employeeMapper.toModelsList(content)).thenReturn(mapped);

        List<EmployeeTimeSheetModel> result = facade.findForTimeSheet(filter);

        assertThat(result).isSameAs(mapped);

        verify(employeeClient).findEmployees(filter);
        verify(response).getContent();
        verify(employeeMapper).toModelsList(content);
        verifyNoMoreInteractions(employeeClient, employeeMapper, response);
    }

    @Test
    void findForTimeSheet_shouldThrow_whenFeignNotFound() {
        EmployeeFilterRequestDto filter = mock(EmployeeFilterRequestDto.class);

        when(employeeClient.findEmployees(filter)).thenThrow(feignNotFound());

        assertThatThrownBy(() -> facade.findForTimeSheet(filter))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Указанные сотрудники не найдены в сервисе Сотрудников");

        verify(employeeClient).findEmployees(filter);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void findForTimeSheet_shouldThrow_whenOtherFeignException() {
        EmployeeFilterRequestDto filter = mock(EmployeeFilterRequestDto.class);

        when(employeeClient.findEmployees(filter)).thenThrow(feignBadRequest());

        assertThatThrownBy(() -> facade.findForTimeSheet(filter))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Не удалось получить информацию из сервиса Сотрудников");

        verify(employeeClient).findEmployees(filter);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void findAllPagesForTimeSheet_shouldReturnEmpty_whenFirstResponseIsNull() {
        EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto();
        filter.setPage(0);

        when(employeeClient.findEmployees(filter)).thenReturn(null);

        List<EmployeeTimeSheetModel> result = facade.findAllPagesForTimeSheet(filter);

        assertThat(result).isEmpty();
        verify(employeeClient).findEmployees(filter);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void findAllPagesForTimeSheet_shouldReturnSinglePageContent_whenTotalPagesIsOne() {
        EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto();
        filter.setPage(0);

        PageResponseDto<EmployeeResponseDto> page0 = page(
            0,
            1,
            List.of(dto(1L), dto(2L)));
        when(employeeClient.findEmployees(filter)).thenReturn(page0);

        List<EmployeeTimeSheetModel> mapped = List.of(model(1L), model(2L));
        when(employeeMapper.toModelsList(page0.getContent())).thenReturn(mapped);

        List<EmployeeTimeSheetModel> result = facade.findAllPagesForTimeSheet(filter);

        assertThat(result).containsExactlyElementsOf(mapped);
        verify(employeeClient).findEmployees(filter);
        verify(employeeMapper).toModelsList(page0.getContent());
        verifyNoMoreInteractions(employeeClient, employeeMapper);
    }

    @Test
    void findAllPagesForTimeSheet_shouldReturnEmpty_whenSecondPageIsNull() {
        EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto();
        filter.setPage(0);

        PageResponseDto<EmployeeResponseDto> page0 = page(0, 2, List.of(dto(1L)));

        when(employeeClient.findEmployees(any(EmployeeFilterRequestDto.class)))
            .thenAnswer(inv -> {
                EmployeeFilterRequestDto req = inv.getArgument(0);
                return req.getPage() == 0 ? page0 : null;
            });

        when(employeeMapper.toModelsList(page0.getContent())).thenReturn(List.of(model(1L)));

        List<EmployeeTimeSheetModel> result = facade.findAllPagesForTimeSheet(filter);

        assertThat(result).isEmpty();

        verify(employeeClient, times(2)).findEmployees(any(EmployeeFilterRequestDto.class));
        verify(employeeMapper, times(1)).toModelsList(page0.getContent());
    }

    @Test
    void findAllPagesForTimeSheet_shouldThrowUpstreamService_whenNotFound() {
        EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto();
        filter.setPage(0);

        when(employeeClient.findEmployees(filter)).thenThrow(feignNotFound());

        assertThatThrownBy(() -> facade.findAllPagesForTimeSheet(filter))
            .isInstanceOf(OrngException.class)
            .hasMessageContaining("сотрудники не найдены");

        verify(employeeClient).findEmployees(filter);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void findAllPagesForTimeSheet_shouldThrowUpstreamService_whenFeignException() {
        EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto();
        filter.setPage(0);

        when(employeeClient.findEmployees(filter)).thenThrow(feignBadRequest());

        assertThatThrownBy(() -> facade.findAllPagesForTimeSheet(filter))
            .isInstanceOf(OrngException.class)
            .hasMessageContaining("Не удалось получить информацию");

        verify(employeeClient).findEmployees(filter);
        verifyNoInteractions(employeeMapper);
    }

}
