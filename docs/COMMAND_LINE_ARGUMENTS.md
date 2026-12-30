# Command Line Arguments

A guide to parsing command line arguments in Stanley/Penguin.

## Argument Format

Split by spaces, arguments are stored as **null-terminated strings**. The machine provides a **pointer table** containing the addresses of each argument in a contiguous sequence. The first argument is the **program name**.

**Note:** this implementation is inefficient: it loads UTF-8 bytes into individual 4-byte words. This is subject to change in a future version.

## System Symbols

The machine reserves the protected addresses `ARGC` and `ARGV` to expose command line arguments in Stanley/Penguin assembly.

### ARGC

`ARGC` stores a count of the number of command line arguments, including the program name.

### ARGV

`ARGV` stores the address of the first line in the pointer table.

## Passing Arguments From the Command Line

All arguments following a `--` separator are passed to the program.

For example:

```bash
stanley hatch o.egg -- hello world
```

Additional stanley arguments are handled properly and are **not** passed to the program:

```bash
stanley hatch o.egg --map_ports STDIN=0x09 -- hello world
```

## Example

### Input

```bash
stanley hatch o.egg -- hello world
```

### System Symbols

- `ARGC` = 3
- `ARGV` = 1000 (arbitrary)

### Arguments in Memory

| Address | Value                     |
| :------ | :------------------------ |
| 1000    | 1003 - pointer to 'o.egg' |
| 1001    | 1009 - pointer to 'hello' |
| 1002    | 1015 - pointer to 'world' |
| 1003    | 111 - 'o'                 |
| 1004    | 46 - '.'                  |
| 1005    | 101 - 'e'                 |
| 1006    | 103 - 'g'                 |
| 1007    | 103 - 'g'                 |
| 1008    | 0 - null                  |
| 1009    | 104 - 'h'                 |
| 1010    | 101 - 'e'                 |
| 1011    | 108 - 'l'                 |
| 1012    | 108 - 'l'                 |
| 1013    | 111 - 'o'                 |
| 1014    | 0 - null                  |
| 1015    | 119 - 'w'                 |
| 1016    | 111 - 'o'                 |
| 1017    | 114 - 'r'                 |
| 1018    | 108 - 'l'                 |
| 1019    | 100 - 'd'                 |
| 1020    | 0 - null                  |

#### Notes

- Pointer table and arguments are not guaranteed to be contiguous in memory in future versions.
- Command line arguments are usually stored at the free slice in memory with the largest index, leaving as much room as possible for the program.

## Using `ARGC` and `ARGV`

The following is a simple example that demonstrates using `ARGC` and `ARGV` to print all command line arguments.

```
; print_cmd_args.peng

           JMP    start

; --- required constants ---
      ONE: 1
  NEWLINE: 0x0A

; --- pointers ---
  arg_ptr: 0                    ; pointer to track the current argument
 char_ptr: 0                    ; pointer to track the current character in an argument

; --- main ---
    start: LOAD   ARGV
           STORE  arg_ptr       ; ARGV is a pointer to the first argument

 arg_loop: SUB    ARGV
           SUB    ARGC
           JZ     end           ; finish if printed all arguments

           LOAD   [arg_ptr]
           STORE  char_ptr      ; arg_ptr points to first char in argument

char_loop: LOAD   [char_ptr]
           JZ     arg_inc       ; break if character is 0 (null)

           WRITE  0x02          ; write the current character

           LOAD   char_ptr
           ADD    ONE
           STORE  char_ptr
           JMP    char_loop

  arg_inc: LOAD   NEWLINE
           WRITE  0x02          ; flush the line

           LOAD   arg_ptr
           ADD    ONE
           STORE  arg_ptr
           JMP    arg_loop

      end: JMP    end
```

### Example

#### Input

```bash
stanley hatch print_cmd_args.egg -- --figs 2 --cherries 3
```

#### Output
```
print_cmd_args.egg
--figs
2
--cherries
3
```