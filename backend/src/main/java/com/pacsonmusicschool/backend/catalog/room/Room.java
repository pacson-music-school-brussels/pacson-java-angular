package com.pacsonmusicschool.backend.catalog.room;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;


@Entity
@Table(name = "room")
@Getter
@Setter
@NoArgsConstructor
public class Room {

    public Room(String name){
        this.name = name;
    }

    // PRIMARY KEY
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // NAME (varchar(100), NOT NULL)
    @NotBlank(message = "Name is required")
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    // ACTIVE
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
