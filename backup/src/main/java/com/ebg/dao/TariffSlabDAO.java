package com.ebg.dao;

import com.ebg.model.TariffSlab;
import java.util.List;

public interface TariffSlabDAO {
    List<TariffSlab> findByPlanId(long planId);
    long create(TariffSlab slab);
    boolean update(TariffSlab slab);
    boolean delete(long id);
}


