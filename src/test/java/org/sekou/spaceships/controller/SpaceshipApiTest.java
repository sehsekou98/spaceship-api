package org.sekou.spaceships.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.sekou.spaceships.dto.SpaceshipResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc; // Boot 3: see 8b.1
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
@ExtendWith(OutputCaptureExtension.class)
class SpaceshipApiTest {

    private static final String VALID_BODY = """
            {"name":"Death Star","seriesOrMovie":"Star Wars","description":"Battle station"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CacheManager cacheManager;

    private Cache cache() {
        return cacheManager.getCache("spaceships");
    }

    @BeforeEach
    void clearCache() {
        cache().clear();
    }

    // ----- Reading -----

    @Test
    void list_returnsFirstPage() throws Exception {
        mockMvc.perform(get("/api/spaceships").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(5));
    }

    @Test
    void getById_returnsShip() throws Exception {
        mockMvc.perform(get("/api/spaceships/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("X-Wing"));
    }

    @Test
    void getById_returns404ProblemDetail_whenMissing() throws Exception {
        mockMvc.perform(get("/api/spaceships/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Spaceship Not Found"))
                .andExpect(jsonPath("$.detail").value("Spaceship with id: 999 not found"));
    }

    @Test
    void getById_withNegativeId_returns404_andAspectLogsWarning(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/api/spaceships/-1"))
                .andExpect(status().isNotFound());

        assertThat(output).contains("Spaceship requested with negative id: -1");
    }

    @Test
    void getById_withNonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/spaceships/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void search_findsShipsByPartOfName_ignoringCase() throws Exception {
        mockMvc.perform(get("/api/spaceships/search").param("name", "WING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("X-Wing"));
    }

    @Test
    void search_withoutNameParameter_returns400() throws Exception {
        mockMvc.perform(get("/api/spaceships/search"))
                .andExpect(status().isBadRequest());
    }

    // ----- Writing -----

    @Test
    void create_returns201WithLocation() throws Exception {
        mockMvc.perform(post("/api/spaceships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Death Star"));
    }

    @Test
    void create_withInvalidBody_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/spaceships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","description":"x"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("name is required"))
                .andExpect(jsonPath("$.errors.seriesOrMovie").value("seriesOrMovie is required"));
    }

    @Test
    void update_changesShip() throws Exception {
        mockMvc.perform(put("/api/spaceships/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"X-Wing T-65","seriesOrMovie":"Star Wars","description":"Updated"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("X-Wing T-65"));
    }

    @Test
    void delete_removesShip() throws Exception {
        mockMvc.perform(delete("/api/spaceships/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/spaceships/1"))
                .andExpect(status().isNotFound());
    }

    // ----- Caching -----

    @Test
    void getById_storesShipInCache() throws Exception {
        assertThat(cache().get(1L)).isNull();

        mockMvc.perform(get("/api/spaceships/1")).andExpect(status().isOk());

        assertThat(cache().get(1L, SpaceshipResponse.class)).isNotNull();
    }

    @Test
    void update_refreshesCachedShip() throws Exception {
        mockMvc.perform(get("/api/spaceships/1")).andExpect(status().isOk());

        mockMvc.perform(put("/api/spaceships/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"X-Wing T-65","seriesOrMovie":"Star Wars","description":"Updated"}
                                """))
                .andExpect(status().isOk());

        assertThat(cache().get(1L, SpaceshipResponse.class).name()).isEqualTo("X-Wing T-65");
    }

    @Test
    void delete_evictsShipFromCache() throws Exception {
        mockMvc.perform(get("/api/spaceships/1")).andExpect(status().isOk());
        assertThat(cache().get(1L, SpaceshipResponse.class)).isNotNull();

        mockMvc.perform(delete("/api/spaceships/1")).andExpect(status().isNoContent());

        assertThat(cache().get(1L, SpaceshipResponse.class)).isNull();
    }

    // --- Security ---


    @Test
    void create_withoutLogin_returns401() throws Exception {
        mockMvc.perform(post("/api/spaceships")
                        .with(anonymous())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @WithMockUser(roles = "USER")
    void delete_withoutAdminRole_returns403() throws Exception {
        mockMvc.perform(delete("/api/spaceships/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void read_withoutLogin_isAllowed() throws Exception {
        mockMvc.perform(get("/api/spaceships/1").with(anonymous()))
                .andExpect(status().isOk());
    }

    @Test
    void health_isPublicAndUp() throws Exception {
        mockMvc.perform(get("/actuator/health").with(anonymous()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}