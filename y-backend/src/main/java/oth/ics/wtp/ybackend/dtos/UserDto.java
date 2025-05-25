package oth.ics.wtp.ybackend.dtos;

import java.util.List;

public record UserDto(String username, List<String> roles) {}

