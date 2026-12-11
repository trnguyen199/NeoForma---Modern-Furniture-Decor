# NeoForma — Hướng dẫn Upload & Thông số Đầy Đủ

- **Tên Mod:** `NeoForma` (Mod ID nội bộ: `noithat`)
- **Phiên bản Mod:** `1.2.0`
- **Môi trường:** `Client & Server` (Bắt buộc cài trên cả Client và Server)
- **Giấy phép:** `MIT`

> **Quy ước đặt tên file gọn:** `neoforma-<loader>-<minecraft>-1.2.0.jar`  
> Các file ở cột **"Chạy được trên các MC Version"** vẫn hỗ trợ nhiều bản vá liền kề nhờ dải tương thích bên trong `fabric.mod.json` / `mods.toml` / `neoforge.mods.toml`.

---

## Bảng danh sách toàn bộ 27 file `.jar`

| Phiên bản thư mục | Loader / Tag Upload | File JAR | Chạy được trên các MC Version | Java | Dependency bắt buộc |
| --- | --- | --- | --- | --- | --- |
| `1.19.2` | **Fabric** | `releases/1.19.2/neoforma-fabric-1.19.2-1.2.0.jar` | `1.19.2` | **Java 17+** | `Fabric Loader >= 0.16.0` + `Fabric API` |
| `1.19.2` | **Forge** *(chưa có NeoForge)* | `releases/1.19.2/neoforma-forge-1.19.2-1.2.0.jar` | `1.19.2` | **Java 17+** | `Minecraft Forge >= 43` |
| `1.20.1` | **Fabric** | `releases/1.20.1/neoforma-fabric-1.20.1-1.2.0.jar` | `1.20.1` | **Java 17+** | `Fabric Loader >= 0.15.0` + `Fabric API` |
| `1.20.1` | **Forge & NeoForge** *(gộp)* | `releases/1.20.1/neoforma-forge-1.20.1-1.2.0.jar` | `1.20.1` | **Java 17+** | `Forge 47.x` hoặc `NeoForge 47.1.x` |
| `1.21.1` | **Fabric** | `releases/1.21.1/neoforma-fabric-1.21.1-1.2.0.jar` | `1.21`, `1.21.1` | **Java 21+** | `Fabric Loader >= 0.16.0` + `Fabric API` |
| `1.21.1` | **NeoForge** | `releases/1.21.1/neoforma-neoforge-1.21.1-1.2.0.jar` | `1.21`, `1.21.1` | **Java 21+** | `NeoForge >= 21.0` |
| `1.21.1` | **Forge** | `releases/1.21.1/neoforma-forge-1.21.1-1.2.0.jar` | `1.21`, `1.21.1` | **Java 21+** | `Minecraft Forge >= 52` |
| `1.21.3` | **Fabric** | `releases/1.21.3/neoforma-fabric-1.21.3-1.2.0.jar` | `1.21.2`, `1.21.3` | **Java 21+** | `Fabric Loader >= 0.16.0` + `Fabric API` |
| `1.21.3` | **NeoForge** | `releases/1.21.3/neoforma-neoforge-1.21.3-1.2.0.jar` | `1.21.2`, `1.21.3` | **Java 21+** | `NeoForge >= 21.2` |
| `1.21.3` | **Forge** *(không có 1.21.2)* | `releases/1.21.3/neoforma-forge-1.21.3-1.2.0.jar` | `1.21.3` | **Java 21+** | `Minecraft Forge >= 53` |
| `1.21.4` | **Fabric** | `releases/1.21.4/neoforma-fabric-1.21.4-1.2.0.jar` | `1.21.4` | **Java 21+** | `Fabric Loader >= 0.16.0` + `Fabric API` |
| `1.21.4` | **NeoForge** | `releases/1.21.4/neoforma-neoforge-1.21.4-1.2.0.jar` | `1.21.4` | **Java 21+** | `NeoForge >= 21.4` |
| `1.21.4` | **Forge** | `releases/1.21.4/neoforma-forge-1.21.4-1.2.0.jar` | `1.21.4` | **Java 21+** | `Minecraft Forge >= 54` |
| `1.21.5` | **Fabric** | `releases/1.21.5/neoforma-fabric-1.21.5-1.2.0.jar` | `1.21.5` | **Java 21+** | `Fabric Loader >= 0.16.0` + `Fabric API` |
| `1.21.5` | **NeoForge** | `releases/1.21.5/neoforma-neoforge-1.21.5-1.2.0.jar` | `1.21.5` | **Java 21+** | `NeoForge >= 21.5` |
| `1.21.5` | **Forge** | `releases/1.21.5/neoforma-forge-1.21.5-1.2.0.jar` | `1.21.5` | **Java 21+** | `Minecraft Forge >= 55` |
| `1.21.8` | **Fabric** | `releases/1.21.8/neoforma-fabric-1.21.8-1.2.0.jar` | `1.21.6`, `1.21.7`, `1.21.8` | **Java 21+** | `Fabric Loader >= 0.16.10` + `Fabric API` |
| `1.21.8` | **NeoForge** | `releases/1.21.8/neoforma-neoforge-1.21.8-1.2.0.jar` | `1.21.6`, `1.21.7`, `1.21.8` | **Java 21+** | `NeoForge >= 21.6` |
| `1.21.8` | **Forge** | `releases/1.21.8/neoforma-forge-1.21.8-1.2.0.jar` | `1.21.6`, `1.21.7`, `1.21.8` | **Java 21+** | `Minecraft Forge >= 56` |
| `1.21.10` | **Fabric** | `releases/1.21.10/neoforma-fabric-1.21.10-1.2.0.jar` | `1.21.10` | **Java 21+** | `Fabric Loader >= 0.17.2` + `Fabric API` |
| `1.21.10` | **NeoForge** | `releases/1.21.10/neoforma-neoforge-1.21.10-1.2.0.jar` | `1.21.10` | **Java 21+** | `NeoForge >= 21.10` |
| `1.21.10` | **Forge** | `releases/1.21.10/neoforma-forge-1.21.10-1.2.0.jar` | `1.21.10` | **Java 21+** | `Minecraft Forge >= 60` |
| `1.21.11` | **Fabric** | `releases/1.21.11/neoforma-fabric-1.21.11-1.2.0.jar` | `1.21.11` | **Java 21+** | `Fabric Loader >= 0.18.0` + `Fabric API` |
| `1.21.11` | **NeoForge** | `releases/1.21.11/neoforma-neoforge-1.21.11-1.2.0.jar` | `1.21.11` | **Java 21+** | `NeoForge >= 21.11` |
| `1.21.11` | **Forge** | `releases/1.21.11/neoforma-forge-1.21.11-1.2.0.jar` | `1.21.11` | **Java 21+** | `Minecraft Forge >= 61` |
| `26.1.2` | **Fabric** *(gộp 26.1–26.1.2)* | `releases/26.1.2/neoforma-fabric-26.1.2-1.2.0.jar` | `26.1`, `26.1.1`, `26.1.2` | **Java 25+** | `Fabric Loader >= 0.20.0` + `Fabric API` |
| `26.1.2` | **NeoForge** *(gộp 26.1–26.1.2)* | `releases/26.1.2/neoforma-neoforge-26.1.2-1.2.0.jar` | `26.1`, `26.1.1`, `26.1.2` | **Java 25+** | `NeoForge >= 26.1.0` |

> **Lưu ý về Minecraft `26.1.3`:** Phiên bản `26.1.3` **không tồn tại** trong danh sách phát hành chính thức của Mojang (`version_manifest_v2.json`), Fabric API và NeoForge/NeoForm (Mojang nhảy thẳng từ `26.1.2` lên `26.2` và `26.3`), nên không thể tạo bản build cho `26.1.3`. Nếu bạn muốn xuất bản cho **`26.2`** hoặc **`26.3`**, hãy báo để tôi build thêm.

---

## Bộ ảnh truyền thông (`releases/media/`)
- **Ảnh đại diện Mod:** `releases/media/neoforma-avatar.png` (`512x512` PNG) / `releases/media/neoforma-avatar.jpg`
- **6 ảnh chụp trực tiếp trong game (`1600x900` PNG):** `1_all_101_blocks_overview.png` .. `6_garden_cafe_sunset.png`
