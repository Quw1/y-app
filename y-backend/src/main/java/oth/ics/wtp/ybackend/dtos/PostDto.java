package oth.ics.wtp.ybackend.dtos;

import java.util.UUID;

public record PostDto(UUID id, String content, String authorUsername, boolean likedByCurrentUser, int likeCount, Boolean followingAuthor) {}