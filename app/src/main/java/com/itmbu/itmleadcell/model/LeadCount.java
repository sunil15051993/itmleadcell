package com.itmbu.itmleadcell.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "leadcount",
        indices = {@Index(value = {"leadCount"}, unique = true)}
)
public class LeadCount {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int total;
    @NonNull
    private String leadCount;



}
