package machine;

import java.util.HashMap;
import java.util.Queue;

import assembler.Instruction;
import debug.Action;
import debug.ActionType;
import exception.MemoryIndexException;
import exception.OutOfMemoryException;
import exception.PortInUseException;
import exception.ProgramIndexException;
import exception.ProtectedAddressException;

/**
 * Top-level simulated Stanley/Penguin machine.
 */
public class Machine {
    private int accumulator;
    private int nextFreeAddress;

    private VirtualMemory memory;
    private PortController portController;

    /**
     * Constructs and allocates the machine.
     */
    public Machine() {
        this(null);
    }

    /**
     * Constructs and allocates the machine.
     * 
     * @param portMapping An optional custom mapping of ports to specific IDs.
     */
    public Machine(HashMap<Port, Integer> portMapping) throws PortInUseException {
        memory = new VirtualMemory();
        portController = new PortController((portMapping == null) ? new HashMap<>() : portMapping);
    }

    /**
     * Loads a program into memory and prepares the machine for execution.
     * 
     * @param programWords A sequence of program words as integers.
     * @param argv         The program's command line arguments.
     */
    public void loadProgram(int[] programWords, String[] argv) throws OutOfMemoryException {
        nextFreeAddress = memory.loadProgram(programWords, argv);
        memory.setIP(0);
        accumulator = 0;
    }

    /**
     * Executes the next instruction in the progam.
     * <b>Note:</b> this method is not necessarily the same as a single clock tick,
     * just an abstraction of machine functionality.
     * 
     * @return {@code true} while the program continues, else
     *         {@code false} if it terminates on this step.
     */
    public boolean tick() throws MemoryIndexException, ProtectedAddressException, ProgramIndexException {
        return tick(null);
    }

    /**
     * Executes the next instruction in the progam.
     * <b>Note:</b> this method is not necessarily the same as a single clock tick,
     * just an abstraction of machine functionality.
     * 
     * @param debug A queue of {@code Action} objects to add to.
     * 
     * @return {@code true} while the program continues, else
     *         {@code false} if it terminates on this step.
     */
    public boolean tick(Queue<Action> debug)
            throws MemoryIndexException, ProtectedAddressException, ProgramIndexException {
        memory.tick();

        int instructionPointer = memory.getIP();
        if (instructionPointer >= nextFreeAddress) {
            return false;
        }

        // Fetch
        int instructionWord = memory.read(instructionPointer);

        // Decode
        DecodedInstruction instruction = new DecodedInstruction(instructionWord);

        // Increment instruction pointer
        instructionPointer = memory.incrementIP();

        // Resolve operand
        ResolvedAddress address = new ResolvedAddress(memory, instruction.operand(), instruction.isDereference());

        // Execute
        Instruction mnemonic = Instruction.fromOpcode(instruction.opcode());
        switch (mnemonic) {
            case LOAD -> updateAccumulator(address.asIndirect(), debug);
            case STORE -> storeAccumulator(address.asDirect(), debug);
            case READ -> updateAccumulator(portController.read(address.asDirect()), debug);
            case WRITE -> portController.write(address.asDirect(), accumulator, memory);
            case ADD -> updateAccumulator(accumulator + address.asIndirect(), debug);
            case SUB -> updateAccumulator(accumulator - address.asIndirect(), debug);
            case MUL -> updateAccumulator(accumulator * address.asIndirect(), debug);
            case DIV -> updateAccumulator(accumulator / address.asIndirect(), debug);
            case MOD -> updateAccumulator(accumulator % address.asIndirect(), debug);
            case AND -> updateAccumulator(accumulator & address.asIndirect(), debug);
            case OR -> updateAccumulator(accumulator | address.asIndirect(), debug);
            case XOR -> updateAccumulator(accumulator ^ address.asIndirect(), debug);
            case JMP -> {
                // Halt case: unconditional jump to current line
                if (address.asDirect() == instructionPointer - 1)
                    return false;
                conditionalJump(address.asDirect(), nextFreeAddress, true, debug);
            }
            case JZ -> conditionalJump(address.asDirect(), nextFreeAddress, accumulator == 0, debug);
            case JLZ -> conditionalJump(address.asDirect(), nextFreeAddress, accumulator < 0, debug);
            case JGZ -> conditionalJump(address.asDirect(), nextFreeAddress, accumulator > 0, debug);
            default -> throw new IllegalArgumentException("Unexpected value: " + mnemonic);
        }

        return true;
    }

    private void updateAccumulator(int newValue, Queue<Action> debug) {
        accumulator = newValue;
        if (debug != null) {
            debug.add(new Action(ActionType.UPDATE_ACCUMULATOR, newValue));
        }
    }

    private void storeAccumulator(int address, Queue<Action> debug)
            throws MemoryIndexException, ProtectedAddressException {
        memory.write(address, accumulator);
        if (debug != null) {
            debug.add(new Action(ActionType.STORE, address));
        }
    }

    private void conditionalJump(int address, int nextFreeAddress, boolean shouldJump, Queue<Action> debug) {
        if (shouldJump) {
            validateJump(address, nextFreeAddress);
            memory.setIP(address);
        }

        if (debug != null) {
            debug.add(new Action(ActionType.JUMP, (shouldJump) ? 1 : 0));
        }
    }

    /**
     * Bound checks a jump.
     * 
     * @param address         The address to jump to.
     * @param nextFreeAddress The next address following the program.
     * @throws ProgramIndexException If the jump is out of bounds.
     */
    private void validateJump(int address, int nextFreeAddress) throws ProgramIndexException {
        if (address < 0 || address >= nextFreeAddress) {
            throw new ProgramIndexException(address);
        }
    }
}
