package oth.ics.wtp.ybackend.dtos;
import java.util.List;

public record CreateUserDto(String username, String displayName, String password, List<String> roles) {}
