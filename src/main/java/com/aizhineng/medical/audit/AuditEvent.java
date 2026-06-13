package com.aizhineng.medical.audit;

import com.aizhineng.medical.common.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_events")
public class AuditEvent extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private AuditEventType type;

    @Column(length = 128)
    private String actor;

    @Column(length = 128)
    private String aggregateType;

    @Column(length = 128)
    private String aggregateId;

    @Column(length = 1024)
    private String details;

    protected AuditEvent() {
    }

    public AuditEvent(AuditEventType type, String actor, String aggregateType, String aggregateId, String details) {
        this.type = type;
        this.actor = actor;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.details = details;
    }

    public Long getId() {
        return id;
    }

    public AuditEventType getType() {
        return type;
    }

    public String getActor() {
        return actor;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public String getDetails() {
        return details;
    }
}
