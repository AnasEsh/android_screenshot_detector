# Android Library Template

A template project for quickly creating Android libraries with a test app.

## Quick Setup

This template includes automation scripts to quickly set up your library with custom namespace and name.

### Usage

**Linux/macOS:**
```bash
./setup_library.sh <namespace> <library_name>
```

**Windows:**
```batch
setup_library.bat <namespace> <library_name>
```

### Examples

```bash
# Create a utility library
./setup_library.sh com.mycompany.utils MyUtilsLibrary

# Create a UI components library  
./setup_library.sh com.github.johndoe UiComponents

# Create a networking library
./setup_library.sh com.company.networking NetworkHelper
```

### What the script does

1. **Updates namespaces and package names** in all build files
2. **Renames directories** to match new package structure
3. **Updates Kotlin/Java source files** with new package declarations and imports
4. **Updates AndroidManifest.xml** files with new package names
5. **Updates app title and strings** to reflect new library name
6. **Updates publishing configuration** with new group ID
7. **Renames library module** from `YourLibrary` to your custom name

### After setup

Once the script completes, you can:

1. **Start developing your library** in the `YourLibraryName/` directory
2. **Test your library** using the test app in the `app/` directory
3. **Publish locally** with: `./gradlew :YourLibraryName:publishToMavenLocal`
4. **Build and run** the test app to verify everything works

### Project Structure

```
your-library-template/
├── app/                          # Test app for your library
│   ├── src/main/java/            # Test app source code
│   └── build.gradle.kts          # Test app build configuration
├── YourLibraryName/              # Your library module (renamed by script)
│   ├── src/main/java/            # Library source code
│   └── build.gradle.kts          # Library build and publishing config
├── setup_library.sh              # Setup script for Linux/macOS
├── setup_library.bat             # Setup script for Windows
└── settings.gradle.kts           # Project settings
```

### Requirements

- **namespace**: Valid Java package name (e.g., `com.company.libs`)
- **library_name**: Valid class name in PascalCase (e.g., `MyLibrary`)

### Publishing

The template includes Maven publishing configuration. After setup:

1. **Local publishing**: `./gradlew :YourLibraryName:publishToMavenLocal`
2. **Customize publishing** in `YourLibraryName/build.gradle.kts` for remote repositories

### Customization

You can modify the template by:

1. **Adding dependencies** to `gradle/libs.versions.toml`
2. **Updating build configuration** in the library's `build.gradle.kts`
3. **Modifying the test app** to showcase your library features
4. **Adding proguard rules** in `consumer-rules.pro` if needed

---

Happy coding! 🚀