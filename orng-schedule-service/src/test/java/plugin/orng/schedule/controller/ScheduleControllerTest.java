package plugin.orng.schedule.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import plugin.orng.catalog.dto.*;
import plugin.orng.catalog.filter.*;
import plugin.orng.office.dto.*;
import plugin.orng.office.filter.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.mapper.ScheduleMapper;
import plugin.orng.schedule.model.EmployeeScheduleModel;
import plugin.orng.schedule.model.ScheduleModel;
import plugin.orng.schedule.service.*;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(ScheduleController.class)
class ScheduleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ScheduleService scheduleService;

    @MockBean
    private ScheduleMapper scheduleMapper;

    @MockBean
    private ScheduleReferenceDataService referenceDataService;

    @Test
    void getOfficeScheduleByOffice_shouldReturn200_andScheduleDto() throws Exception {

        long officeId = 1L;
        int year = 2026;
        int month = 1;

        ShiftEntity shift = new ShiftEntity();
        shift.setId(1001L);
        shift.setOfficeId(officeId);
        shift.setEmployeeId(101L);
        shift.setScheduledOn(LocalDate.of(2026, 1, 15));
        shift.setStartAt(LocalTime.of(9, 0));
        shift.setEndAt(LocalTime.of(18, 0));

        EmployeeScheduleModel empModel = new EmployeeScheduleModel(
            101L,
            55L,
            "Иванов Иван",
            false,
            null,
            List.of(shift),
            List.of()
        );

        ScheduleModel model = new ScheduleModel(
            Map.of("Кассир", List.of(empModel))
        );

        when(scheduleService.getOfficeScheduleByOffice(eq(officeId), isNull(), eq(year), eq(month)))
            .thenReturn(model);

        Map<Long, CityDto> citiesById = Map.of(55L, new CityDto(55L, "Moscow", 1L));
        Map<Long, OfficeDto> officesById = Map.of(
            1L,
            new OfficeDto(1L, "OFC-1", "Офис 1", "с. Хурба", 1, 1, 1));

        when(referenceDataService.fetchForSchedule(eq(model)))
            .thenReturn(new ScheduleReferenceDataService.ReferenceData(citiesById, officesById));

        ScheduleResponseDto response = new ScheduleResponseDto()
            .setData(Map.of(
                "Кассир",
                List.of(
                    new EmployeeScheduleResponseDto()
                        .setId(101L)
                        .setFullName("Иванов Иван")
                        .setSubstitutionGroup(false)
                        .setCity(new CityDto(55L, "Moscow", 1L))
                        .setShifts(List.of(
                            new ShiftWithOfficeInfoResponseDto()
                                .setId(1001L)
                                .setEmployeeId(101L)
                                .setScheduledOn(LocalDate.of(2026, 1, 15))
                                .setStartAt(LocalTime.of(9, 0))
                                .setEndAt(LocalTime.of(18, 0))
                                .setOffice(new OfficeDto(
                                    1L,
                                    "OFC-1",
                                    "Офис 1",
                                    "с. Хурба",
                                    1,
                                    1,
                                    1))
                        ))
                        .setAbsences(List.of())
                )
            ));

        when(scheduleMapper.toDto(eq(model), eq(citiesById), eq(officesById)))
            .thenReturn(response);

        mockMvc.perform(get("/schedules/by-office/{officeId}", officeId)
                .param("year", String.valueOf(year))
                .param("month", String.valueOf(month)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.Кассир[0].id").value(101))
            .andExpect(jsonPath("$.data.Кассир[0].fullName").value("Иванов Иван"))
            .andExpect(jsonPath("$.data.Кассир[0].substitutionGroup").value(false))
            .andExpect(jsonPath("$.data.Кассир[0].city.id").value(55))
            .andExpect(jsonPath("$.data.Кассир[0].shifts[0].id").value(1001))
            .andExpect(jsonPath("$.data.Кассир[0].shifts[0].office.id").value(1));

        verify(scheduleService)
            .getOfficeScheduleByOffice(eq(officeId), isNull(), eq(year), eq(month));

        verify(referenceDataService).fetchForSchedule(eq(model));
        verify(scheduleMapper).toDto(eq(model), eq(citiesById), eq(officesById));

        verifyNoMoreInteractions(scheduleService, referenceDataService, scheduleMapper);
    }

    @Test
    void getOfficeScheduleByOffice_shouldReturn400_whenMissingParams() throws Exception {

        mockMvc.perform(get("/schedules/by-office/{officeId}", 1L))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(scheduleService, scheduleMapper, referenceDataService);
    }

    @Test
    void getOfficeScheduleByOffice_shouldReturn400_whenOfficeIdInvalid() throws Exception {

        mockMvc.perform(get("/schedules/by-office/{officeId}", -1L)
                .param("year", "2026")
                .param("month", "1"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(scheduleService, scheduleMapper, referenceDataService);
    }

    @Test
    void getOfficeScheduleByOffice_shouldReturn400_whenMonthOutOfRange() throws Exception {

        mockMvc.perform(get("/schedules/by-office/{officeId}", 1L)
                .param("year", "2026")
                .param("month", "13"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(scheduleService, scheduleMapper, referenceDataService);
    }

    @Test
    void getOfficeScheduleByOffice_shouldReturn400_whenYearTooSmall() throws Exception {

        mockMvc.perform(get("/schedules/by-office/{officeId}", 1L)
                .param("year", "1999")
                .param("month", "1"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(scheduleService, scheduleMapper, referenceDataService);
    }

    @Test
    void getOfficeScheduleByOffice_shouldReturn400_whenPositionIdInvalid() throws Exception {

        mockMvc.perform(get("/schedules/by-office/{officeId}", 1L)
                .param("year", "2026")
                .param("month", "1")
                .param("positionId", "0"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(scheduleService, scheduleMapper, referenceDataService);
    }

}
