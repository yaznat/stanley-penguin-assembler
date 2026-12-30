package machine;

/**
 * A Stanley/Penguin machine port.
 */
public enum Port {
    PRINT_RAW(0x00),
    PRINTLN_RAW(0x01),
    PRINT_ASCII(0x02),
    PRINTLN_ASCII(0x03),
    STDIN(0x04),
    FILE_REQUEST(0x0A),
    SEED_RAND(0x14);

    private final int defaultAddress;

    Port(int defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    /**
     * @return The default address for this port, between 0 and 255.
     */
    public int getDefaultAddress() {
        return defaultAddress;
    }
}
