package machine;

import java.util.HashMap;

import exception.MemoryIndexException;
import exception.OutOfMemoryException;
import exception.PortInUseException;
import exception.ProgramIndexException;
import exception.ProtectedAddressException;

/**
 * Top-level simulator that executes Stanley/Penguin programs.
 */
public class StanleySimulator {
    private Machine machine;

    /**
     * Constructs and allocates the machine.
     * 
     * @param portMapping An optional custom mapping of ports to specific IDs.
     */
    public StanleySimulator(HashMap<Port, Integer> portMapping) throws PortInUseException {
        machine = new Machine(portMapping);
    }

    /**
     * Loads a program into memory and prepares the machine for execution.
     * 
     * @param programWords A sequence of program words as integers.
     * @param argv         The program's command line arguments.
     */
    public void execute(int[] programWords, String[] argv)
            throws OutOfMemoryException, MemoryIndexException, ProtectedAddressException, ProgramIndexException {
        machine.loadProgram(programWords, argv);

        while (machine.tick()) {
        }
    }
}
