package plugin.orng.schedule.model;

import java.time.*;

import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
public class ShiftUpdateModel {

    private LocalTime startAt;

    private LocalTime endAt;

}
