import subprocess

def launch_instance(instance: str):
    try:
        subprocess.run(
            ["prismlauncher", "-l", instance],
            stdout=subprocess.DEVNULL,
            check=True
        )
    except subprocess.CalledProcessError as e:
        error_message()