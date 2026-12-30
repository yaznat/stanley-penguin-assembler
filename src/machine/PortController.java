package machine;

import java.io.IOException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Scanner;

import exception.PortInUseException;
import io.FileReader;

/**
 * Abstract controller for Stanley/Penguin ports.
 */
public class PortController {
    private HashMap<Integer, Port> portLookup;
    private Scanner scanner;

    /**
     * Constructs the controller.
     * 
     * @param portMapping A custom, optionally incomplete mapping between ports and
     *                    their IDs.
     * @throws PortInUseException If multiple ports are assigned to the same ID.
     */
    public PortController(HashMap<Port, Integer> portMapping) throws PortInUseException {
        buildPortLookup(portMapping);
    }

    /**
     * Reads a value from a port.
     * 
     * @param id The port's ID.
     * @return An integer value read from the port.
     */
    public int read(int id) {
        // Not yet required by ports
        return -1;
    }

    /**
     * Writes a value to a port.
     * 
     * @param id    The port's ID.
     * @param value The value to write.
     */
    public void write(int id, int value, VirtualMemory memory) {
        Port lookup = portLookup.get(id);
        if (lookup == null)
            return;
        switch (lookup) {
            case Port.PRINT_RAW -> System.out.print(value);
            case Port.PRINTLN_RAW -> System.out.println(value);
            case Port.PRINT_ASCII -> System.out.print((char) value);
            case Port.PRINTLN_ASCII -> System.out.println((char) value);
            case Port.FILE_REQUEST -> handleFileRequest(value, memory);
            case Port.SEED_RAND -> memory.seedRand(value);
            case Port.STDIN -> handleInputRequest(value, memory);
        }
    }

    private void handleFileRequest(int address, VirtualMemory memory) {
        int strPtr = memory.read(memory.read(address));
        String filepath = parseNullTerminatedString(strPtr, memory);
        int destAddr = memory.read(address + 1);

        try {
            int[] unpackedBytes = FileReader.readFile(filepath);

            memory.write(address + 2, 0); // status ok

            for (int i = 0; i < unpackedBytes.length; i++) {
                memory.write(destAddr++, unpackedBytes[i]);
            }

            memory.write(address + 3, unpackedBytes.length);
        } catch (IOException e) {
            memory.write(address + 2, 1); // error status
        }
    }

    private void handleInputRequest(int address, VirtualMemory memory) {
        int destAddr = memory.read(address);
        int charLimit = memory.read(address + 1);

        if (scanner == null) {
            scanner = new Scanner(System.in);
        }

        String input = scanner.nextLine();
        int endIdx = Math.min(input.length(), charLimit - 1);
        for (int i = 0; i < endIdx; i++) {
            memory.write(destAddr++, (int) input.charAt(i));
        }
        memory.write(destAddr, 0); // null termination
    }

    private String parseNullTerminatedString(int address, VirtualMemory memory) {
        StringBuilder sb = new StringBuilder();

        while (true) {
            int value = memory.read(address++);
            if (value == 0) {
                return sb.toString();
            }

            sb.append((char) value);
        }
    }

    /**
     * Builds this controller's lookup between ID's and ports.
     * 
     * @param portMappings A custom, optionally incomplete mapping between ports and
     *                     their IDs.
     * @throws PortInUseException If multiple ports are assigned to the same ID.
     */
    private void buildPortLookup(HashMap<Port, Integer> portMappings) throws PortInUseException {
        portLookup = new HashMap<>();

        BitSet used = new BitSet(256);

        // First pass for custom mappings
        for (Entry<Port, Integer> pair : portMappings.entrySet()) {
            if (portLookup.containsKey(pair.getValue())) {
                throw new PortInUseException(pair.getValue());
            }
            portLookup.put(pair.getValue(), pair.getKey());
            used.set(pair.getValue());
        }

        // Second pass: ports keep their default ID if it is free
        List<Port> displaced = new ArrayList<>();
        for (Port p : Port.values()) {
            if (!portMappings.containsKey(p)) {
                if (!used.get(p.getDefaultAddress())) {
                    portLookup.put(p.getDefaultAddress(), p);
                    used.set(p.getDefaultAddress());
                } else {
                    displaced.add(p);
                }
            }
        }

        // Third pass: displaced ports take the first remaining free ID
        for (Port p : displaced) {
            int id = used.nextClearBit(0);
            portLookup.put(id, p);
            used.set(id);
        }
    }
}
