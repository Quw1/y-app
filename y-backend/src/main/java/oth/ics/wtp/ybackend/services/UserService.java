package oth.ics.wtp.ybackend.services;

import oth.ics.wtp.ybackend.Crypto;
import oth.ics.wtp.ybackend.dtos.CreateUserDto;
import oth.ics.wtp.ybackend.dtos.UserDto;
import oth.ics.wtp.ybackend.ClientErrors;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepo;

    @Autowired
    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public List<UserDto> list() {
        return userRepo.findAll().stream()
                .map(UserService::toDto)
                .toList();
    }

    public UserDto create(CreateUserDto dto) {
        if (dto.username() == null || dto.username().isBlank() ||
                dto.password() == null || dto.password().isBlank()) {
            throw ClientErrors.invalidCredentials();
        }

        if (userRepo.existsByUsername(dto.username())) {
            throw ClientErrors.userNameTaken(dto.username());
        }

        User user = fromDto(dto);
        userRepo.save(user);
        return toDto(user);
    }

    public UserDto get(String username) {
        return userRepo.findByUsername(username)
                .map(UserService::toDto)
                .orElseThrow(() -> ClientErrors.userNotFound(username));
    }

    public void delete(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> ClientErrors.userNotFound(username));
        userRepo.delete(user);
    }

    static public UserDto toDto(User user) {
        return new UserDto(user.getUsername(), user.getDisplayName(), user.getRoles());
    }

    static public User fromDto(CreateUserDto dto) {
        String hashedPassword = Crypto.hashPassword(dto.password());
        return User.builder()
                .username(dto.username())
                .password(hashedPassword)
                .roles(dto.roles())
                .displayName(dto.displayName())
                .build();
    }

}

