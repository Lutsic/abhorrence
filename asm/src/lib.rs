use jni::JNIEnv;
use jni::objects::JClass;
use jni::sys::jint;

pub mod cpu;
pub mod instruction;
pub mod assembler;

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_abhorrence_asm_NativeBridge_add(
    _env: JNIEnv,
    _class: JClass,
    a: jint,
    b: jint,
) -> jint {
    a + b
}