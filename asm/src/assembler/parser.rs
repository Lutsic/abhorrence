use crate::instruction::Instruction;
use std::collections::HashMap;

fn collect_labels(source: &str) -> Result<HashMap<String, usize>, String> {
    let mut labels = HashMap::new();
    let mut instruction_index = 0;

    for (line_number, line) in source.lines().enumerate() {
        let line = line.split(';').next().unwrap().trim();

        if line.is_empty() {
            continue;
        }

        if let Some(label) = line.strip_suffix(':') {
            let label = label.trim().to_uppercase();

            if label.is_empty() {
                return Err(format!("Empty label at line {}", line_number + 1));
            }

            if labels.insert(label.clone(), instruction_index).is_some() {
                return Err(format!("Duplicate label '{}' at line {}", label, line_number + 1));
            }
        } else {
            instruction_index += 1;
        }
    }

    Ok(labels)
}

fn parse_register(value: &str) -> Result<usize, String> {
    let value = value.to_uppercase();

    let number = value
        .strip_prefix('R')
        .ok_or(format!("Expected register, got '{}'", value))?
        .parse::<u8>()
        .map_err(|_| format!("Invalid register '{}'", value))?;

    if number > 7 {
        return Err(format!("Register R{} does not exist", number));
    }

    Ok(number as usize)
}

fn parse_number(value: &str) -> Result<u32, String> {
    if let Some(hex) = value.strip_prefix("0x") {
        u32::from_str_radix(hex, 16)
    } else if let Some(binary) = value.strip_prefix("0b") {
        u32::from_str_radix(binary, 2)
    } else {
        value.parse::<u32>()
    }
        .map_err(|_| format!("Invalid number '{}'", value))
}

pub fn parse(source: &str) -> Result<Vec<Instruction>, String> {
    let labels = collect_labels(source)?;

    let mut instructions = Vec::new();

    for (line_number, line) in source.lines().enumerate() {
        let line = line.split(';').next().unwrap().trim();

        if line.is_empty() {
            continue;
        }

        if line.ends_with(':') {
            continue;
        }

        let mut parts = line.splitn(2, char::is_whitespace);

        let opcode = parts.next().unwrap().to_uppercase();
        let operands = parts.next().unwrap_or("");

        let args: Vec<&str> = operands
            .split(',')
            .map(str::trim)
            .collect();

        let instruction = match opcode.as_str() {
            "HALT" => {
                if !operands.trim().is_empty() {
                    return Err(format!("HALT takes no arguments at line {}", line_number + 1));
                }

                Instruction::Halt
            }

            "MOV" => {
                if args.len() != 2 {
                    return Err(format!("MOV expects 2 arguments at line {}", line_number + 1));
                }

                Instruction::Mov {
                    dest: parse_register(args[0])?,
                    value: parse_number(args[1])?,
                }
            }

            "ADD" => {
                if args.len() != 3 {
                    return Err(format!("ADD expects 3 arguments at line {}", line_number + 1));
                }

                Instruction::Add {
                    dest: parse_register(args[0])?,
                    src1: parse_register(args[1])?,
                    src2: parse_register(args[2])?,
                }
            }

            "SUB" => {
                if args.len() != 3 {
                    return Err(format!("SUB expects 3 arguments at line {}", line_number + 1));
                }

                Instruction::Sub {
                    dest: parse_register(args[0])?,
                    src1: parse_register(args[1])?,
                    src2: parse_register(args[2])?,
                }
            }

            "JMP" => {
                if args.len() != 1 {
                    return Err(format!("JMP expects 1 argument at line {}", line_number + 1));
                }

                let target = labels
                    .get(&args[0].to_uppercase())
                    .ok_or(format!("Unknown label '{}' at line {}", args[0], line_number + 1))?;

                Instruction::Jmp {
                    target: *target,
                }
            }

            _ => {
                return Err(format!(
                    "Unknown instruction '{}' at line {}",
                    opcode,
                    line_number + 1
                ));
            }
        };

        instructions.push(instruction);
    }

    Ok(instructions)
}