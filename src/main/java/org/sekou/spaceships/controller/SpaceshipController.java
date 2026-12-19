package org.sekou.spaceships.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.sekou.spaceships.dto.SpaceshipRequest;
import org.sekou.spaceships.dto.SpaceshipResponse;
import org.sekou.spaceships.service.SpaceshipService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
@Tag(name = "Spaceships", description = "Creat, read, update, and delete spaceships")
@RestController
@RequestMapping("/api/spaceships")
public class SpaceshipController {
    private final SpaceshipService service;

    public SpaceshipController(SpaceshipService service) {

        this.service = service;
    }

    @GetMapping
    public Page<SpaceshipResponse> findAll(
       @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable ) {
        return service.findAll(pageable);
    }
    @Operation(summary = "Get a spaceship by id")
    @ApiResponse(responseCode = "404", description = "Spaceship not found")
    @GetMapping("/{id}")
    public SpaceshipResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(summary = "Search spaceships by part of the name, ignoring case")
    @GetMapping("/search")
    public Page<SpaceshipResponse> search(
            @RequestParam String name,
            @ParameterObject
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.searchByName(name, pageable);
    }

    @Operation(summary = "Create spaceship", description = "create spaceship by filling in all requires infos")
    @PostMapping
    public ResponseEntity<SpaceshipResponse> create( @Valid @RequestBody SpaceshipRequest request) {
        SpaceshipResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
    @Operation(summary = "update spaceship", description = "Update spaceship by an id")
    @PutMapping("/{id}")
    public SpaceshipResponse update(
            @PathVariable Long id,
            @Valid @RequestBody SpaceshipRequest request) {
        return service.update(id, request);
    }
     @Operation(summary = "Delete spaceship by id", description = "Delete a spaceship by itùs id")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
