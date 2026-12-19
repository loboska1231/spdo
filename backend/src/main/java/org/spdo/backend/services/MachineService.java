package org.spdo.backend.services;

import org.spdo.backend.dtos.onRequest.MachineRequestDto;
import org.spdo.backend.dtos.onResponse.MachineResponseDto;
import org.spdo.backend.dtos.onResponse.StageHistoryResponseDto;

import java.util.List;

public interface MachineService {

    MachineResponseDto create(MachineRequestDto request);

    List<MachineResponseDto> getAll();

    MachineResponseDto getById(Integer id);

    MachineResponseDto update(
            Integer id,
            MachineRequestDto request
    );

    void delete(Integer id);

    MachineResponseDto deactivate(Integer id);

    MachineResponseDto activate(Integer id);

    List<StageHistoryResponseDto> getHistory(Integer id);
}
