package org.spdo.backend.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.spdo.backend.dtos.response.QueueResponse;
import org.spdo.backend.models.QueueObj;

@Mapper(componentModel = "spring")
public interface QueueMapper {
    @Mapping(target = "machineId", source = "machine.id")
    @Mapping(target = "machineName", source = "machine.name")
    @Mapping(target = "lifecycleId", source = "lifecycle.id")
    QueueResponse toResponse(QueueObj queue);
}
