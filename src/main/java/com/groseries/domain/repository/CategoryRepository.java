package com.groseries.domain.repository;

import java.util.List;

public interface CategoryRepository {
    List<String> findAll();
    void save(String name);
    void delete(String name);
}