package plugin.orng.schedule.controller;

import java.util.*;

import lombok.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.api.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.service.*;

@RestController
@RequiredArgsConstructor
public class AbsenceTypeController implements AbsenceTypeApi {

    private final AbsenceTypeService absenceTypeService;

    private final AbsenceTypeMapper absenceTypeMapper;

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public List<AbsenceTypeResponseDto> getTypes() {
        return absenceTypeService.getTypes().stream()
            .map(absenceTypeMapper::toDto)
            .toList();
    }

}
