package plugin.orng.schedule.controller;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import plugin.orng.schedule.dto.AbsencesCreateRequestDto;
import plugin.orng.schedule.dto.AbsenceResponseDto;
import plugin.orng.schedule.entity.AbsenceEntity;
import plugin.orng.schedule.mapper.AbsenceMapper;
import plugin.orng.schedule.model.AbsencesCreateModel;
import plugin.orng.schedule.service.*;
import plugin.orng.schedule.service.permission.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(AbsenceController.class)
class AbsenceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AbsenceService absenceService;

    @MockBean
    private AbsenceMapper absenceMapper;

    @MockBean
    private SchedulePermissionService schedulePermissionService;

    @Test
    void create_shouldReturn201_andListOfAbsences() throws Exception {
        String authHeader = "Bearer test-token";

        AbsencesCreateRequestDto request = new AbsencesCreateRequestDto()
            .setEmployeeId(101L)
            .setAbsenceTypeId(1L)
            .setStartOn(LocalDate.of(2026, 1, 20))
            .setEndOn(LocalDate.of(2026, 1, 25));

        AbsencesCreateModel model = new AbsencesCreateModel(
            101L,
            1L,
            LocalDate.of(2026, 1, 20),
            LocalDate.of(2026, 1, 25)
        );

        AbsenceEntity entity = new AbsenceEntity();

        AbsenceResponseDto dto = new AbsenceResponseDto()
            .setId(5001L)
            .setEmployeeId(101L)
            .setAbsentOn(LocalDate.of(2026, 1, 22));

        when(absenceMapper.toModel(any(AbsencesCreateRequestDto.class))).thenReturn(model);
        when(absenceService.create(eq(model))).thenReturn(List.of(entity));
        when(absenceMapper.toDto(eq(entity))).thenReturn(dto);

        mockMvc.perform(post("/absences")
                .header("Authorization", authHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$[0].id").value(5001))
            .andExpect(jsonPath("$[0].employeeId").value(101))
            .andExpect(jsonPath("$[0].absentOn").value("2026-01-22"));

        verify(absenceMapper).toModel(any(AbsencesCreateRequestDto.class));
        verify(schedulePermissionService).check(authHeader, PermissionAction.CREATE_ABSENCE, model);
        verify(absenceService).create(eq(model));
        verify(absenceMapper).toDto(eq(entity));
        verifyNoMoreInteractions(absenceMapper, absenceService, schedulePermissionService);
    }

    @Test
    void create_shouldReturn400_whenInvalidRequest() throws Exception {
        String authHeader = "Bearer test-token";

        AbsencesCreateRequestDto request = new AbsencesCreateRequestDto()
            .setEmployeeId(null)
            .setAbsenceTypeId(0L)
            .setStartOn(null)
            .setEndOn(null);

        mockMvc.perform(post("/absences")
                .header("Authorization", authHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(absenceMapper, absenceService, schedulePermissionService);
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        String authHeader = "Bearer test-token";

        mockMvc.perform(delete("/absences")
                .header("Authorization", authHeader)
                .param("id", "77", "88"))
            .andExpect(status().isNoContent());

        verify(schedulePermissionService).checkAbsenceIds(
            authHeader,
            PermissionAction.DELETE_ABSENCE,
            List.of(77L, 88L));
        verify(absenceService).delete(eq(List.of(77L, 88L)));

        verifyNoMoreInteractions(absenceService, schedulePermissionService);
        verifyNoInteractions(absenceMapper);
    }

}
