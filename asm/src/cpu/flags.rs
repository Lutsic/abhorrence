pub struct Flags {
    pub zero: bool,
    pub negative: bool,
    pub carry: bool,
    pub overflow: bool,
}

impl Flags {
    pub fn new() -> Self {
        Self {
            zero: false,
            negative: false,
            carry: false,
            overflow: false,
        }
    }
}