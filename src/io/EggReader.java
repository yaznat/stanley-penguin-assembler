package io;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

import exception.CorruptedEggException;

/**
 * Read utility for {@code .egg} files.
 */
public class EggReader {
    public EggReader() {
    }

    /**
     * Reads the payload from an {@code .egg} file into an array of integers.
     * 
     * @param filepath Path to a {@code .egg} file.
     * @throws IOException If the file doesn't exist or reading fails.
     */
    public int[] readPayload(String filepath) throws IOException, CorruptedEggException {
        byte[] fileBytes = Files.readAllBytes(Path.of(filepath));
        int wordCount = validateFile(fileBytes);

        ByteBuffer buffer = ByteBuffer.wrap(fileBytes, EggFormat.HEADER_BYTES, wordCount * 4);
        buffer.order(ByteOrder.BIG_ENDIAN);

        int[] programWords = new int[wordCount];

        for (int i = 0; i < programWords.length; i++) {
            programWords[i] = buffer.getInt();
        }

        return programWords;
    }

    /**
     * Validates that a file is a valid {@code .egg} file.
     * @param fileBytes All bytes of the file.
     * @return The file payload's word count (number of 32-bit words).
     * @throws IOException If the file doesn't exist or reading fails.
     * @throws CorruptedEggException If the file is corrupted or invalid.
     */
    private int validateFile(byte[] fileBytes) throws IOException, CorruptedEggException {
        ByteBuffer buffer = ByteBuffer.wrap(fileBytes, 0, EggFormat.HEADER_BYTES);
        buffer.order(ByteOrder.BIG_ENDIAN);

        int identifier = buffer.getInt();
        buffer.position(8);
        int wordCount = buffer.getInt();

        if (identifier != EggFormat.MAGIC_NUMBER) {
            throw new CorruptedEggException();
        }
        if (wordCount != (fileBytes.length - EggFormat.HEADER_BYTES) / 4) {
            throw new CorruptedEggException();
        }

        return wordCount;
    }
}
