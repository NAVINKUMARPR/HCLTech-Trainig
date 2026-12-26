package com.hcl.library.repository;

import com.hcl.library.entity.LoanRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRecordRepository extends JpaRepository<LoanRecord, Long> {
}
