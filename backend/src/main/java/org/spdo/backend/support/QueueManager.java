package org.spdo.backend.support;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.models.Machine;
import org.spdo.backend.models.QueueObj;
import org.spdo.backend.models.enums.MachineStatus;
import org.spdo.backend.repository.QueuesRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class QueueManager {
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    public void recordReserve(QueueObj entry, Instant end) {
        if (entry.getCreatedAt().isBefore(end)) {
            jdbc.update("insert into reserve_history(machine_id,entered_at,left_at) values (?,?,?)",
                    entry.getMachine().getId(), java.sql.Timestamp.from(entry.getCreatedAt()),
                    java.sql.Timestamp.from(end));
        }
    }

    private final QueuesRepository queueRepository;

    @Transactional
    public void enqueue(Machine machine) {
        enqueue(machine, Instant.now());
    }

    public void enqueue(Machine machine, Instant enteredAt) {
        if (queueRepository.existsByMachine_Id(machine.getId())) return;

        int nextPosition = queueRepository
                .findFirstByLifecycle_IdOrderByPositionDesc(machine.getLifecycle().getId())
                .map(item -> item.getPosition() + 1)
                .orElse(1);

        QueueObj entry = new QueueObj();
        entry.setMachine(machine);
        entry.setLifecycle(machine.getLifecycle());
        entry.setPosition(nextPosition);
        entry.setCreatedAt(enteredAt);
        queueRepository.save(entry);
    }

    @Transactional
    public void remove(Integer machineId, Integer lifecycleId) {
        queueRepository.findByMachine_Id(machineId).ifPresent(entry -> recordReserve(entry, Instant.now()));
        queueRepository.deleteByMachine_Id(machineId);
        queueRepository.flush();
        normalize(lifecycleId);
    }

    @Transactional
    public void rebuild(Integer lifecycleId, Collection<Machine> machines) {
        List<QueueObj> current = queueRepository.findAllByLifecycle_IdOrderByPositionAsc(lifecycleId);
        Set<Integer> reserveIds = machines.stream()
                .filter(machine -> machine.getStatus() == MachineStatus.RESERVE)
                .map(Machine::getId)
                .collect(Collectors.toSet());

        current.stream()
                .filter(entry -> !reserveIds.contains(entry.getMachine().getId()))
                .forEach(queueRepository::delete);
        queueRepository.flush();

        Map<Integer, QueueObj> existing = current.stream()
                .filter(entry -> reserveIds.contains(entry.getMachine().getId()))
                .collect(Collectors.toMap(entry -> entry.getMachine().getId(), Function.identity(), (a, b) -> a));

        List<QueueObj> ordered = current.stream()
                .filter(entry -> reserveIds.contains(entry.getMachine().getId()))
                .sorted(Comparator.comparing(QueueObj::getPosition))
                .collect(Collectors.toCollection(ArrayList::new));

        machines.stream()
                .filter(machine -> machine.getStatus() == MachineStatus.RESERVE)
                .filter(machine -> !existing.containsKey(machine.getId()))
                .sorted(Comparator.comparing(Machine::getId))
                .forEach(machine -> {
                    QueueObj entry = new QueueObj();
                    entry.setMachine(machine);
                    entry.setLifecycle(machine.getLifecycle());
                    entry.setCreatedAt(Instant.now());
                    entry.setPosition(ordered.size() + 1);
                    ordered.add(entry);
                });

        renumber(ordered);
    }

    @Transactional
    public void normalize(Integer lifecycleId) {
        List<QueueObj> entries = queueRepository.findAllByLifecycle_IdOrderByPositionAsc(lifecycleId);
        renumber(entries);
    }

    private void renumber(List<QueueObj> entries) {
        // Use a positive temporary range so UNIQUE and CHECK(position > 0) can coexist.
        int currentMax = entries.stream().mapToInt(QueueObj::getPosition).max().orElse(0);
        int temporaryBase = currentMax + entries.size() + 1;
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setPosition(temporaryBase + i + 1);
        }
        queueRepository.saveAllAndFlush(entries);
        for (int i = 0; i < entries.size(); i++) entries.get(i).setPosition(i + 1);
        queueRepository.saveAllAndFlush(entries);
    }

    @Transactional(readOnly = true)
    public List<QueueObj> getEntries(Integer lifecycleId) {
        return queueRepository.findAllByLifecycle_IdOrderByPositionAsc(lifecycleId);
    }
}
