pub struct Registers {
    pub general: [u32; 8],
    pub pc: usize,
    pub sp: u32,
}

impl Registers {
    pub fn new() -> Self {
        Self {
            general: [0; 8],
            pc: 0,
            sp: 0,
        }
    }
}