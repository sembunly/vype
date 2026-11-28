package com.sembunly.vype.modules.user.repository;

import com.sembunly.vype.modules.user.entity.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserSettingsRepository extends JpaRepository<UserSettings, UUID> { }
