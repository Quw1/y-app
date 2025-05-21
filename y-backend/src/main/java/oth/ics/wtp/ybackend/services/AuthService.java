package oth.ics.wtp.ybackend.services;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import oth.ics.wtp.ybackend.ClientErrors;
import oth.ics.wtp.ybackend.Crypto;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.UserRepository;

import java.util.Optional;

import static java.rmi.server.LogStream.log;

@Service public class AuthService {
    private static final String SESSION_USER_NAME = "mensa-session-user-name";

    private final UserRepository userRepo;

    @Autowired public AuthService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public void requireRole(HttpServletRequest request, String role) {
        requireRole(getAuthenticatedUser(request), role);
    }

    public void requireRole(User user, String role) {
        if (role != null && !role.isEmpty() && !user.getRoles().contains(role)) {
            throw ClientErrors.forbidden(role);
        }
    }

    public User getAuthenticatedUser(HttpServletRequest request) {
        Object sessionUserName = request.getSession().getAttribute(SESSION_USER_NAME);
        if (sessionUserName instanceof String userName) {
            Optional<User> user = userRepo.findByUsername(userName);
            if (user.isPresent()) {
                return user.get();
            } else {
                logOut(request);
                throw ClientErrors.unauthorized();
            }
        }
        return logIn(request);
    }

    public User logIn(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

            String decoded = Crypto.base64decode(authHeader.substring(authHeader.indexOf(" ") + 1));
            String[] parts = decoded.split(":");
            String userName = parts[0];
            String password = parts[1];
            ClientErrors.logToConsole(userName + ' ' + password + ' ' + authHeader);
            String hashedPassword = Crypto.hashPassword(password);
            ClientErrors.logToConsole(hashedPassword);
            User user = userRepo.findByUsername(userName).orElseThrow();
            ClientErrors.logToConsole(hashedPassword + ' ' + user.getPassword());
            if (!user.getPassword().equals(hashedPassword)) {
                throw new Exception();
            }
            request.getSession().setAttribute(SESSION_USER_NAME, userName);
            return user;
        } catch (Exception e) {
            logOut(request);
            throw ClientErrors.unauthorized();
        }
    }

    public void logOut(HttpServletRequest request) {
        request.getSession().setAttribute(SESSION_USER_NAME, null);
    }
}

