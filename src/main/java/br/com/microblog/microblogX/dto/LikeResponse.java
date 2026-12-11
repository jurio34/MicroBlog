package br.com.microblog.microblogX.dto;

public record LikeResponse(long likesCount, boolean likedByCurrentUser) {
}
