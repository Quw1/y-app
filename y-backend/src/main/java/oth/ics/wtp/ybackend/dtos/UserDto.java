package oth.ics.wtp.ybackend.dtos;

import java.util.List;

public record UserDto(String username, String displayName, List<String> roles, Boolean isFollowing) {}

