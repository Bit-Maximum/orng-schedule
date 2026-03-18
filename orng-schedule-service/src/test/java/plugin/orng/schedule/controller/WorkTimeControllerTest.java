package plugin.orng.schedule.controller;

import java.time.*;
import java.util.*;

import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.mock.mockito.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;

import plugin.orng.schedule.aggregator.base.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(controllers = WorkTimeController.class)
class WorkTimeControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    WorkTimeAggregator aggregator;

    @MockBean
    WorkTimeMapper mapper;

    @Test
    void createWorkTimes_shouldReturnOk_andDelegateToAggregator() throws Exception {
        String json = """
            {
              "items": [
                {
                  "employeeId": 1,
                  "officeId": 1,
                  "workedMinutes": 10,
                  "dateOn": "2026-01-15"
                }
              ]
            }
            """;

        List<WorkTimeModel> inModels = List.of(
            new WorkTimeModel(
                null,
                1L,
                1L,
                LocalDate.of(2026, 1, 15),
                10
            )
        );
        List<WorkTimeModel> outModels = List.of(
            new WorkTimeModel(
                100L,
                1L,
                1L, LocalDate.of(2026, 1, 15),
                10
            )
        );
        List<WorkTimeResponseDto> outDtos = List.of(
            new WorkTimeResponseDto(
                100L,
                1L,
                1L,
                10,
                LocalDate.of(2026, 1, 15)
            )
        );

        when(mapper.dtoToModelList(any())).thenReturn(inModels);
        when(aggregator.createWorkTimes(inModels)).thenReturn(outModels);
        when(mapper.toDtoList(outModels)).thenReturn(outDtos);

        mvc.perform(post("/worktimes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].id").value(100))
            .andExpect(jsonPath("$[0].employeeId").value(1))
            .andExpect(jsonPath("$[0].officeId").value(1))
            .andExpect(jsonPath("$[0].dateOn").value("2026-01-15"))
            .andExpect(jsonPath("$[0].workedMinutes").value(10));

        verify(mapper).dtoToModelList(any());
        verify(aggregator).createWorkTimes(inModels);
        verify(mapper).toDtoList(outModels);
        verifyNoMoreInteractions(mapper, aggregator);
    }

}