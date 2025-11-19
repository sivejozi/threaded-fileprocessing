package com.sive.repository;

import com.sive.service.FileJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusRepository extends JpaRepository<FileJob, Long> {
}