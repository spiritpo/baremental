package com.example.baremental.Deserializer;

import com.example.baremental.Entity.DpuResponse;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

public class DataDeserializer extends JsonDeserializer<DpuResponse.Data> {
    @Override
    public DpuResponse.Data deserialize(JsonParser p, DeserializationContext ctxt)
            throws IOException {

        if (p.currentToken() == JsonToken.VALUE_STRING) {
            String value = p.getText();
            if (value.isEmpty()) {
                return null; // 空字符串返回 null
            }
        }

        // 正常解析对象
        return p.readValueAs(DpuResponse.Data.class);
    }
}