package com.pacsonmusicschool.backend.catalog.subject;

import com.pacsonmusicschool.backend.catalog.room.Room;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "subject")
@Getter
@Setter
@NoArgsConstructor
public class Subject {

    public Subject(String name, String description ){
        this.name = name;
        this.description = description;
    }

    // PRIMARY KEY
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    // NAME (varchar(100), NOT NULL)
    @NotBlank(message="Name is required")
    @Column(name="name", nullable=false, unique = true, length=100)
    private String name;

    // DESCRIPTION (varchar(100), NOT NULL)
    @Column(name="description", columnDefinition = "TEXT")
    private String description;

    // REQUIRED ROOM
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "required_room")
    private Room requiredRoom;

    // ACTIVE
    @Column(name="active", nullable = false)
    private Boolean active=true;
}
/*
subject
PK id (int, NOT NULL)
name (varchar(100), NOT NULL, unique)
description (text, nullable)
FK required_room_id (int, nullable, null = any room by priority)
active (boolean, NOT NULL, default true)
RULES

An ACTIVE subject must have exactly one PRIMARY teacher in teacher_subject. An inactive draft may have none.
If required_room_id is set, every session of the subject uses that room (checked in the service). Example: Drums = room C, Production = room A, Piano = null.
Indexes: (required_room_id).
 */
