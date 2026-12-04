package com.bank.bank;

import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.ClientId;
import com.bank.bank.domain.usecase.CreateAccount;
import com.bank.bank.domain.port.ClientRepository;
import com.bank.bank.domain.port.driven.UserRepository;
import com.bank.bank.infrastructure.driving.rest.security.JwtTokenService;
import com.bank.bank.infrastructure.driving.rest.security.Principal;
import com.bank.bank.infrastructure.driving.rest.security.SecurityUtile;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.github.f4b6a3.ulid.UlidCreator;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.time.Instant;
import java.util.Date;

import static java.nio.charset.StandardCharsets.UTF_8;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@SpringBootTest
@AutoConfigureMockMvc
class BankApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private CreateAccount createAccount;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void protectedAccountsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/Account"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/Account")
                        .contentType("application/json")
                        .content("{\"solde\":10,\"typeCompte\":\"COURANT\",\"nomC\":\"Sans token\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidJwtIsRejected() throws Exception {
        mockMvc.perform(get("/api/Account")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredJwtIsRejected() throws Exception {
        String expiredToken = Jwts.builder()
                .subject("expired-login")
                .claim("clientId", "expired-client")
                .issuedAt(Date.from(Instant.now().minusSeconds(120)))
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(UTF_8)))
                .compact();

        mockMvc.perform(get("/api/Account")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validJwtCanAccessTheClientScopedAccountEndpoint() throws Exception {
        String token = jwtTokenService.generate(
                "test-login",
                Map.of("clientId", "test-client-not-in-database")
        );

        mockMvc.perform(get("/api/Account")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    @Transactional
    void accountListContainsOnlyAccountsForTheJwtClient() throws Exception {
        Client firstClient = new Client(
                new ClientId(UlidCreator.getUlid().toString()),
                "SecurityTestA",
                "ClientA"
        );
        Client secondClient = new Client(
                new ClientId(UlidCreator.getUlid().toString()),
                "SecurityTestB",
                "ClientB"
        );
        clientRepository.save(firstClient);
        clientRepository.save(secondClient);

        var firstAccount = createAccount.execute(firstClient, 10, "COURANT", "Compte A");
        createAccount.execute(secondClient, 20, "COURANT", "Compte B");
        String token = jwtTokenService.generate(
                "test-login",
                Map.of("clientId", firstClient.id().value())
        );

        mockMvc.perform(get("/api/Account")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idC.value").value(firstAccount.idC().value()));

        mockMvc.perform(get("/api/clients")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(firstClient.id().value()));

        mockMvc.perform(get("/clients/" + secondClient.id().value())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void accountCreationUsesTheJwtClientInsteadOfAClientIdFromTheRequest() throws Exception {
        String uniqueValue = UlidCreator.getUlid().toString();
        Client firstClient = new Client(
                new ClientId(UlidCreator.getUlid().toString()),
                "CreateOwner" + uniqueValue.substring(0, 18),
                "FirstClient"
        );
        Client secondClient = new Client(
                new ClientId(UlidCreator.getUlid().toString()),
                "CreateOther" + uniqueValue.substring(0, 18),
                "SecondClient"
        );
        clientRepository.save(firstClient);
        clientRepository.save(secondClient);

        String token = jwtTokenService.generate(
                "first-login",
                Map.of("clientId", firstClient.id().value())
        );

        mockMvc.perform(post("/api/Account")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("{\"clientId\":\"" + secondClient.id().value()
                                + "\",\"solde\":25,\"typeCompte\":\"COURANT\",\"nomC\":\"Compte protégé\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientC.id.value").value(firstClient.id().value()));

        String secondToken = jwtTokenService.generate(
                "second-login",
                Map.of("clientId", secondClient.id().value())
        );
        mockMvc.perform(get("/api/Account")
                        .header("Authorization", "Bearer " + secondToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @Transactional
    void registrationCreatesAUserThatCanLogIn() throws Exception {
        String uniqueValue = UlidCreator.getUlid().toString();
        String login = "t" + uniqueValue.substring(0, 24);
        String firstName = "Test" + uniqueValue.substring(0, 20);
        String lastName = "User" + uniqueValue.substring(0, 20);
        String password = "BankingPassword123";
        String registerRequest = "{\"login\":\"" + login
                + "\",\"password\":\"" + password
                + "\",\"firstName\":\"" + firstName
                + "\",\"lastName\":\"" + lastName + "\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(registerRequest))
                .andExpect(status().isCreated());

        var user = userRepository.findByLogin(login);
        assertNotNull(user);
        assertNotEquals(password, user.password());
        assertTrue(passwordEncoder.matches(password, user.password()));

        Client client = clientRepository.findById(new ClientId(user.clientId()));
        assertNotNull(client);
        assertEquals(firstName, client.firstName());

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("{\"login\":\"" + login
                                + "\",\"password\":\"" + password
                                + "\",\"firstName\":\"Other" + uniqueValue.substring(0, 20)
                                + "\",\"lastName\":\"OtherUser" + uniqueValue.substring(0, 19) + "\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"login\":\"" + login
                                + "\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Login ou mot de passe incorrect"));

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"login\":\"" + login
                                + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.login").value(login))
                .andExpect(jsonPath("$.clientId").value(user.clientId()))
                .andReturn();

        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("token")
                .asText();
        mockMvc.perform(get("/api/Account")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void loginRouteIsPublic() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/register\"")))
                .andExpect(content().string(containsString("window.location.href = '/accounts'")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/accounts"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("localStorage.removeItem(\"token\")")));

        mockMvc.perform(get("/creation-compte/current"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("localStorage.removeItem(\"token\")")));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"login\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    void clientPagesDoNotRenderClientDataBeforeAuthentication() throws Exception {
        Client client = new Client(
                new ClientId(UlidCreator.getUlid().toString()),
                "PageSecurityTest",
                "Client"
        );
        clientRepository.save(client);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(client.id().value()))));

        mockMvc.perform(get("/index"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(client.id().value()))));

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void securityUtilityReturnsTheClientIdFromPrincipal() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        new Principal("test-login", "client-123"),
                        null,
                        java.util.List.of()
                )
        );

        assertEquals("client-123", SecurityUtile.extractId());
    }

    @Test
    void securityUtilityReturns401WhenUnauthenticated() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("test-login", null)
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                SecurityUtile::extractId
        );
        assertEquals(401, exception.getStatusCode().value());
    }

    @Test
    void securityUtilityReturns403ForUnexpectedPrincipal() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("test-login", null, java.util.List.of())
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                SecurityUtile::extractId
        );
        assertEquals(403, exception.getStatusCode().value());
    }
}
