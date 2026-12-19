package org.spdo.backend.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.spdo.backend.dtos.response.StageHistoryResponse;
import org.spdo.backend.models.StageHistory;

@Mapper(componentModel = "spring")
public interface StageHistoryMapper {
    @Mapping(target = "stageName", source = "stageNameSnapshot")
    StageHistoryResponse toResponse(StageHistory history);
}
