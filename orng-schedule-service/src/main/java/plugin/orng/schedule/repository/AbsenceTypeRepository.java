package plugin.orng.schedule.repository;

import java.util.*;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.entity.*;

@Repository
public interface AbsenceTypeRepository extends JpaRepository<AbsenceTypeEntity, Long> {

}
