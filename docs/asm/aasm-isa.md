# AASM ISA
### Registers
AASM has 8 general registers from R0 to R7 each 32 bits. And two special ones:
SP (Stack Pointer) and PC (Program Counter).
PC holds the address of the next instruction to execute.
### MOV
Moves value to a register. Ex:
```
MOV R0, 10 ; Moves 10 to R0
```
### ADD
Adds values from 2 registers. Ex:
```
ADD R2, R0, R1 ; Adds values from R0 and R1 and puts the result to R2
```
### SUB
Subtracts values from 2 registers. Ex:
```
SUB R2, R0, R1 ; Subtracts R1 from R0 and puts the result to R2
```
### JMP and Labels
You can set labels using `label_name:`. 
JMP changes PC value to a label address.
```
start:
    MOV R0, 10
    JMP l1, ; Jumps to l1
    MOV R0, 20 ; This wont be executed
l1:
    MOV R1, 10 
```