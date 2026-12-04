package com.motocore.api.user;

import java.util.UUID;

public record UserAccount(UUID id, String fullName, String email, String passwordHash) {
}
