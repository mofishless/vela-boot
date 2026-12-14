package io.github.mofishless.vela.web;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public final class JsonCountSerializer extends StdSerializer<Number> {

    public JsonCountSerializer() {
        super(Number.class);
    }

    @Override
    public void serialize(Number value, JsonGenerator generator, SerializerProvider provider) throws IOException {
        generator.writeNumber(value.longValue());
    }
}
