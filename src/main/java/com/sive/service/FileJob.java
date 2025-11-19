package com.sive.service;

import java.nio.file.Path;

public record FileJob(String uuid, Path filePath) {
}
