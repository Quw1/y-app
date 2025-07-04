package oth.ics.wtp.ybackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import oth.ics.wtp.ybackend.Crypto;
import oth.ics.wtp.ybackend.Roles;
import oth.ics.wtp.ybackend.dtos.CreateUserDto;
import oth.ics.wtp.ybackend.dtos.TrendingUserDto;
import oth.ics.wtp.ybackend.dtos.UserDto;
import oth.ics.wtp.ybackend.ClientErrors;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.FollowRepository;
import oth.ics.wtp.ybackend.repositories.PostRepository;
import oth.ics.wtp.ybackend.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final FollowRepository followRepository;
    private final PostRepository postRepository;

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

    public List<TrendingUserDto> getTrendingAuthors() {
        LocalDateTime since = LocalDateTime.now().minusDays(3);
        List<Object[]> trending = postRepository.findTrendingAuthors(since, PageRequest.of(0, 5));

        return trending.stream()
                .map(row -> {
                    User u = (User) row[0];
                    Long likesCount = (Long) row[1];
                    return new TrendingUserDto(u.getUsername(), u.getDisplayName(), likesCount);
                })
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
        List<String> roles = new ArrayList<>();
        roles.add(Roles.USER);
        if (!userRepo.existsBy()) {
            roles.add(Roles.ADMIN);
        }
        User user = fromDto(dto, roles);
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

    static public User fromDto(CreateUserDto dto, List<String> roles) {
        String hashedPassword = Crypto.hashPassword(dto.password());
        return User.builder()
                .username(dto.username())
                .password(hashedPassword)
                .roles(roles)
                .displayName(dto.displayName())
                .build();
    }

}

