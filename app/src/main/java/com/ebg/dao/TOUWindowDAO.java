package com.ebg.dao;

import com.ebg.model.TOUWindow;
import java.util.List;

public interface TOUWindowDAO {
    List<TOUWindow> findByPlanId(long planId);
    long create(TOUWindow w);
    boolean update(TOUWindow w);
    boolean delete(long id);
}


