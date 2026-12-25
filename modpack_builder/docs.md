# Build script documentation
### **System requirements**
- **Python 3.14** (Older versions may work, but are not tested).
- **Requests library** (`requests`).
- **Java 8** (Required for compiling Minecraft 1.16.5 mods).
- **Cargo** (Rust)
- **ZIP utility** (`zip`). The build script uses the system ZIP utility on Linux. Other implementations may also work.

### **1.  Config file**
You can change build configuration in `build.config.json` file. It should look like this:
```json
{
  "target_dir": "/path/to/your/minecraft/folder/",
  "release_version": "test-build",

  "run": false,
  "prism_integration": false,
  "instance": "some-instance",

  "no_resourcepacks": false,
  "no_shaders": false,
  "no_core": false,
  "no_chemistry": false,
  "no_external": false,
  "no_asm": false
}
```
- `"target_dir"` specifies the game instance where the modpack will be installed. It is the path to your `.minecraft` folder, which contains folders such as `mods`, `saves`, etc. Your instance must be `1.16.5` with `Forge 36.2.34` installed for modpack to work.
- `"release_version"` specifies the version name when building modpack as `.mrpack` file. Any string is accepted.
- `run` specifies if the script should run a game instance. Only works with Prism.
- `prism_integration` enables integration with Prism Launcher.
- `instance` specifies the ID of the Prism Launcher instance.
- All the `no_*` options are used to skip certain parts of the build process. 

### **2.  Arguments**
When running the script, you can use arguments to override settings in `build.config.json`. Example:
```bash
python build.py -target "another/path/to/folder/" --no_chemistry
```
All the available arguments:
```bash
-target "some/path/" # Overwrites path to target folder.

--no_resourcepacks # Skips zipping resourcepacks.
--no_shaders # Skips zipping shaderpack.
--no_core # Skips compiling core mod.
--no_chemistry # Skips compiling chemistry mod.
--no_external # Skips downloading external files.
--no_asm # Skips compiling native Rust library.

--no_run # Skips launching prism instance.
--run # Launches prism instance.

--release # Builds modpack as .mrpack. See below for more info.
```
### **3. Building a mrpack**
Using the `--release` flag you can build a `.mrpack` (**Modrinth Modpack Format**) file which is used for modpack distribution. When `--release` flag is specified, the script switches to release mode and ignores all other command-line arguments. Release-specific settings are taken from `build.config.json`.

### **4. Experimental builds**
Abhorrence is currently under development. The build script is provided for users who want to experiment with the modpack before the official release.

Keep in mind that experimental builds may contain unfinished features, bugs, breaking changes, or incomplete content. Use a separate Minecraft instance and avoid using important worlds.