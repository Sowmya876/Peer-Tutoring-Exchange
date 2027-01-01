package edu.sst.peertutoringexchange;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.peertutoring.PeerTutoringExchangeApplication;
import edu.sst.peertutoringexchange.exception.GlobalExceptionHandler;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = PeerTutoringExchangeApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Lab03ApiTests {
    @Autowired private MockMvc mvc;
    @Autowired private GlobalExceptionHandler exceptionHandler;

    @Test
    void profileValidationCreationAndAllPatchRulesWork() throws Exception {
        mvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" A \",\"email\":\"bad\",\"bio\":\"tiny\",\"tags\":[\" \"]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.bio").exists())
                .andExpect(jsonPath("$.errors['tags[0]']").exists());

        String profile = "{\"name\":\" Alice Example \",\"email\":\"Alice@Example.test\",\"bio\":\" Helpful math tutor \",\"tags\":[\" java \",\"math\"]}";
        String response = mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(profile))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Alice Example")))
                .andExpect(jsonPath("$.email", is("alice@example.test")))
                .andReturn().getResponse().getContentAsString();
        long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();

        mvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio", is("Helpful math tutor")))
                .andExpect(jsonPath("$.tags", hasSize(2)));

        mvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        mvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags", hasSize(0)))
                .andExpect(jsonPath("$.bio", is("Helpful math tutor")));

        mvc.perform(put("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid Name\",\"email\":\"alice@example.test\",\"bio\":\"Valid profile bio\",\"tags\":[\"12345678901234567890123456789012345678901\"]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['tags[0]']").exists());
        mvc.perform(get("/api/profiles/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Alice Example")))
                .andExpect(jsonPath("$.tags", hasSize(0)));
        mvc.perform(put("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice Example\",\"email\":\"alice@example.test\",\"bio\":\"Updated profile biography\",\"tags\":[\"java\"]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tags", hasSize(1)));
    }

    @Test
    void listingsValidateOwnerAndSupportPaginationSearchAndSorting() throws Exception {
        long firstOwner = createProfile("Tutor One", "one@example.test", "First profile bio", "java");
        long secondOwner = createProfile("Tutor Two", "two@example.test", "Second profile bio", "java");

        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Java tutoring\",\"topic\":\"Core Java\",\"learnerLevel\":\"Beginner level\",\"tags\":[\"java\"],\"ownerId\":777777}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\",\"topic\":\"tiny\",\"learnerLevel\":\"small\",\"tags\":[\"\"],\"ownerId\":1}"))
                .andExpect(status().isBadRequest());

        long firstOffer = createOffer("Java basics", firstOwner, "java");
        createOffer("Java practice", firstOwner, "java");
        createOffer("Python basics", secondOwner, "python");

        mvc.perform(patch("/api/listings/{id}", firstOffer).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":null}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/listings/{id}", firstOffer).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\",\"topic\":\"Core Java\",\"learnerLevel\":\"Beginner level\",\"tags\":[],\"ownerId\":" + firstOwner + "}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings/{id}", firstOffer)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Java basics")));
        mvc.perform(patch("/api/listings/{id}", firstOffer).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title", is("Java basics")));
        mvc.perform(put("/api/listings/{id}", firstOffer).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Java basics updated\",\"topic\":\"Core Java topics\",\"learnerLevel\":\"Beginner level\",\"tags\":[\"java\"],\"ownerId\":" + firstOwner + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title", is("Java basics updated")));

        mvc.perform(get("/api/profiles").param("page", "0").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) firstOwner)))
                .andExpect(jsonPath("$.page", is(0))).andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.totalElements", is(2))).andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true))).andExpect(jsonPath("$.last", is(false)));

        mvc.perform(get("/api/profiles/search").param("tag", " java ").param("page", "0").param("size", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(2)));
        mvc.perform(get("/api/profiles/search").param("tag", "missing"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", empty()))
                .andExpect(jsonPath("$.totalPages", is(0))).andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        mvc.perform(get("/api/listings").param("page", "0").param("size", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].title", is("Java basics updated")))
                .andExpect(jsonPath("$.content[1].title", is("Java practice")))
                .andExpect(jsonPath("$.totalElements", is(3))).andExpect(jsonPath("$.totalPages", is(2)));
        mvc.perform(get("/api/listings/search").param("tag", "java").param("page", "0").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", is(2))).andExpect(jsonPath("$.totalPages", is(2)));
        mvc.perform(get("/api/listings/by-owner/{ownerId}", firstOwner).param("page", "0").param("size", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(2)));
        mvc.perform(get("/api/listings/by-owner/{ownerId}", 777777).param("page", "0"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/listings").param("page", "90").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", empty()))
                .andExpect(jsonPath("$.totalElements", is(3))).andExpect(jsonPath("$.totalPages", is(3)))
                .andExpect(jsonPath("$.first", is(false))).andExpect(jsonPath("$.last", is(true)));
    }

    @Test
    void duplicatesMissingRecordsMalformedRequestsAndQueryValidationReturnSafeErrors() throws Exception {
        long profileId = createProfile("Unique Tutor", "unique@example.test", "Profile bio text", "java");
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Another Tutor\",\"email\":\"UNIQUE@example.test\",\"bio\":\"Different profile bio\",\"tags\":[]}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.errors").isEmpty());
        mvc.perform(get("/api/profiles/{id}", 999999)).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/{id}", 999999)).andExpect(status().isNotFound());
        mvc.perform(get("/api/profiles/{id}", 0)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings").param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings").param("page", "abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings/search")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.path", is("/api/profiles")));
        mvc.perform(post("/api/profiles").contentType(MediaType.TEXT_PLAIN).content("hello"))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(put("/api/profiles")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/api/profiles/search").param("tag", " ")).andExpect(status().isBadRequest());
        org.junit.jupiter.api.Assertions.assertTrue(profileId > 0);
    }

    @Test
    void existingLab02EndpointsRemainAvailable() throws Exception {
        mvc.perform(get("/api/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(get("/api/tutors")).andExpect(status().isOk());
    }

    @Test
    void catchAllHidesInternalExceptionDetails() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles");
        var response = exceptionHandler.catchAll(new IllegalStateException("secret database detail"), request);
        org.junit.jupiter.api.Assertions.assertEquals(500, response.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertEquals("Internal server error", response.getBody().message());
        org.junit.jupiter.api.Assertions.assertTrue(response.getBody().errors().isEmpty());
        org.junit.jupiter.api.Assertions.assertFalse(response.getBody().message().contains("secret"));
    }

    private long createProfile(String name, String email, String bio, String tag) throws Exception {
        String body = "{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"bio\":\"" + bio
                + "\",\"tags\":[\"" + tag + "\"]}";
        String response = mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();
    }

    private long createOffer(String title, long ownerId, String tag) throws Exception {
        String body = "{\"title\":\"" + title + "\",\"topic\":\"" + title
                + " topic\",\"learnerLevel\":\"Beginner level\",\"tags\":[\"" + tag
                + "\"],\"ownerId\":" + ownerId + "}";
        String response = mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();
    }
}
