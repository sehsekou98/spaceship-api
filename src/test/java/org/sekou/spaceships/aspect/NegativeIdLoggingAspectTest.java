package org.sekou.spaceships.aspect;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import org.sekou.spaceships.exception.SpaceshipNotFoundException;
import org.sekou.spaceships.model.Spaceship;
import org.sekou.spaceships.repository.SpaceshipRepository;
import org.sekou.spaceships.service.SpaceshipService;
import org.slf4j.LoggerFactory;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;


import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;



public class NegativeIdLoggingAspectTest {

    private final SpaceshipRepository repository = mock(SpaceshipRepository.class);
    private ListAppender<ILoggingEvent> logs;
    private Logger aspectLogger;
    private SpaceshipService proxiedService;


    @BeforeEach
    void setUp() {
        aspectLogger = (Logger) LoggerFactory.getLogger(NegativeIdLoggingAspect.class);
        logs = new ListAppender<>();
        logs.start();
        aspectLogger.addAppender(logs);

        AspectJProxyFactory factory = new AspectJProxyFactory(new SpaceshipService(repository));
        factory.addAspect(new NegativeIdLoggingAspect());
        proxiedService = factory.getProxy();
    }

    @AfterEach
    void tearDown() {
        aspectLogger.detachAppender(logs);
    }

    @Test
    void logsWarning_whenIdIsNegative() {
        when(repository.findById(-1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> proxiedService.findById(-1L))
                .isInstanceOf(SpaceshipNotFoundException.class);

        assertThat(logs.list).hasSize(1);
        assertThat(logs.list.get(0).getLevel()).isEqualTo(Level.WARN);
        assertThat(logs.list.get(0).getFormattedMessage()).contains("-1");
    }

    @Test
    void logsNothing_whenIdIsPositive() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(new Spaceship("X-Wing", "Star Wars", null)));

        proxiedService.findById(1L);
        assertThat(logs.list).isEmpty();
    }
}
