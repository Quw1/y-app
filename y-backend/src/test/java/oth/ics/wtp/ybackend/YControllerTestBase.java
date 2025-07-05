package oth.ics.wtp.ybackend;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Base64;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public abstract class YControllerTestBase {
    protected static final String USER1_USERNAME = "blogger007";
    protected static final String USER1_DISPLAY_NAME = "Blogger 007";
    protected static final String USER1_PASSWORD = "raining_cats_and_d0gs1";
    protected static final String USER2_USERNAME = "really_opinionated";
    protected static final String USER2_DISPLAY_NAME = "Sarah Jones";
    protected static final String USER2_PASSWORD = "qwerty";
    protected static final String ADMIN0_USERNAME = "gordon";
    protected static final String ADMIN0_DISPLAY_NAME = "Gordon R.";
    protected static final String ADMIN0_PASSWORD = "ramsay";

    @Autowired
    protected UserRepository appUserRepo;
    private final Map<String, HttpSession> sessions = new HashMap<>();

    @BeforeEach
    public void beforeEach() {
        createUser(USER1_USERNAME, USER1_PASSWORD, USER1_DISPLAY_NAME, Roles.USER);
        createUser(USER2_USERNAME, USER2_PASSWORD, USER2_DISPLAY_NAME, Roles.USER);
        createUser(ADMIN0_USERNAME, ADMIN0_PASSWORD, ADMIN0_DISPLAY_NAME, Roles.ADMIN, Roles.USER);
        sessions.clear();
    }

    private void createUser(String userName, String password, String displayName, String... roles) {
        String passwordHash = Crypto.hashPassword(password);
        User user = User.builder()
                .username(userName)
                .password(passwordHash)
                .roles(Arrays.asList(roles))
                .displayName(displayName)
                .build();
        appUserRepo.save(user);
    }

    protected MockHttpServletRequest mockRequest(String username, String password) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        // restore session of same user, if any
        if (!sessions.containsKey(username)) {
            sessions.put(username, request.getSession());
        } else {
            request.setSession(sessions.get(username));
        }
        request.addHeader(HttpHeaders.AUTHORIZATION, basic(username, password));
        return request;
    }

    protected HttpServletRequest user1() {
        return mockRequest(USER1_USERNAME, USER1_PASSWORD);
    }

    protected HttpServletRequest user2() {
        return mockRequest(USER2_USERNAME, USER2_PASSWORD);
    }

    protected HttpServletRequest admin0() {
        return mockRequest(ADMIN0_USERNAME, ADMIN0_PASSWORD);
    }

    protected String basic(String userName, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(StandardCharsets.UTF_8));
    }
}
