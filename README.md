# NetGuard Pro — Packet Visualiser

Real-time network packet capture, visualization, and security analysis tool.

## Features
- Live packet capture via Npcap/pcap4j
- Real-time dashboard (packets/sec, bandwidth, unique IPs, health score)
- Geographic IP mapping with interactive Leaflet map
- Security risk analysis and live audit log
- Network gateway/interface selector
- Protocol dictionary and packet inspection

## Requirements
- **Windows** (requires Admin privileges)
- Java 21+
- **Npcap** — download and install from [https://npcap.com/#download](https://npcap.com/#download)

## Setup

1. Clone this repository.
2. Download the free **IP2Location LITE-DB5** and **IP2Proxy LITE-PX2** CSV files from [https://lite.ip2location.com](https://lite.ip2location.com).
3. Place the files in `src/main/resources/data/` and rename them to `locations.csv` and `risk.csv`.
4. Download and install **Npcap** from [https://npcap.com/#download](https://npcap.com/#download).
5. Run the application as **Administrator**.

The app will warn you at startup if any files are missing — geo-mapping and risk detection will be limited without them.

## Build & Run
```bash
mvn clean javafx:run
```

Run with `--enable-native-access=ALL-UNNAMED`.

## Third-Party Credits
- **Npcap** — Packet capture driver. [https://npcap.com](https://npcap.com)
- **IP2Location LITE** — IP geolocation database. This product uses the IP2Location LITE database for IP geolocation. [https://lite.ip2location.com](https://lite.ip2location.com)
- **IP2Proxy LITE** — IP proxy detection database. [https://lite.ip2location.com](https://lite.ip2location.com)
- **Leaflet** — Interactive maps. [https://leafletjs.com](https://leafletjs.com)
- **pcap4j** — Java library for packet capture. [https://www.pcap4j.org](https://www.pcap4j.org)
- **ControlsFX**, **TilesFX**, **Ikonli**, **BootstrapFX** — JavaFX UI components.

## License
MIT
