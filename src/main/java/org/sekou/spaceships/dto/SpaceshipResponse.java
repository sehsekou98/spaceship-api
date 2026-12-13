package org.sekou.spaceships.dto;

import org.sekou.spaceships.model.Spaceship;

public record SpaceshipResponse (
        Long id,
        String name,
        String seriesOrMovie,
        String description
){

    public static SpaceshipResponse from(Spaceship ship) {
        return new SpaceshipResponse(
                ship.getId(),
                ship.getName(),
                ship.getSeriesOrMovie(),
                ship.getDescription()
        );
    }

}
