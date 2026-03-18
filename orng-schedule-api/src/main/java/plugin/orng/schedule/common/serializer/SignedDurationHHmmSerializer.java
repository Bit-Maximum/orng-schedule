package plugin.orng.schedule.common.serializer;

import java.io.*;
import java.time.*;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.databind.*;

public class SignedDurationHHmmSerializer extends JsonSerializer<Duration> {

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
        if (totalMinutes == 0) {
            gen.writeString("00:00");
            return;
        }

        String sign = totalMinutes < 0 ? "-" : "+";
        long abs = Math.abs(totalMinutes);

        long hours = abs / 60;
        long minutes = abs % 60;

        gen.writeString(sign + "%02d:%02d".formatted(hours, minutes));
    }

}
