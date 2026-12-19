package org.spdo.backend.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.spdo.backend.dtos.request.StageRequest;
import org.spdo.backend.dtos.response.StageResponse;
import org.spdo.backend.models.Stage;

@Mapper(componentModel = "spring")
public interface StageMapper {
    StageResponse toResponse(Stage stage);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lifecycle", ignore = true)
    Stage toEntity(StageRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lifecycle", ignore = true)
    void updateEntity(StageRequest request, @MappingTarget Stage stage);
}
