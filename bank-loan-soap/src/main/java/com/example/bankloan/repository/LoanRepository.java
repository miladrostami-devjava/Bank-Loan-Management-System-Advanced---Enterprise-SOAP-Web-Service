package com.example.bankloan.repository;

import com.example.bankloan.entity.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<LoanEntity,Long> {
    List<LoanEntity> findByNationalId(String nationalId);
}
