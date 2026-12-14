package io.github.mofishless.vela.example;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ItemConverter {

    ItemResult toResult(ItemParam param, Long id, Long totalCount);
}
