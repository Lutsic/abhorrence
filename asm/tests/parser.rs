use abhorrence_asm::assembler::parser::parse;
use abhorrence_asm::cpu::Cpu;
use abhorrence_asm::instruction::Instruction;

#[test]
fn test_parser() {
    let program = "
    HALT
    ";

    let instructions = parse(program).unwrap();
    assert_eq!(instructions, vec![Instruction::Halt]);
}

#[test]
fn test_parse_program() {
    let source = "
        MOV R0, 10
        MOV R1, 20
        ADD R2, R0, R1
        SUB R3, R2, R0
        HALT
    ";

    let instructions = parse(source).unwrap();

    assert_eq!(instructions.len(), 5);
}

#[test]
fn test_invalid_register() {
    let source = "MOV R8, 10";

    assert!(parse(source).is_err());
}

#[test]
fn test_jmp() {
    let source = "
        start:
            MOV R0, 10
            JMP start
    ";

    let instructions = parse(source).unwrap();

    assert_eq!(instructions, vec![
        Instruction::Mov {
            dest: 0,
            value: 10,
        },
        Instruction::Jmp {
            target: 0,
        },
    ]);
}

#[test]
fn test_labels() {
    let mut cpu = Cpu::new();

    let source = "
        start:
            MOV R0, 10
            JMP l1 ; jumpin around
            MOV R1, 2
        l1:
            MOV R2, 1
    ";

    let instructions = parse(source).unwrap();
    cpu.run(&instructions);

    assert_eq!(cpu.registers.general[1], 0);
    assert_eq!(cpu.registers.general[2], 1);
}