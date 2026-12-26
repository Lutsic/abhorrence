#[derive(Debug, PartialEq, Clone, Copy)]
pub enum Instruction {
    Mov {
        dest: usize,
        value: u32,
    },

    Add {
        dest: usize,
        src1: usize,
        src2: usize,
    },

    Sub {
        dest: usize,
        src1: usize,
        src2: usize,
    },

    Halt,

    Jmp {
        target: usize,
    },
}