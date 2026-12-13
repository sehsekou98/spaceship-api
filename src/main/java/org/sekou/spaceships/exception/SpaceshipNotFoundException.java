package org.sekou.spaceships.exception;

public class SpaceshipNotFoundException extends RuntimeException{
    public SpaceshipNotFoundException(Long id){
        super("Spaceship with id: "+id+" not found");
    }
}
