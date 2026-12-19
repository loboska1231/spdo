package org.spdo.backend.mappers;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.spdo.backend.dtos.request.LifecycleRequest;
import org.spdo.backend.dtos.response.LifecycleResponse;
import org.spdo.backend.models.Lifecycle;

@Mapper(componentModel = "spring", uses = StageMapper.class)
public interface LifecycleMapper {
    LifecycleResponse toResponse(Lifecycle lifecycle);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "availableEmployees", ignore = true)
    Lifecycle toEntity(LifecycleRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "availableEmployees", ignore = true)
    void updateEntity(LifecycleRequest request, @MappingTarget Lifecycle lifecycle);
}
