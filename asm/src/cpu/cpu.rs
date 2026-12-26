use crate::cpu::flags::Flags;
use crate::cpu::memory::Memory;
use crate::cpu::registers::Registers;
use crate::instruction::instruction::Instruction;

pub struct Cpu {
    pub registers: Registers,
    pub memory: Memory,
    pub flags: Flags,
    pub halted: bool,
}

impl Cpu {
    pub fn new() -> Self {
        Self {
            registers: Registers::new(),
            memory: Memory::new(),
            flags: Flags::new(),
            halted: false,
        }
    }

    pub fn execute(&mut self, instruction: Instruction) {
        match instruction {
            Instruction::Mov { dest, value } => {
                self.registers.general[dest] = value;
            }

            Instruction::Add { dest, src1, src2 } => {
                let a = self.registers.general[src1];
                let b = self.registers.general[src2];

                self.registers.general[dest] = a.wrapping_add(b);
            }

            Instruction::Sub { dest, src1, src2 } => {
                let a = self.registers.general[src1];
                let b = self.registers.general[src2];

                self.registers.general[dest] = a.wrapping_sub(b);
            }

            Instruction::Halt => {
                self.halted = true;
            }

            Instruction::Jmp { target } => {
                self.registers.pc = target;
            }
        }
    }

    pub fn run(&mut self, instructions: &[Instruction]) {
        while !self.halted {
            let Some(instruction) = instructions.get(self.registers.pc) else {
                break;
            };

            self.registers.pc += 1;

            self.execute(instruction.clone());
        }
    }
}