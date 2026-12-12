# MexlerOSS

<p align="center">
  <strong>A mobile penetration testing & security research suite for Android powered by Kali Linux (arm64)</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%207.0%2B%20(arm64--v8a)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/OS-Kali%20Linux%20Rolling-557C94?style=for-the-badge&logo=kalilinux&logoColor=white" alt="Kali Linux" />
  <img src="https://img.shields.io/badge/Root-Su%20%7C%20Shizuku%20%7C%20Rootless%20VM-FF6F00?style=for-the-badge" alt="Execution Modes" />
  <img src="https://img.shields.io/badge/License-GPL%20v3.0-blue?style=for-the-badge" alt="License" />
</p>

<p align="center">
  <a href="https://github.com/mexxz-01"><img src="https://img.shields.io/badge/GitHub-mexxz--01-181717?style=flat-square&logo=github" alt="GitHub" /></a>
  <a href="https://t.me/mexxz_here"><img src="https://img.shields.io/badge/Telegram-%40mexxz__here-26A5E4?style=flat-square&logo=telegram" alt="Telegram" /></a>
</p>

---

**MexlerOSS** brings a full **Kali Linux (`kali-rolling`, arm64)** environment and curated network, wireless, web, and hardware security tools into a unified Material 3 Android interface.

It supports **three execution modes**:
- **Root (`su`)** — Native Kali Linux `chroot` under `/data/local/stryker/release` for direct hardware and monitor-mode access.
- **Shizuku (Temporary Root / ADB Shell)** — Uses Shizuku (`uid=0` or ADB `uid=2000` via Wireless Debugging) to grant elevated Android privileges without permanent root, pairing seamlessly with the rootless Kali VM.
- **Rootless VM / UML** — Boots the same Kali Linux rootfs inside an arm64 QEMU virtual machine or User Mode Linux (UML) when root is unavailable.

---

## Topics & Tags

`android` · `kali-linux` · `kali-rolling` · `pentest` · `security-tools` · `shizuku` · `arm64` · `wifi-audit` · `metasploit` · `hid-attacks` · `usb-gadget` · `mexleross`

---

## Capabilities

| Module | Description |
|---|---|
| **Dashboard** | Live overview of the Kali environment, USB adapters, mounted state, and quick actions. |
| **WiFi Networks** | Scan, deauth, handshake capture, and WPS attacks (Pixie Dust, common/custom pins) via external monitor-mode adapters. |
| **Handshakes** | Local handshake storage with rename, share, export, and on-device cracking via Aircrack-ng / Hashcat. |
| **MAC Changer** | Inline + dedicated MAC randomizer with persistent profiles. |
| **WhisperPair (BLE)** | Fast Pair device discovery, CVE-2025-36911 check & exploit chain, and HFP audio capture/passthrough. |
| **Local Network & Nmap** | Host discovery, port scans, OS fingerprinting, NSE scripts, and per-device exploit dispatch. |
| **Web Scanner (Nuclei)** | Multi-target Nuclei scans with severity-grouped findings and evidence. |
| **Kali Toolset** | Includes `metasploit-framework`, `exploitdb`, `sqlmap`, `nikto`, `gobuster`, `ffuf`, `whatweb`, `wafw00f`, `john`, `hashcat`, `wifite`, `bettercap`, `responder`, `dnsenum`, `fierce`, `enum4linux-ng`, `proxychains4`, `seclists`, and more. |
| **Arsenal** | Custom exploit / scanner database with template arguments (`{IP}`, `{PORT}`, `{MAC}`, `{GW}`, `{MASK}`). |
| **HID Attacks** | DuckyScript-compatible USB HID injection with 7 bundled keyboard layouts (US/GB/DE/FR/ES/IT/RU). |
| **USB Arsenal** | USB-gadget profile manager (HID keyboard/mouse, mass-storage, RNDIS/ECM/ACM, custom VID/PID/serial). |
| **GeoMac** | OpenStreetMap view of captured BSSIDs / handshakes with KML/CSV export. |
| **VNC Desktop** | Launch an in-guest XFCE-VNC session and view it locally. |
| **Built-in Terminal** | Native terminal emulator dropping straight into the Kali Linux environment. |

---

## Requirements

- **Android 7.0+ (arm64-v8a)**
- **Execution mode** (one of):
  - **Rooted device** (Magisk or KernelSU) for native Kali `chroot`
  - **Shizuku** (Wireless Debugging / ADB) for temporary elevated privileges
  - **Unrooted arm64 device** using the built-in Rootless VM / UML engine
- **~2–4 GB free internal storage** for the Kali Linux rootfs and pentest toolset
- **External monitor-mode USB Wi-Fi adapter** (optional, e.g. Atheros AR9271 / Realtek RTL8812AU) for Wi-Fi injection & handshake capture
- **Gadget-capable kernel** (optional) for HID Attacks and USB Arsenal (`CONFIG_USB_CONFIGFS`, `CONFIG_USB_CONFIGFS_F_HID`)

---

## Building from Source

### Android APK
```bash
# Debug APK
./gradlew assembleDebug

# Release APK (minified + R8)
./gradlew assembleRelease
```
Output APKs are generated in `app/build/outputs/apk/`.

### Kali Linux Rootfs & VM Image
On a Linux host (or via the included GitHub Actions workflow **Build Kali Linux Rootfs & VM Image**):
```bash
sudo bash images/rootfs/build.sh
sudo bash images/rootfs/audit.sh images/out/vm/rootfs.img
```
This produces `images/out/chroot64-kali.tar.gz` and `images/out/vm/rootfs.imgz`.

---

## Author & Community

- **GitHub**: [mexxz-01](https://github.com/mexxz-01)
- **Telegram**: [@mexxz_here](https://t.me/mexxz_here)

---

## License

Licensed under the **GNU General Public License v3.0** — see [`LICENSE`](LICENSE) and [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).

---

## Disclaimer

MexlerOSS is provided **for authorized security testing, education and research only**. You are responsible for complying with all applicable laws and obtaining explicit permission before testing any system or device you do not own. The authors accept no liability for misuse.
