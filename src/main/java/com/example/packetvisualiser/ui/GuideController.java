package com.example.packetvisualiser.ui;

import javafx.fxml.FXML;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class GuideController {

    @FXML private WebView guideWebView;

    @FXML
    public void initialize() {
        WebEngine engine = guideWebView.getEngine();
        engine.loadContent(HTML, "text/html");
    }

    private static final String HTML = """
<!DOCTYPE html><html><head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1.0">
<style>
*{margin:0;padding:0;box-sizing:border-box}
body{font-family:'Segoe UI',sans-serif;background:#0a1210;color:#b8cfc8;padding:20px;max-width:900px;margin:0 auto}
h1{color:#52dc93;font-size:24px;margin:8px 0 16px 0}
h2{color:#6a9e8a;font-size:15px;margin:20px 0 8px 0;letter-spacing:2px;text-transform:uppercase}
h3{color:#6dcba0;font-size:15px;margin:0 0 8px 0}
h4{color:#8addb5;font-size:14px;margin:0 0 6px 0}
p{font-size:13px;line-height:1.6;margin:0 0 6px 0}
.card{background:rgba(8,12,10,0.92);border:1px solid rgba(133,177,169,0.16);border-radius:10px;padding:16px;margin-bottom:14px}
.code{color:#7de8a8;font-family:'Consolas',monospace;font-size:12px}
b{color:#c6d7d2}
.sep{border:none;border-top:1px solid rgba(82,220,147,0.15);margin:12px 0}
.green{color:#52dc93}
.yellow{color:#f0d040}
.red{color:#ff4444}
ul{padding-left:18px;font-size:13px;line-height:1.6}
li{margin:2px 0}
</style>
</head><body>

<h1>PACKET VISUALISER — USER GUIDE</h1>

<div class="card">
<h3>What is Packet Visualiser?</h3>
<p>Packet Visualiser is a real-time network traffic analysis tool that captures packets from your network interface and presents them in a visual, interactive dashboard. It helps you monitor network health, detect threats, and understand traffic patterns — all without needing deep networking expertise.</p>
</div>

<div class="card">
<h3>How It Works</h3>
<p><b>1. Capture</b> — Npcap listens on your chosen network interface and captures raw Ethernet frames.</p>
<p><b>2. Parse</b> — Each packet is dissected to extract protocol headers: MAC addresses, IP addresses, TCP/UDP ports, flags, and payload.</p>
<p><b>3. Analyse</b> — Packets are enriched with GeoIP location (IP → city/country/lat-lon via a built-in 70MB database) and a security risk assessment.</p>
<p><b>4. Visualise</b> — Data flows into the Dashboard (metrics, charts, security log), Live Feed (packet table), and World Map (geographic connections).</p>
</div>

<hr class="sep">
<h2>TECH TERMS</h2>

<div class="card">
<h4>IP Address</h4>
<p>A unique numerical label assigned to every device on a network (e.g. 192.168.1.1). <span class="code">Source IP</span> is the sender, <span class="code">Destination IP</span> is the receiver. Public IPs are routable on the internet; private IPs (10.x.x.x, 192.168.x.x, 172.16-31.x.x) stay inside your local network.</p>
</div>

<div class="card">
<h4>MAC Address</h4>
<p>A hardware identifier burned into every network interface card (e.g. AA:BB:CC:DD:EE:FF). Used for communication within the same local network segment.</p>
</div>

<div class="card">
<h4>Port</h4>
<p>A virtual endpoint for network communication (0–65535). <span class="code">Port 80</span> = HTTP web traffic, <span class="code">443</span> = HTTPS (secure web), <span class="code">53</span> = DNS. The app shows source port and destination port separately.</p>
</div>

<div class="card">
<h4>TCP / UDP</h4>
<p><b>TCP</b> — reliable, connection-oriented. Used for web pages, email, file transfers. Flags: SYN (start), ACK (acknowledge), FIN (end), RST (reset).</p>
<p><b>UDP</b> — fast, connectionless, no retransmission. Used for streaming, VoIP, DNS, gaming.</p>
</div>

<div class="card">
<h4>Packet / Frame</h4>
<p>A unit of data sent over a network. An <span class="code">Ethernet frame</span> wraps the IP packet, which wraps the TCP/UDP segment, which carries the application payload. Typical size: 64–1500 bytes.</p>
</div>

<div class="card">
<h4>Protocol</h4>
<p>A set of rules governing data format and transmission. Common: <span class="code">TCP</span>, <span class="code">UDP</span>, <span class="code">ICMP</span> (ping), <span class="code">DNS</span> (domain lookup), <span class="code">HTTP/HTTPS</span> (web), <span class="code">ARP</span> (address resolution). The app classifies traffic as <span class="code">Web Data</span> (port 80/443) or <span class="code">System Data</span> (everything else) in the dashboard pie chart.</p>
</div>

<div class="card">
<h4>GeoIP Location</h4>
<p>Mapping an IP address to a geographic location (city, country, lat/lon). The app uses a built-in GeoIP database loaded at startup — no external API calls needed.</p>
</div>

<div class="card">
<h4>VPN / TOR / Proxy</h4>
<p>Technologies that mask the true origin of network traffic. Flagged as <span class="code yellow">privacy risks</span> (yellow on the map).</p>
</div>

<div class="card">
<h4>Hex Dump</h4>
<p>A raw hexadecimal representation of the packet's payload bytes, shown alongside their ASCII equivalents. Used in Engineer Mode for deep packet inspection.</p>
</div>

<div class="card">
<h4>TCP Flags</h4>
<p>Control bits in the TCP header: <span class="code">SYN</span> (initiate), <span class="code">ACK</span> (acknowledge), <span class="code">FIN</span> (graceful close), <span class="code">RST</span> (force close), <span class="code">PSH</span> (push data), <span class="code">URG</span> (urgent data).</p>
</div>

<hr class="sep">
<h2>PAGES</h2>

<div class="card">
<h3>Gateway (Start Page)</h3>
<p>Select your network interface and click <span class="code">Start Capture</span>. Requires Administrator privileges and Npcap. Once started, switches to Dashboard.</p>
</div>

<div class="card">
<h3>Dashboard</h3>
<p>The main monitoring hub, auto-refreshes every 5 seconds:</p>
<ul>
<li><b>Metric cards</b> — packets per 5 sec, bandwidth utilisation (%), unique IPs</li>
<li><b>Country bar chart</b> — top source countries</li>
<li><b>Health score</b> — <span class="green">green</span> (safe), <span class="yellow">yellow</span> (warning), <span class="red">red</span> (danger)</li>
<li><b>Protocol pie chart</b> — Web Data vs System Data</li>
<li><b>Security log</b> — real-time threat events</li>
<li><b>Top Talkers</b> — source IPs with most traffic</li>
</ul>
</div>

<div class="card">
<h3>Live Feed</h3>
<p>Real-time table of every captured packet. Uses filter buttons (All / Secure / Privacy / Malicious). Pause/Resume freezes the feed for inspection. Click a row to see Layman Mode (plain-English story) and Engineer Mode (IPs, ports, MAC, TCP flags, hex dump). Row colours: <span class="red">red</span> = malicious, <span class="yellow">yellow</span> = VPN/TOR/Proxy, no tint = secure.</p>
</div>

<div class="card">
<h3>World Map</h3>
<p>Geographic view of your traffic. <b>White dot</b> = your location (resolved from your public IP via ip-api.com). Coloured lines to destinations:</p>
<ul>
<li><span class="green">Green</span> = secure traffic</li>
<li><span class="yellow">Yellow</span> = privacy risk (VPN/TOR/Proxy)</li>
<li><span class="red">Red</span> = malicious</li>
</ul>
<p>Thicker lines = higher severity. Auto-refreshes every 10 seconds.</p>
</div>

<hr class="sep">
<h2>RISK INDICATORS</h2>

<div class="card">
<h3>Security Status Labels</h3>
<ul>
<li><span class="green">&#10003; Safe</span> — no threats detected</li>
<li><span class="yellow">&#9888; VPN / TOR / Proxy</span> — privacy risk</li>
<li><span class="red">&#10007; Malicious</span> — high-risk traffic</li>
</ul>
<p>Network Health Score (0–100%) drops with each malicious event and recovers on safe traffic.</p>
</div>

<div class="card">
<h3>Map Line Colours</h3>
<p><span class="green">Green (#44d98a)</span> — secure &nbsp; <span class="yellow">Yellow (#f0d040)</span> — privacy &nbsp; <span class="red">Red (#ff4444)</span> — malicious</p>
</div>

<hr class="sep">
<h2>PREREQUISITES</h2>

<div class="card">
<ul>
<li><b>Windows</b> (required for Npcap)</li>
<li><b>Administrator privileges</b> (packet capture needs elevation)</li>
<li><b>Npcap driver</b> (checked at startup)</li>
<li><b>Java 21+</b></li>
</ul>
</div>

<div class="card">
<h3>About the Technology</h3>
<p>Built with JavaFX 21, Maven, and Pcap4J. GeoIP database contains ~1.2 million IP ranges. Map uses Leaflet 1.7.1 bundled locally (no internet required). Dark green CSS theme — no inline -fx- properties.</p>
</div>

</body></html>
""";
}
