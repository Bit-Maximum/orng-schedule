package plugin.orng.schedule.controller;

import java.time.*;
import java.util.*;

import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.mock.mockito.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.*;

import plugin.orng.schedule.dto.EmployeeShiftsResponseDto;
import plugin.orng.schedule.dto.ShiftsCreateRequestDto;
import plugin.orng.schedule.dto.ShiftResponseDto;
import plugin.orng.schedule.dto.ShiftUpdateRequestDto;
import plugin.orng.schedule.entity.ShiftEntity;
import plugin.orng.schedule.mapper.ShiftMapper;
import plugin.orng.schedule.model.EmployeeShiftsModel;
import plugin.orng.schedule.model.ShiftsCreateModel;
import plugin.orng.schedule.model.ShiftUpdateModel;
import plugin.orng.schedule.service.*;
import plugin.orng.schedule.service.permission.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;

import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(ShiftController.class)
class ShiftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ShiftService shiftService;

    @MockBean
    private ShiftMapper shiftMapper;

    @MockBean
    private SchedulePermissionService schedulePermissionService;

    @Test
    void create_shouldReturn201_andListOfShifts() throws Exception {
        String authHeader = "Bearer test-token";

        ShiftsCreateRequestDto request = new ShiftsCreateRequestDto()
            .setEmployeeId(42L)
            .setOfficeId(1L)
            .setStartOn(LocalDate.of(2026, 1, 15))
            .setEndOn(LocalDate.of(2026, 1, 16))
            .setStartAt(LocalTime.of(9, 0))
            .setEndAt(LocalTime.of(18, 0));

        ShiftsCreateModel model = new ShiftsCreateModel(
            42L,
            1L,
            LocalDate.of(2026, 1, 15),
            LocalDate.of(2026, 1, 16),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        ShiftEntity entity = new ShiftEntity();

        ShiftResponseDto dto = new ShiftResponseDto()
            .setId(1001L)
            .setOfficeId(1L)
            .setEmployeeId(42L)
            .setScheduledOn(LocalDate.of(2026, 1, 15))
            .setStartAt(LocalTime.of(9, 0))
            .setEndAt(LocalTime.of(18, 0));

        when(shiftMapper.toModel(any(ShiftsCreateRequestDto.class)))
            .thenReturn(model);

        when(shiftService.create(eq(model)))
            .thenReturn(List.of(entity));

        when(shiftMapper.toDto(eq(entity)))
            .thenReturn(dto);

        mockMvc.perform(post("/shifts")
                .header("Authorization", authHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$[0].id").value(1001))
            .andExpect(jsonPath("$[0].officeId").value(1))
            .andExpect(jsonPath("$[0].employeeId").value(42))
            .andExpect(jsonPath("$[0].scheduledOn").value("2026-01-15"))
            .andExpect(jsonPath("$[0].startAt").value("09:00:00"))
            .andExpect(jsonPath("$[0].endAt").value("18:00:00"));

        verify(shiftMapper).toModel(any(ShiftsCreateRequestDto.class));
        verify(schedulePermissionService).check(authHeader, PermissionAction.CREATE_SHIFT, model);
        verify(shiftService).create(eq(model));
        verify(shiftMapper).toDto(eq(entity));
        verifyNoMoreInteractions(shiftMapper, shiftService, schedulePermissionService);
    }

    @Test
    void create_shouldReturn400_whenInvalidRequest() throws Exception {
        String authHeader = "Bearer test-token";

        ShiftsCreateRequestDto request = new ShiftsCreateRequestDto()
            .setEmployeeId(null)
            .setOfficeId(0L)
            .setStartOn(null)
            .setEndOn(null)
            .setStartAt(null)
            .setEndAt(null);

        mockMvc.perform(post("/shifts")
                .header("Authorization", authHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(shiftMapper, shiftService, schedulePermissionService);
    }

    @Test
    void getShifts_shouldReturn200_andGroupedResult_whenAllParamsProvided() throws Exception {
        ShiftEntity e1 = new ShiftEntity();
        e1.setEmployeeId(10L);

        EmployeeShiftsModel model = new EmployeeShiftsModel(10L, List.of(e1));

        EmployeeShiftsResponseDto dto = new EmployeeShiftsResponseDto()
            .setEmployeeId(10L)
            .setShifts(List.of(new ShiftResponseDto()
                .setId(1L)
                .setOfficeId(1L)
                .setEmployeeId(10L)
                .setScheduledOn(LocalDate.of(2026, 1, 10))
                .setStartAt(LocalTime.of(9, 0))
                .setEndAt(LocalTime.of(18, 0))
            ));

        when(shiftService.getShifts(
            eq(1L),
            eq(List.of(10L, 11L)),
            eq(LocalDate.of(2026, 1, 10)),
            eq(LocalDate.of(2026, 1, 12))
        )).thenReturn(List.of(model));

        when(shiftMapper.toDto(eq(model))).thenReturn(dto);

        mockMvc.perform(get("/shifts")
                .param("officeId", "1")
                .param("employeeId", "10", "11")
                .param("from", "2026-01-10")
                .param("to", "2026-01-12"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].employeeId").value(10))
            .andExpect(jsonPath("$[0].shifts[0].employeeId").value(10))
            .andExpect(jsonPath("$[0].shifts[0].officeId").value(1))
            .andExpect(jsonPath("$[0].shifts[0].scheduledOn").value("2026-01-10"));

        verify(shiftService).getShifts(
            1L,
            List.of(10L, 11L),
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12)
        );
        verify(shiftMapper).toDto(model);
        verifyNoMoreInteractions(shiftService, shiftMapper);
    }

    @Test
    void getShifts_shouldReturn200_whenAllParamsMissing() throws Exception {
        EmployeeShiftsModel model = new EmployeeShiftsModel(10L, List.of());
        EmployeeShiftsResponseDto dto = new EmployeeShiftsResponseDto()
            .setEmployeeId(10L)
            .setShifts(List.of());

        when(shiftService.getShifts(null, null, null, null))
            .thenReturn(List.of(model));

        when(shiftMapper.toDto(eq(model))).thenReturn(dto);

        mockMvc.perform(get("/shifts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].employeeId").value(10))
            .andExpect(jsonPath("$[0].shifts").isArray());

        verify(shiftService).getShifts(null, null, null, null);
        verify(shiftMapper).toDto(model);
        verifyNoMoreInteractions(shiftService, shiftMapper);
    }

    @Test
    void update_shouldReturn200_andUpdatedShift() throws Exception {
        String authHeader = "Bearer test-token";

        ShiftUpdateRequestDto request = new ShiftUpdateRequestDto()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(19, 0));

        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(19, 0));

        ShiftEntity updatedEntity = new ShiftEntity();

        ShiftResponseDto dto = new ShiftResponseDto()
            .setId(123L)
            .setOfficeId(1L)
            .setEmployeeId(10L)
            .setScheduledOn(LocalDate.of(2026, 1, 10))
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(19, 0));

        when(shiftMapper.toModel(any(ShiftUpdateRequestDto.class))).thenReturn(model);
        when(shiftService.update(eq(List.of(123L)), eq(model))).thenReturn(List.of(updatedEntity));
        when(shiftMapper.toDto(eq(updatedEntity))).thenReturn(dto);

        mockMvc.perform(put("/shifts")
                .header("Authorization", authHeader)
                .param("id", "123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(123))
            .andExpect(jsonPath("$[0].startAt").value("10:00:00"))
            .andExpect(jsonPath("$[0].endAt").value("19:00:00"));

        verify(shiftMapper).toModel(request);
        verify(schedulePermissionService).checkShiftIds(
            authHeader,
            PermissionAction.UPDATE_SHIFT,
            List.of(123L));
        verify(shiftService).update(List.of(123L), model);
        verify(shiftMapper).toDto(updatedEntity);

        verifyNoMoreInteractions(shiftService, shiftMapper, schedulePermissionService);
    }

    @Test
    void update_shouldReturn400_whenInvalidBody() throws Exception {
        String authHeader = "Bearer test-token";

        ShiftUpdateRequestDto request = new ShiftUpdateRequestDto()
            .setStartAt(null)
            .setEndAt(null);

        mockMvc.perform(put("/shifts")
                .header("Authorization", authHeader)
                .param("id", "123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(shiftMapper, shiftService, schedulePermissionService);
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        String authHeader = "Bearer test-token";

        mockMvc.perform(delete("/shifts")
                .header("Authorization", authHeader)
                .param("id", "10"))
            .andExpect(status().isNoContent());

        verify(schedulePermissionService).checkShiftIds(
            authHeader,
            PermissionAction.DELETE_SHIFT,
            List.of(10L));
        verify(shiftService).delete(List.of(10L));

        verifyNoMoreInteractions(shiftService, schedulePermissionService);
        verifyNoInteractions(shiftMapper);
    }

    @Test
    void getUpdatedAfter_ShouldThrow_WhenBadRequest() throws Exception {
        mockMvc.perform(get("/shifts/updated-after")
                .param("employeeId", "10")
                .param("changedAfter", "2026-03-01"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getUpdatedAfter_ShouldDelegate() throws Exception {
        Long employeeId = 10L;
        ZonedDateTime changedAfter = ZonedDateTime.of(2026, 3, 1, 11, 0, 0, 0, ZoneOffset.UTC);

        List<ShiftModel> models = List.of();
        List<ShiftExtendedDto> dtos = List.of();

        when(shiftService.getUpdatedAfter(employeeId, changedAfter)).thenReturn(models);
        when(shiftMapper.toDtosList(models)).thenReturn(dtos);

        mockMvc.perform(get("/shifts/updated-after")
                .param("employeeId", employeeId.toString())
                .param("changedAfter", "2026-03-01T11:00:00Z"))
            .andExpect(status().isOk());

        verify(shiftService).getUpdatedAfter(employeeId, changedAfter);
        verify(shiftMapper).toDtosList(models);
        verifyNoMoreInteractions(shiftService, shiftMapper);
    }

}