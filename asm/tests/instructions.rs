use abhorrence_asm::cpu::Cpu;
use abhorrence_asm::instruction::Instruction;

#[test]
fn test_add() {
    let mut cpu = Cpu::new();

    cpu.execute(Instruction::Mov {
        dest: 0,
        value: 10,
    });

    cpu.execute(Instruction::Mov {
        dest: 1,
        value: 20,
    });

    cpu.execute(Instruction::Add {
        dest: 2,
        src1: 0,
        src2: 1,
    });

    cpu.execute(Instruction::Halt {});

    assert_eq!(cpu.registers.general[2], 30);
    assert_eq!(cpu.halted, true);
}