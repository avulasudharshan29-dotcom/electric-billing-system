package com.ebg.dao;

import com.ebg.model.TariffPlan;
import java.util.List;
import java.util.Optional;

public interface TariffPlanDAO {
    Optional<TariffPlan> findById(long id);
    Optional<TariffPlan> findByName(String name);
    List<TariffPlan> findAll(int limit, int offset);
    long create(TariffPlan plan);
    boolean update(TariffPlan plan);
    boolean delete(long id);
}


