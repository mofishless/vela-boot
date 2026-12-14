package io.github.mofishless.vela.data;

import com.mybatisflex.annotation.EnumValue;

public enum EnableStatus {

    ENABLED(1, "启用"),
    DISABLED(0, "停用");

    private final int code;
    private final String desc;

    EnableStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @EnumValue
    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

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
