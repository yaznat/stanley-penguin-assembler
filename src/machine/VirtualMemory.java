package machine;

import java.util.Random;

import exception.MemoryIndexException;
import exception.OutOfMemoryException;
import exception.ProtectedAddressException;

/**
 * Allocates and manages virtual memory for the Stanley/Penguin machine.
 * <p>
 * Each addressable unit is <b>32 bits wide</b>.
 * 
 */
public class VirtualMemory {
    private int[] words;

    private Random rand;

    /**
     * Allocates the virtual memory.
     */
    public VirtualMemory() {
        words = new int[SystemConfig.MEMORY_WORDS];
        rand = new Random();
    }

    /**
     * Loads a program at the start of virtual memory.
     * 
     * @param programWords The sequence of words that makes up the program.
     * @return The next memory address following the program.
     * @throws OutOfMemoryException If the program length exceeds the virtual
     *                              memory.
     */
    public int loadProgram(int[] programWords) throws OutOfMemoryException {
        if (programWords.length > words.length - SystemConfig.PROTECTED_WORD_COUNT) {
            throw new OutOfMemoryException("Program length exceeds system memory.");
        }
        System.arraycopy(programWords, 0, words, 0, programWords.length);
        setIP(0);
        return programWords.length;
    }

    /**
     * Updates all values that change per-tick.
     */
    public void tick() {
        words[SystemConfig.RAND_ADDR] = rand.nextInt();
    }

    /**
     * Retrieves a value from memory.
     * 
     * @param address The location to retrieve.
     * @return The value stored at the address.
     * @throws MemoryIndexException If the provided index is invalid.
     */
    public int read(int address) throws MemoryIndexException {
        if (address < 0 || address >= words.length) {
            throw new MemoryIndexException(address);
        }
        return words[address];
    }

    /**
     * Stores a value in memory.
     * 
     * @param address The location to store the value at.
     * @param value   The value to store.
     * @throws MemoryIndexException      If the provided index is invalid.
     * @throws ProtectedAddressException If writing to a protected address.
     */
    public void write(int address, int value)
            throws MemoryIndexException, ProtectedAddressException {
        if (address < 0 || address >= words.length) {
            throw new MemoryIndexException(address);
        }
        if (address >= SystemConfig.BEGIN_PROTECTED_ADDR) {
            throw new ProtectedAddressException(address);
        }
        words[address] = value;
    }

    /**
     * @return The value of the instruction pointer.
     */
    public int getIP() {
        return words[SystemConfig.IP_ADDR];
    }

    /**
     * Sets the instruction pointer.
     * 
     * @param value The value to set.
     */
    public void setIP(int value) {
        words[SystemConfig.IP_ADDR] = value;
    }

    /**
     * Increments the instruction pointer.
     * 
     * @return The new value.
     */
    public int incrementIP() {
        return ++words[SystemConfig.IP_ADDR];
    }

    /**
     * Seeds the RNG.
     * 
     * @param seed An integer seed (since Stanley/Penguin is 32-bit).
     */
    public void seedRand(int seed) {
        rand.setSeed(seed);
    }
}
