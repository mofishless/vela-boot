package io.github.mofishless.vela.core.context;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContextUser {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private Long userId;

    private String username;

    private String nickname;

    private String orgNo;

    private List<String> roles;

    private List<String> permissions;

    private DataScope dataScope;

    private Map<String, String> attributes;

    public String serialize() {
        try {
            return OBJECT_MAPPER.writeValueAsString(this);
        } catch (JsonProcessingException error) {
            throw new IllegalStateException("Failed to serialize ContextUser", error);
        }
    }

    public static ContextUser deserialize(String json) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, ContextUser.class);
        } catch (Exception ignored) {
            return null;
        }
    }
}
