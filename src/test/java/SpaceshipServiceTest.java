import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sekou.spaceships.dto.SpaceshipRequest;
import org.sekou.spaceships.dto.SpaceshipResponse;
import org.sekou.spaceships.exception.SpaceshipNotFoundException;
import org.sekou.spaceships.model.Spaceship;
import org.sekou.spaceships.repository.SpaceshipRepository;
import org.sekou.spaceships.service.SpaceshipService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class SpaceshipServiceTest {

    @Mock
    private SpaceshipRepository repository;
    @InjectMocks
    private SpaceshipService service;

    // Spaceship has no setId, so tests set it by reflection

    private Spaceship ship (Long id, String name){
        Spaceship ship = new Spaceship(name, "Star Wars", "Rebel starfighter");
        ReflectionTestUtils.setField(ship,"id",id);
        return ship;
    }

    @Test
    void findById_returnsShip_whenExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(ship(1L, "X-Wing")));

        SpaceshipResponse result = service.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("X-Wing");


    }

    @Test
    void findById_throwsNotFound_whenMissing(){
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->service.findById(99L))
                .isInstanceOf(SpaceshipNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void searchByName_mapsEntitiesToResponses() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findByNameContainingIgnoreCase("wing", pageable))
                .thenReturn(new PageImpl<>(List.of(ship(1L, "X-Wing"))));

        Page<SpaceshipResponse> result = service.searchByName("wing", pageable);

        assertThat(result.getContent())
                .extracting(SpaceshipResponse::name)
                .containsExactly("X-Wing");
    }

    @Test
    void create_savesShipAndReturnsGeneratedId() {
        when(repository.save(any(Spaceship.class))).thenAnswer(invocation -> {
            Spaceship saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved,"id",10L);
            return saved;
        });

        SpaceshipResponse result = service.create(
                new SpaceshipRequest("Death Star", "Star Wars", "Battle station"));

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.name()).isEqualTo("Death Star");
    }

    @Test
    void update_changeFields_whenShipExists() {
        Spaceship existing = ship(1L, "X-Wing");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Spaceship.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SpaceshipResponse result = service.update(
                1L, new SpaceshipRequest("X-Wing T-65", "Star Wars", "Updated"));

        assertThat(result.name()).isEqualTo("X-Wing T-65");
        assertThat(existing.getDescription()).isEqualTo("Updated");
    }
    @Test
    void update_throwsNotFound_andSaveNothing_whenMissing(){
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->service.update(
                99L, new SpaceshipRequest("Ghost", "Nowhere", null)))
        .isInstanceOf(SpaceshipNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void delete_removesShip_whenItExists() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_throwNotFound_andDeletedNothing_whenMissing(){
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() ->service.delete(99L))
        .isInstanceOf(SpaceshipNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

}
