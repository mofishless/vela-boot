package io.github.mofishless.vela.data;

import com.mybatisflex.annotation.EnumValue;

/**
 * 通用启停状态枚举。
 * <p>
 * 借助 MyBatis-Flex {@link EnumValue} 实现枚举与数据库整型值（{@code 1}-启用，{@code 0}-停用）自动互转。
 */
public enum EnableStatus {

    /** 启用状态（数据库存储值 1）。 */
    ENABLED(1, "启用"),
    /** 停用状态（数据库存储值 0）。 */
    DISABLED(0, "停用");

    private final int code;
    private final String desc;

    EnableStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 获取数据库存储整型编码。
     *
     * @return 状态编码（1-启用，0-停用）
     */
    @EnumValue
    public int getCode() {
        return code;
    }

    /**
     * 获取状态中文描述。
     *
     * @return 状态描述
     */
    public String getDesc() {
        return desc;
    }

    /**
     * 根据数据库整型编码解析对应枚举。
     *
     * @param code 状态编码，可为 {@code null}
     * @return 匹配的枚举常量；无匹配或入参为 {@code null} 时返回 {@code null}
     */
    public static EnableStatus ofCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (EnableStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
