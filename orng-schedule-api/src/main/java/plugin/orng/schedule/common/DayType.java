package plugin.orng.schedule.common;

import com.fasterxml.jackson.annotation.*;

public enum DayType {

    WORK("work"),
    ABSENCE("absence"),
    EMPTY("empty");

    private final String value;

    DayType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
