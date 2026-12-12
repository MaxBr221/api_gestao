package com.MaxBr221.GitHub.repository;

import com.MaxBr221.GitHub.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, Long> {
}
