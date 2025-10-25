package com.ebg.dao;

import com.ebg.model.Setting;
import java.util.Optional;

public interface SettingDAO {
    Optional<Setting> findByName(String name);
}


