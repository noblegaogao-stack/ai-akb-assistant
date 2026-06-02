package com.company.akb.user.api.dto;

import java.util.List;

public record MeResponse(long userId, String username, List<String> authorities) {
}

