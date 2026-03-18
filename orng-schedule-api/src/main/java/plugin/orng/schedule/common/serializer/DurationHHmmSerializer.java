package plugin.orng.schedule.common.serializer;

import java.io.*;
import java.time.*;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.databind.*;

public class DurationHHmmSerializer extends JsonSerializer<Duration> {

    @Override
    public void serialize(
        Duration value,
        JsonGenerator gen,
        SerializerProvider serializers
    ) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }

        long totalMinutes = value.toMinutes();
        long abs = Math.abs(totalMinutes);

        long hours = abs / 60;
        long minutes = abs % 60;

        gen.writeString("%02d:%02d".formatted(hours, minutes));
    }

}
