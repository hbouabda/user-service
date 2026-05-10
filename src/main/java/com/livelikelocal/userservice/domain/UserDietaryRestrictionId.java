package com.livelikelocal.userservice.domain;

import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class UserDietaryRestrictionId implements Serializable {
    private UUID userId;
    private String restriction;
}
