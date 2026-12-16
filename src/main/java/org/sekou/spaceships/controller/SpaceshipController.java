package org.sekou.spaceships.controller;

import jakarta.validation.Valid;
import org.sekou.spaceships.dto.SpaceshipRequest;
import org.sekou.spaceships.dto.SpaceshipResponse;
import org.sekou.spaceships.service.SpaceshipService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/spaceships")
public class SpaceshipController {
    private final SpaceshipService service;

    public SpaceshipController(SpaceshipService service) {

        this.service = service;
    }

    @GetMapping
    public Page<SpaceshipResponse> findAll(
            @PageableDefault(size = 10, sort = "id") Pageable pageable ) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    public SpaceshipResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/search")
    public Page<SpaceshipResponse> search(
            @RequestParam String name,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.searchByName(name, pageable);
    }

    @PostMapping
    public ResponseEntity<SpaceshipResponse> create( @Valid @RequestBody SpaceshipRequest request) {
        SpaceshipResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public SpaceshipResponse update(
            @PathVariable Long id,
            @Valid @RequestBody SpaceshipRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
