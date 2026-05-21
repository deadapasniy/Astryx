package com.example.astryx.repository;

import com.example.astryx.entity.PcBuild;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PcBuildRepository extends JpaRepository<PcBuild, Long> {

}