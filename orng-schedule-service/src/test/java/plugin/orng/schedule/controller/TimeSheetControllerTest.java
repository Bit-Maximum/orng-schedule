package plugin.orng.schedule.controller;

import java.util.*;

import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.mock.mockito.*;
import org.springframework.test.web.servlet.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;

import plugin.orng.schedule.aggregator.base.*;
import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.mapper.timesheet.*;
import plugin.orng.schedule.model.*;

@WebMvcTest(TimeSheetController.class)
@AutoConfigureMockMvc(addFilters = false)
class TimeSheetControllerTest {

    @MockBean
    private TimeSheetAggregator timeSheetAggregator;

    @MockBean
    private TimeSheetMapper timeSheetMapper;

    @Autowired
    private MockMvc mvc;

    @Test
    void getTimesheetByOffice_shouldReturn200() throws Exception {

        TimesheetResponseDto response = new TimesheetResponseDto();
        when(timeSheetAggregator.buildTimeSheetByOffice(
            eq(10L),
            eq(null),
            eq(2026),
            eq(3)
        )).thenReturn(response);

        mvc.perform(get("/timesheets/by-office/10")
                .param("year", "2026")
                .param("month", "3"))
            .andExpect(status().isOk());

        verify(timeSheetAggregator)
            .buildTimeSheetByOffice(10L, null, 2026, 3);
    }

    @Test
    void getTimeSheetByRegion_shouldReturnResponse() throws Exception {
        long regionId = 77L;

        TimeSheetRequestModel request = new TimeSheetRequestModel(
            5L,
            2026,
            2
        );

        TimesheetResponseDto response = TimesheetResponseDto.builder()
            .data(Map.of())
            .build();

        when(timeSheetMapper.toModel(any(TimeSheetRegionRequestDto.class)))
            .thenReturn(request);

        when(timeSheetAggregator.buildTimeSheetByRegion(regionId, request))
            .thenReturn(response);

        mvc.perform(get("/timesheets/by-region/{regionId}", regionId)
                .param("positionId", String.valueOf(request.positionId()))
                .param("year", String.valueOf(request.year()))
                .param("month", String.valueOf(request.month()))
            )
            .andExpect(status().isOk());

        verify(timeSheetMapper).toModel(any(TimeSheetRegionRequestDto.class));
        verify(timeSheetAggregator).buildTimeSheetByRegion(regionId, request);
        verifyNoMoreInteractions(timeSheetAggregator, timeSheetMapper);
    }

}