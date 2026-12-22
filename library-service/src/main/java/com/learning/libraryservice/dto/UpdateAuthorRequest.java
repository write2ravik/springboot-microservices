package com.learning.libraryservice.dto;

public record UpdateAuthorRequest(String name, String country, Integer birthYear) {
}
