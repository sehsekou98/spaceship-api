package org.sekou.spaceships.service;

import org.sekou.spaceships.dto.SpaceshipRequest;
import org.sekou.spaceships.dto.SpaceshipResponse;
import org.sekou.spaceships.exception.SpaceshipNotFoundException;
import org.sekou.spaceships.model.Spaceship;
import org.sekou.spaceships.repository.SpaceshipRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpaceshipService {
    private final SpaceshipRepository repository;

    public SpaceshipService(SpaceshipRepository repository){

        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<SpaceshipResponse> findAll(Pageable pageable){
        return repository.findAll(pageable).map(SpaceshipResponse::from);
    }
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "spaceships", key = "#id")
    public SpaceshipResponse findById(Long id){
        return repository.findById(id)
                .map(SpaceshipResponse::from)
                .orElseThrow(() -> new SpaceshipNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<SpaceshipResponse> searchByName(String name, Pageable pageable){
        return repository.findByNameContainingIgnoreCase(name, pageable)
                .map(SpaceshipResponse::from);
    }

    @Transactional
    public SpaceshipResponse create(SpaceshipRequest request){
        Spaceship ship = new Spaceship(
                request.name(), request.seriesOrMovie(), request.description());

        return SpaceshipResponse.from(repository.save(ship));
    }

    @Transactional
    @CachePut(cacheNames = "spaceships", key = "#id")
    public SpaceshipResponse update(Long id, SpaceshipRequest request){
        Spaceship ship = repository.findById(id)
                .orElseThrow(() -> new SpaceshipNotFoundException(id));
        ship.setName(request.name());
        ship.setSeriesOrMovie(request.seriesOrMovie());
        ship.setDescription(request.description());
        return SpaceshipResponse.from(repository.save(ship));
    }

    @Transactional
    @CacheEvict(cacheNames = "spaceships", key = "#id")
    public void delete(Long id) {
        if (!repository.existsById(id)){
            throw new SpaceshipNotFoundException(id);
        }

        repository.deleteById(id);
}

}