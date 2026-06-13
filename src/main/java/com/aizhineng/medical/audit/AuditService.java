package com.aizhineng.medical.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditEventRepository repository;

    public AuditService(AuditEventRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditEventType type, String actor, String aggregateType, String aggregateId, String details) {
        repository.save(new AuditEvent(type, actor, aggregateType, aggregateId, details));
    }
}
