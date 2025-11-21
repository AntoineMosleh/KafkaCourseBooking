package com.example.coursebooking.application.service;

import com.example.coursebooking.application.port.out.CourseRepositoryPort;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InMemoryCourseRepository implements CourseRepositoryPort {
    private final Map<UUID, Integer> capacities = new HashMap<>();

    public void putCourse(UUID id, int capacity) {
        capacities.put(id, capacity);
    }

    @Override
    public boolean existsById(UUID id) {
        return capacities.containsKey(id);
    }

    @Override
    public boolean reserveSeat(UUID id) {
        Integer cap = capacities.get(id);
        if (cap == null || cap <= 0) return false;
        capacities.put(id, cap - 1);
        return true;
    }

    public int capacityOf(UUID id) {
        return capacities.getOrDefault(id, -1);
    }
}
