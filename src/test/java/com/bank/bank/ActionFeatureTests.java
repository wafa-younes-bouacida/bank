package com.bank.bank;

import com.bank.bank.domain.model.Action;
import com.bank.bank.domain.port.driven.ActionRepository;
import com.bank.bank.domain.usecase.ListeActions;
import com.bank.bank.infrastructure.driven.jpa.ActionEntity;
import com.bank.bank.infrastructure.driven.jpa.JpaActionSpringRepository;
import com.bank.bank.infrastructure.driving.rest.security.JwtTokenService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.f4b6a3.ulid.UlidCreator;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ActionFeatureTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ActionRepository actionRepository;

    @Autowired
    private ListeActions listeActions;

    @Autowired
    private JpaActionSpringRepository jpaActionSpringRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    @Test
    @Transactional
    void repositoryAndUseCaseReturnActionsStoredInPostgres() {
        ActionEntity saved = saveAction();

        Action fromRepository = actionRepository.findAllActions().stream()
                .filter(action -> action.id().equals(saved.id))
                .findFirst()
                .orElseThrow();
        Action fromUseCase = listeActions.execute().stream()
                .filter(action -> action.id().equals(saved.id))
                .findFirst()
                .orElseThrow();

        assertEquals(saved.nom, fromRepository.nom());
        assertEquals(saved.symbole, fromRepository.symbole());
        assertEquals(saved.prix, fromRepository.prix());
        assertEquals(fromRepository, fromUseCase);
    }

    @Test
    @Transactional
    void actionsApiRequiresValidJwtAndReturnsTheSameListForDifferentUsers() throws Exception {
        ActionEntity saved = saveAction();

        mockMvc.perform(get("/api/actions"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/actions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        String expiredToken = Jwts.builder()
                .subject("expired-actions-user")
                .claim("clientId", "client-expired")
                .issuedAt(Date.from(Instant.now().minusSeconds(120)))
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(UTF_8)))
                .compact();
        mockMvc.perform(get("/api/actions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());

        String firstUserToken = jwtTokenService.generate(
                "actions-user-one",
                Map.of("clientId", "client-one-not-in-database")
        );
        String secondUserToken = jwtTokenService.generate(
                "actions-user-two",
                Map.of("clientId", "client-two-not-in-database")
        );

        MvcResult firstResponse = mockMvc.perform(get("/api/actions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstUserToken))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andReturn();
        MvcResult secondResponse = mockMvc.perform(get("/api/actions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondUserToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode actions = objectMapper.readTree(firstResponse.getResponse().getContentAsString());
        assertEquals(actions, objectMapper.readTree(secondResponse.getResponse().getContentAsString()));
        assertTrue(actions.isArray());
        JsonNode responseAction = null;
        for (JsonNode action : actions) {
            if (saved.id.equals(action.path("id").asText())) {
                responseAction = action;
                break;
            }
        }
        assertNotNull(responseAction);
        assertEquals(saved.nom, responseAction.path("nom").asText());
        assertEquals(saved.symbole, responseAction.path("symbole").asText());
        assertEquals(0, saved.prix.compareTo(responseAction.path("prix").decimalValue()));
    }

    @Test
    void actionsPageRedirectsAnonymousAndInvalidCookieRequestsToLogin() throws Exception {
        mockMvc.perform(get("/actions"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(HttpHeaders.LOCATION, "/login"));

        mockMvc.perform(get("/actions")
                        .cookie(new Cookie("actions_jwt", "invalid-token")))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(HttpHeaders.LOCATION, "/login"));
    }

    @Test
    void actionsPageRendersForAnAuthenticatedUser() throws Exception {
        String token = jwtTokenService.generate(
                "actions-page-user",
                Map.of("clientId", "page-client-not-in-database")
        );

        mockMvc.perform(get("/actions")
                        .cookie(new Cookie("actions_jwt", token)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("x-data=\"actionsPage()\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/api/actions")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Authorization")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Chargement des cours")));
    }

    @Test
    void swaggerResourcesArePublicAndDocumentBearerAuthentication() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/v3/api-docs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
                .andExpect(jsonPath("$.paths['/api/actions'].get.security[0].bearerAuth").exists())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").doesNotExist());
    }

    @Test
    @Transactional
    void loginSetsAndLogoutClearsTheActionsPageCookie() throws Exception {
        String unique = UlidCreator.getUlid().toString();
        String login = "a" + unique.substring(0, 24);
        String password = "ActionsPassword123";

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("{\"login\":\"" + login
                                + "\",\"password\":\"" + password
                                + "\",\"firstName\":\"First" + unique.substring(0, 20)
                                + "\",\"lastName\":\"Last" + unique.substring(0, 20) + "\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"login\":\"" + login
                                + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("actions_jwt="),
                                org.hamcrest.Matchers.containsString("Path=/actions"),
                                org.hamcrest.Matchers.containsString("HttpOnly")
                        )));

        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("actions_jwt="),
                                org.hamcrest.Matchers.containsString("Max-Age=0"),
                                org.hamcrest.Matchers.containsString("Path=/actions")
                        )));
    }

    private ActionEntity saveAction() {
        String id = UlidCreator.getUlid().toString();
        ActionEntity action = new ActionEntity();
        action.id = id;
        action.nom = "Test Action " + id.substring(0, 8);
        action.symbole = "T" + id.substring(0, 10);
        action.prix = new BigDecimal("123.450000");
        return jpaActionSpringRepository.saveAndFlush(action);
    }
}
