package org.tasktracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tags")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany(mappedBy = "tags",fetch = FetchType.LAZY )
    private Set<Task> tasks = new HashSet<>();

    @Column(name = "tag_name",nullable = false, unique = true)
    private String name;

    @Column(name = "color", length = 7)
    @Builder.Default
    private String color = "#1877F2";

}
