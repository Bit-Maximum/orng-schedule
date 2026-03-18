package plugin.orng.schedule.client.facade;

import java.nio.charset.*;
import java.util.*;

import feign.*;
import org.mockito.*;
import org.mockito.junit.jupiter.*;
import org.springframework.http.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.client.*;

@ExtendWith(MockitoExtension.class)
class OfficeFacadeTest {

    @Mock
    OfficeClient officeClient;

    @InjectMocks
    OfficeFacade facade;

    private static FeignException.NotFound feignNotFound() {
        Request request = Request.create(
            Request.HttpMethod.GET,
            "/offices/10/employees",
            Map.of(),
            null,
            StandardCharsets.UTF_8,
            null
        );
        return new FeignException.NotFound("not found", request, null, Map.of());
    }

    private static FeignException feignBadRequest() {
        Request request = Request.create(
            Request.HttpMethod.GET,
            "/offices/10/employees",
            Map.of(),
            null,
            StandardCharsets.UTF_8,
            null
        );
        return new FeignException.BadRequest("bad request", request, null, Map.of());
    }

    @Test
    void findEmployeeIdsOfOffice_shouldReturnBody_whenOk() {
        Long officeId = 10L;
        List<Long> body = List.of(1L, 2L, 3L);

        when(officeClient.findEmployeeIdsByOffice(officeId))
            .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        List<Long> result = facade.findEmployeeIdsOfOffice(officeId);

        assertThat(result).containsExactly(1L, 2L, 3L);
        verify(officeClient).findEmployeeIdsByOffice(officeId);
        verifyNoMoreInteractions(officeClient);
    }

    @Test
    void findEmployeeIdsOfOffice_shouldReturnEmptyList_whenResponseIsNull() {
        Long officeId = 10L;

        when(officeClient.findEmployeeIdsByOffice(officeId))
            .thenReturn(null);

        List<Long> result = facade.findEmployeeIdsOfOffice(officeId);

        assertThat(result).isEmpty();
        verify(officeClient).findEmployeeIdsByOffice(officeId);
        verifyNoMoreInteractions(officeClient);
    }

    @Test
    void findEmployeeIdsOfOffice_shouldReturnEmptyList_whenBodyIsNull() {
        Long officeId = 10L;

        when(officeClient.findEmployeeIdsByOffice(officeId))
            .thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        List<Long> result = facade.findEmployeeIdsOfOffice(officeId);

        assertThat(result).isEmpty();
        verify(officeClient).findEmployeeIdsByOffice(officeId);
        verifyNoMoreInteractions(officeClient);
    }

    @Test
    void findEmployeeIdsOfOffice_shouldReturnEmptyList_whenBodyIsEmpty() {
        Long officeId = 10L;

        when(officeClient.findEmployeeIdsByOffice(officeId))
            .thenReturn(new ResponseEntity<>(List.of(), HttpStatus.OK));

        List<Long> result = facade.findEmployeeIdsOfOffice(officeId);

        assertThat(result).isEmpty();
        verify(officeClient).findEmployeeIdsByOffice(officeId);
        verifyNoMoreInteractions(officeClient);
    }

    @Test
    void findEmployeeIdsOfOffice_shouldThrow_whenStatusIsNotOk() {
        Long officeId = 10L;

        when(officeClient.findEmployeeIdsByOffice(officeId))
            .thenReturn(new ResponseEntity<>(List.of(1L), HttpStatus.BAD_GATEWAY));

        assertThatThrownBy(() -> facade.findEmployeeIdsOfOffice(officeId))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Не удалось получить список сотрудников офиса из сервиса Офисов");

        verify(officeClient).findEmployeeIdsByOffice(officeId);
        verifyNoMoreInteractions(officeClient);
    }

    @Test
    void findEmployeeIdsOfOffice_shouldThrowUpstreamNotFound() {
        Long officeId = 10L;

        when(officeClient.findEmployeeIdsByOffice(officeId))
            .thenThrow(feignNotFound());

        assertThatThrownBy(() -> facade.findEmployeeIdsOfOffice(officeId))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Указанные офис не найден в сервисе Офисов");

        verify(officeClient).findEmployeeIdsByOffice(officeId);
        verifyNoMoreInteractions(officeClient);
    }

    @Test
    void findEmployeeIdsOfOffice_shouldThrowUpstreamGeneric() {
        Long officeId = 10L;

        when(officeClient.findEmployeeIdsByOffice(officeId))
            .thenThrow(feignBadRequest());

        assertThatThrownBy(() -> facade.findEmployeeIdsOfOffice(officeId))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Не удалось получить информацию из сервиса Офисов");

        verify(officeClient).findEmployeeIdsByOffice(officeId);
        verifyNoMoreInteractions(officeClient);
    }

}