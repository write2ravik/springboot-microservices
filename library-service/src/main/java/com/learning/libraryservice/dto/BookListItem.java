package com.learning.libraryservice.dto;

public record BookListItem(Long id, String title, String authorName, long availableCopies) {}