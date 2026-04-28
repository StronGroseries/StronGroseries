package com.groseries.domain.repository;

import java.util.List;

public interface UnitRepository {
    List<String> findAll();
    void save(String name);
    void delete(String name);
}