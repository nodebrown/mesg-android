package com.lacosec.mesg.daos;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.lacosec.mesg.models.SettingEntity;

import java.util.List;

@Dao
public interface SettingEntityDao {

    @Query("SELECT * from settings WHERE `key`=:key LIMIT 1")
    SettingEntity getSetting(String key);

    @Query("SELECT * from settings")
    List<SettingEntity> getAllSettings();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SettingEntity settingEntity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(SettingEntity... settingEntities);
}
