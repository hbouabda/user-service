package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "skill")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "skill_id", columnDefinition = "uuid")
    private UUID skillId;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "image_url", length = 500)
    private String imageUrl;
}
