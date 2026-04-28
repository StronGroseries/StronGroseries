package com.groseries.application.mapper;

import com.groseries.application.dto.StoreDto;
import com.groseries.domain.entity.Store;

public class StoreMapper {

    public static StoreDto toDto(Store entity) {
        return new StoreDto(
            entity.getId(),
            entity.getName(),
            entity.getColor()
        );
    }

    public static Store toEntity(StoreDto dto) {
        Store entity = new Store();
        if (dto.id() != null) entity.setId(dto.id());
        entity.setName(dto.name());
        entity.setColor(dto.color());
        return entity;
    }
}