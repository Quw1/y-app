package oth.ics.wtp.ybackend.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record PostDto(UUID id, String content, LocalDateTime createdAt, String authorUsername, boolean likedByCurrentUser, int likeCount, Boolean followingAuthor) {}