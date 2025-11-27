package com.backend.tl1system_fwf_logistics_spring.app.fileManager.repository;

import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManager;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface FileManagerRepository extends CrudRepository<FileManager, UUID> {
}
