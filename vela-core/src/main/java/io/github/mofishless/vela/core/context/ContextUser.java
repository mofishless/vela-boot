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

/**
 * 当前登录用户的身份与权限快照。
 * <p>
 * 推荐在登录成功后以 JSON 字符串形式写入会话缓存，在请求入口加载到 {@link UserContext}，
 * 避免业务处理、审计填充和数据权限过滤反复回表查询。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContextUser {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /** 用户唯一标识。 */
    private Long userId;

    /** 登录用户名。 */
    private String username;

    /** 用户展示昵称。 */
    private String nickname;

    /** 所属组织编码，可用于审计字段填充与组织数据权限过滤。 */
    private String orgNo;

    /** 角色编码列表；为 {@code null} 表示会话未缓存角色信息。 */
    private List<String> roles;

    /** 权限标识列表；为 {@code null} 表示会话未缓存权限信息。 */
    private List<String> permissions;

    /** 行级数据权限范围快照；为 {@code null} 表示尚未解析。 */
    private DataScope dataScope;

    /** 业务自定义扩展属性（如工号、租户 ID、邮箱等）。 */
    private Map<String, String> attributes;

    /**
     * 将当前身份快照序列化为 JSON 字符串。
     * <p>
     * 使用 JSON 字符串作为分布式会话载体，可避免跨序列化器反序列化为无类型 {@code Map}。
     *
     * @return JSON 字符串
     * @throws IllegalStateException 序列化失败时抛出
     */
    public String serialize() {
        try {
            return OBJECT_MAPPER.writeValueAsString(this);
        } catch (JsonProcessingException error) {
            throw new IllegalStateException("Failed to serialize ContextUser", error);
        }
    }

    /**
     * 从 JSON 字符串反序列化身份快照。
     *
     * @param json 会话中保存的 JSON 字符串
     * @return 反序列化后的身份快照；入参为空或格式损坏时返回 {@code null}
     */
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
