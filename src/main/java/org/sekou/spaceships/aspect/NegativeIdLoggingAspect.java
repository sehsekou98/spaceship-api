package org.sekou.spaceships.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class NegativeIdLoggingAspect {

    @Before("execution(* org.sekou.spaceships.service.SpaceshipService.findById(..)) && args(id)")
    public void logNegativeId(Long id) {
        if(id != null && id < 0) {
            log.warn("Spaceship requested with negative id: {}", id);
        }
    }

}
