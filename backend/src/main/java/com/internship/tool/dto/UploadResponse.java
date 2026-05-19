package com.internship.tool.dto;

public record UploadResponse(
    boolean success,
    String message,
    String fileName,
    long fileSize
) {}
