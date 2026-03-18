package plugin.orng.schedule.service;

import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.repository.*;

@Service
@RequiredArgsConstructor
public class AbsenceTypeService {

    private static final Comparator<AbsenceTypeEntity> ABSENCE_TYPE_SORT =
        Comparator.comparing(AbsenceTypeEntity::getCode, String.CASE_INSENSITIVE_ORDER);

    private final AbsenceTypeRepository absenceTypeRepository;

    @Transactional(readOnly = true)
    public List<AbsenceTypeEntity> getTypes() {
        return absenceTypeRepository.findAll().stream()
            .sorted(ABSENCE_TYPE_SORT)
            .toList();
    }

}
