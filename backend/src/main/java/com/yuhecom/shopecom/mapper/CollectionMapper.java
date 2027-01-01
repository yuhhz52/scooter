package com.yuhecom.shopecom.mapper;

import com.yuhecom.shopecom.dto.CollectionDto;
import com.yuhecom.shopecom.entity.Collection;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CollectionMapper {

    CollectionDto toDto(Collection entity);

    List<CollectionDto> toDtoList(List<Collection> entities);
}
