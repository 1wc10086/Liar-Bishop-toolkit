<div align="center">

# 🛠️ Liar Bishop Toolkit

**An Android toolkit built with Jetpack Compose & Material Design 3**  
**for handling Bishop-specific file formats.**

<br/>

<img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white"/>
<img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white"/>
<img src="https://img.shields.io/badge/C++-00599C?style=for-the-badge&logo=cplusplus&logoColor=white"/>
<img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white"/>
<img src="https://img.shields.io/badge/Material%20Design%203-757575?style=for-the-badge&logo=material-design&logoColor=white"/>
<img src="https://img.shields.io/badge/License-AGPL%20v3-blue?style=for-the-badge"/>

</div>

---

## ✨ Features

### 📄 `.dat` File — Encode & Decode

Supports encoding and decoding across the following BSXScript / BSScript format versions:

| Format | Status |
|---|---|
| BSXScript 1.0 | ✅ Supported |
| BSXScript 2.0 | ✅ Supported |
| BSXScript 3.0 | ✅ Supported |
| BSXScript 3.1 | ✅ Supported |
| BSXScript 3.2 | ✅ Supported |
| BSXScript 3.3 | ✅ Supported |
| BSScript | ✅ Supported |

### 📦 `.bsa` File — Pack & Unpack

- Unpack `.bsa` archive files to extract their contents
- Repack resource files back into `.bsa` archives

### 🖼️ `.bsg` File — Image Codec

- Decode `.bsg` files to `PNG` output
- Encode `PNG` images into `.bsg` format

### 🔀 `.dat` File — Split & Merge

- Split `.dat` files into multiple segments as needed
- Merge multiple segments back into a complete `.dat` file

---

## 📱 Screenshots

> *Screenshots coming soon*

---

## 🚀 Getting Started

### Requirements

- Android 8.0 (API 26) or higher
- Android Studio Hedgehog or later
- NDK installed (for C++ native layer)

### Build

```bash
git clone https://github.com/1wc10086/Liar-Bishop-toolkit.git
cd Liar-Bishop-toolkit
./gradlew assembleRelease
```

---

## 🏗️ Tech Stack

| Layer | Technology |
|---|---|
| Language (UI) | Kotlin |
| Language (Core) | C++ |
| Bridge | JNI |
| UI Framework | Jetpack Compose |
| Design System | Material Design 3 |
| Architecture | MVVM |

> All core functionality — file parsing, encoding/decoding, packing/unpacking — is implemented in native **C++** for performance. The Kotlin layer handles the UI and communicates with the native layer via **JNI**.

---

## 📜 License

This project is licensed under the **GNU Affero General Public License v3.0 (AGPL-3.0)**.  
See the [LICENSE](LICENSE) file for details.

---

## 🙏 Acknowledgements

Special thanks to the following projects for their reference implementations:

- [**GARbro**](https://github.com/crskycode/GARbro) by [@crskycode](https://github.com/crskycode)
- [**BSXScript_Tool**](https://github.com/crskycode/BSXScript_Tool) by [@crskycode](https://github.com/crskycode)

---

<div align="center">
  Made with ❤️ for the Bishop community
</div>
