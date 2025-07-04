package oth.ics.wtp.ybackend.services;

import lombok.RequiredArgsConstructor;
import oth.ics.wtp.ybackend.Crypto;
import oth.ics.wtp.ybackend.dtos.CreateUserDto;
import oth.ics.wtp.ybackend.dtos.UserDto;
import oth.ics.wtp.ybackend.ClientErrors;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.FollowRepository;
import oth.ics.wtp.ybackend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final FollowRepository followRepository;

    public List<UserDto> list(User currentUser) {
        return userRepo.findAll().stream()
                .map(user -> toDto(user, currentUser, followRepository))
                .toList();
    }

    public List<UserDto> search(User currentUser, String query) {
        return userRepo.findByUsernameContainingIgnoreCase(query).stream()
                .map(user -> toDto(user, currentUser, followRepository))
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
        return toDto(user, user, followRepository);
    }

    public UserDto get(User currentUser, String username) {
        return userRepo.findByUsername(username)
                .map(user -> toDto(user, currentUser, followRepository))
                .orElseThrow(() -> ClientErrors.userNotFound(username));
    }

    public void delete(String username) {
        User user = getUserObjectByUsername(username);
        userRepo.delete(user);
    }

    private User getUserObjectByUsername(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> ClientErrors.userNotFound(username));
    }



    static public UserDto toDto(User user, User currentUser, FollowRepository followRepository) {
        Boolean isFollowing;
        if (Objects.equals(user.getUsername(), currentUser.getUsername())) {
            isFollowing = null;
        } else {
            isFollowing = followRepository.existsByFollowerAndFollowing(currentUser, user);
        }
        return new UserDto(user.getUsername(), user.getDisplayName(), user.getRoles(), isFollowing);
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

