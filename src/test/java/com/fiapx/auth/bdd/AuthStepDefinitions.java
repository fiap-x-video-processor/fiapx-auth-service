package com.fiapx.auth.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@CucumberContextConfiguration
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AuthStepDefinitions {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private MvcResult lastResult;
    private String lastAccessToken;

    @Given("a registered user with name {string}, email {string}, and password {string}")
    public void aRegisteredUser(String name, String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(
                new RegisterPayload(name, email, password));
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @When("a user registers with name {string}, email {string}, and password {string}")
    public void userRegisters(String name, String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(
                new RegisterPayload(name, email, password));
        lastResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();
    }

    @When("the user logs in with email {string} and password {string}")
    public void userLogsIn(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(new LoginPayload(email, password));
        lastResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();
        if (lastResult.getResponse().getStatus() == 200) {
            JsonNode json = objectMapper.readTree(lastResult.getResponse().getContentAsString());
            lastAccessToken = json.get("accessToken").asText();
        }
    }

    @When("the user requests their profile with the access token")
    public void userRequestsProfile() throws Exception {
        lastResult = mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + lastAccessToken))
                .andReturn();
    }

    @When("a client requests the JWKS endpoint")
    public void clientRequestsJwks() throws Exception {
        lastResult = mockMvc.perform(get("/api/v1/auth/.well-known/jwks.json"))
                .andReturn();
    }

    @Then("the response status should be {int}")
    public void responseStatusShouldBe(int expectedStatus) {
        assertThat(lastResult.getResponse().getStatus()).isEqualTo(expectedStatus);
    }

    @And("the response email should be {string}")
    public void responseEmailShouldBe(String expectedEmail) throws Exception {
        JsonNode json = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertThat(json.get("email").asText()).isEqualTo(expectedEmail);
    }

    @And("a valid RS256 JWT access token should be returned")
    public void validRs256TokenShouldBeReturned() throws Exception {
        JsonNode json = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertThat(json.get("tokenType").asText()).isEqualTo("Bearer");
        assertThat(json.get("accessToken").asText().split("\\.")).hasSize(3);
    }

    @And("the JWKS response should contain an RSA signing key")
    public void jwksContainsRsaKey() throws Exception {
        JsonNode json = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertThat(json.get("keys").isArray()).isTrue();
        assertThat(json.get("keys").get(0).get("kty").asText()).isEqualTo("RSA");
        assertThat(json.get("keys").get(0).get("use").asText()).isEqualTo("sig");
    }

    private record RegisterPayload(String name, String email, String password) {
    }

    private record LoginPayload(String email, String password) {
    }
}
