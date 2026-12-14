package io.github.mofishless.vela.example;

import org.mapstruct.Mapper;

/**
 * 示例对象映射器，验证 Lombok + MapStruct 在 {@code vela-parent} APT 配置下的协同工作。
 */
@Mapper(componentModel = "spring")
public interface ItemConverter {

    /**
     * 将请求入参与服务端生成字段组装为响应对象。
     *
     * @param param      新建条目入参
     * @param id         雪花主键 ID
     * @param totalCount 统计数量
     * @return 条目响应对象
     */
    ItemResult toResult(ItemParam param, Long id, Long totalCount);
}
