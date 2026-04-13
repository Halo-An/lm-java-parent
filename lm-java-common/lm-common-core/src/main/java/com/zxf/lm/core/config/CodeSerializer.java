package com.zxf.lm.core.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;

/**
 * 针对jackson统一配置单独对responseEntity的code字段进行序列化，将其转换为int类型
 *
 * @author xjr
 */
public class CodeSerializer extends JsonSerializer<Object> {
    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeNumber(Integer.parseInt(value.toString()));
    }
}
