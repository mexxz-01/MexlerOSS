package com.zalexdev.stryker.kalitools;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.zalexdev.stryker.R;
import com.zalexdev.stryker.engine.Apt;
import com.zalexdev.stryker.utils.Core;
import com.zalexdev.stryker.utils.ShizukuHelper;

import java.util.ArrayList;

public class KaliToolsFragment extends Fragment {

    private static final class ToolSpec {
        final String title;
        final String pkg;
        final String desc;
        final boolean androidSide;

        ToolSpec(String title, String pkg, String desc, boolean androidSide) {
            this.title = title;
            this.pkg = pkg;
            this.desc = desc;
            this.androidSide = androidSide;
        }
    }

    private static final ToolSpec[] TOOLS = {
            // Web & API
            new ToolSpec("SQLMap", "sqlmap", "Automated SQL injection detection & database takeover", false),
            new ToolSpec("Nikto", "nikto", "Web server misconfiguration & vulnerability scanner", false),
            new ToolSpec("Gobuster", "gobuster", "Directory, file & DNS brute-forcing with SecLists", false),
            new ToolSpec("ffuf", "ffuf", "Fast web fuzzer for hidden routes & parameters", false),
            new ToolSpec("Nuclei", "nuclei", "Template-based web & CVE vulnerability scanner", false),
            new ToolSpec("WhatWeb", "whatweb", "CMS, framework & server technology fingerprinting", false),
            new ToolSpec("WAFW00F", "wafw00f", "Web Application Firewall (WAF) detection", false),
            new ToolSpec("WPScan", "wpscan", "WordPress security & plugin vulnerability scanner", false),
            new ToolSpec("Dirb", "dirb", "Recursive web content & directory scanner", false),
            // Network & Enumeration
            new ToolSpec("Nmap Service", "nmap", "Aggressive service version & default script scan", false),
            new ToolSpec("Masscan", "masscan", "High-speed TCP port scanner", false),
            new ToolSpec("enum4linux-ng", "enum4linux-ng", "Windows/Samba SMB share & user enumeration", false),
            new ToolSpec("Responder", "responder", "LLMNR, NBT-NS & mDNS network analyzer", false),
            new ToolSpec("Bettercap", "bettercap", "Network recon, BLE & MITM framework", false),
            new ToolSpec("SSLScan", "sslscan", "TLS/SSL cipher suite & certificate audit", false),
            // DNS & OSINT
            new ToolSpec("DNSenum", "dnsenum", "DNS records, zone transfer & subdomain enumeration", false),
            new ToolSpec("Fierce", "fierce", "Domain & non-contiguous IP space scanner", false),
            new ToolSpec("theHarvester", "theharvester", "OSINT email, subdomain & host collector", false),
            new ToolSpec("TLS Audit", "openssl", "Inspect target SSL/TLS certificate chain", false),
            new ToolSpec("Whois/Dig", "dnsutils", "Domain WHOIS and DNS record lookup", false),
            // Wireless & Cracking
            new ToolSpec("Wifite", "wifite", "Automated wireless auditing (monitor-mode adapter)", false),
            new ToolSpec("John", "john", "John the Ripper password & hash auditor", false),
            new ToolSpec("Hashcat", "hashcat", "High-speed hash recovery & benchmark", false),
            new ToolSpec("Hydra", "hydra", "Multi-protocol online login auditor", false),
            // Exploitation & Proxy
            new ToolSpec("SearchSploit", "exploitdb", "Search offline Exploit-DB for target/keyword", false),
            new ToolSpec("ProxyChains4", "proxychains4", "Route Kali tools through SOCKS/Tor proxies", false),
            new ToolSpec("Shizuku / Sys", "", "Android UID, Shizuku status, interfaces & OS info", true)
    };

    private Core core;
    private Context context;
    private Activity activity;

    private TextInputEditText targetInput;
    private TextInputEditText flagsInput;
    private ChipGroup chipGroup;
    private TextView descText;
    private TextView statusText;
    private TextView outputText;
    private ProgressBar progressBar;
    private MaterialButton runBtn;
    private MaterialButton installBtn;

    private int selectedIndex = 0;
    private volatile boolean running = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.kali_tools_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        context = getContext();
        activity = getActivity();
        core = new Core(context);

        targetInput = view.findViewById(R.id.kali_target_input);
        flagsInput = view.findViewById(R.id.kali_flags_input);
        chipGroup = view.findViewById(R.id.kali_tool_chips);
        descText = view.findViewById(R.id.kali_tool_desc);
        statusText = view.findViewById(R.id.kali_status_text);
        outputText = view.findViewById(R.id.kali_output_text);
        progressBar = view.findViewById(R.id.kali_progress);
        runBtn = view.findViewById(R.id.kali_run_btn);
        installBtn = view.findViewById(R.id.kali_install_btn);

        for (int i = 0; i < TOOLS.length; i++) {
            final int idx = i;
            Chip chip = new Chip(context);
            chip.setId(View.generateViewId());
            chip.setText(TOOLS[i].title);
            chip.setCheckable(true);
            chip.setClickable(true);
            if (i == 0) chip.setChecked(true);
            chip.setOnClickListener(v -> selectTool(idx));
            chipGroup.addView(chip);
        }
        selectTool(0);

        runBtn.setOnClickListener(v -> runSelectedTool());
        installBtn.setOnClickListener(v -> installSelectedTool());
        view.findViewById(R.id.kali_copy_btn).setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("MexlerOSS Kali output", outputText.getText()));
                Toast.makeText(context, "Output copied", Toast.LENGTH_SHORT).show();
            }
        });
        view.findViewById(R.id.kali_clear_btn).setOnClickListener(v -> outputText.setText(""));
    }

    private void selectTool(int idx) {
        selectedIndex = idx;
        ToolSpec spec = TOOLS[idx];
        descText.setText(spec.desc);
        installBtn.setVisibility(spec.androidSide || spec.pkg.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void runSelectedTool() {
        if (running) return;
        ToolSpec spec = TOOLS[selectedIndex];
        String rawTarget = targetInput.getText() == null ? "" : targetInput.getText().toString().trim();
        String extra = flagsInput.getText() == null ? "" : flagsInput.getText().toString().trim();

        boolean targetOptional = spec.androidSide || "Wifite".equals(spec.title) || "Hashcat".equals(spec.title);
        if (spec.androidSide && ShizukuHelper.isBinderAlive() && !ShizukuHelper.hasPermission()) {
            ShizukuHelper.requestPermission();
            Toast.makeText(context, "Grant Shizuku permission, then tap Run Tool again", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!targetOptional && rawTarget.isEmpty()) {
            Toast.makeText(context, "Enter a target URL, domain, IP, or keyword", Toast.LENGTH_SHORT).show();
            return;
        }

        String safeTarget = rawTarget.replace("'", "'\\''");
        String hostOnly = safeTarget.replaceFirst("^https?://", "").replaceAll("/.*$", "");
        String cmd = buildCommand(spec, safeTarget, hostOnly, extra);

        setBusy(true, "Running " + spec.title + "...");
        outputText.append("\n$ " + cmd + "\n");

        new Thread(() -> {
            ArrayList<String> lines = spec.androidSide
                    ? core.customCommand(cmd, true)
                    : core.customChrootCommand(cmd);
            ui(() -> {
                if (lines.isEmpty()) {
                    outputText.append("[no output — ensure Kali VM/chroot is running, or tap Install]\n");
                } else {
                    for (String l : lines) {
                        outputText.append(l + "\n");
                    }
                }
                setBusy(false, "Finished " + spec.title);
            });
        }, "kali-hub-run").start();
    }

    private String buildCommand(ToolSpec spec, String target, String hostOnly, String extra) {
        String tail = extra.isEmpty() ? "" : " " + extra;
        switch (spec.title) {
            case "SQLMap":
                return "sqlmap -u '" + target + "' --batch --banner" + tail;
            case "Nikto":
                return "nikto -h '" + target + "' -Tuning 123" + tail;
            case "Gobuster":
                return "gobuster dir -u '" + target
                        + "' -w /usr/share/seclists/Discovery/Web-Content/common.txt -t 20" + tail;
            case "ffuf":
                String fuzzUrl = target.contains("FUZZ") ? target : (target.replaceAll("/$", "") + "/FUZZ");
                return "ffuf -u '" + fuzzUrl
                        + "' -w /usr/share/seclists/Discovery/Web-Content/common.txt -mc 200,301,302,403" + tail;
            case "Nuclei":
                return "nuclei -u '" + target + "' -silent" + tail;
            case "WhatWeb":
                return "whatweb -v '" + target + "'" + tail;
            case "WAFW00F":
                return "wafw00f '" + target + "'" + tail;
            case "WPScan":
                return "wpscan --url '" + target + "' --no-banner" + tail;
            case "Dirb":
                return "dirb '" + target + "' -S" + tail;
            case "Nmap Service":
                return "nmap -sV -sC -T4 '" + hostOnly + "'" + tail;
            case "Masscan":
                return "masscan '" + hostOnly + "' -p1-1000 --rate=500" + tail;
            case "enum4linux-ng":
                return "enum4linux-ng -A '" + hostOnly + "'" + tail;
            case "Responder":
                return "responder -I " + (hostOnly.isEmpty() ? "wlan0" : hostOnly) + " -A" + tail;
            case "Bettercap":
                return "bettercap -eval 'net.probe on; net.show'" + tail;
            case "SSLScan":
                return "sslscan --no-colour '" + hostOnly + "'" + tail;
            case "DNSenum":
                return "dnsenum '" + hostOnly + "'" + tail;
            case "Fierce":
                return "fierce --domain '" + hostOnly + "'" + tail;
            case "theHarvester":
                return "theHarvester -d '" + hostOnly + "' -b all -l 50" + tail;
            case "TLS Audit":
                return "openssl s_client -connect '" + hostOnly + ":443' -servername '" + hostOnly
                        + "' </dev/null 2>/dev/null | openssl x509 -noout -subject -issuer -dates" + tail;
            case "Whois/Dig":
                return "dig ANY '" + hostOnly + "' +noall +answer; whois '" + hostOnly + "' | head -n 40" + tail;
            case "Wifite":
                return "wifite --kill" + tail;
            case "John":
                return "john '" + target + "'" + tail;
            case "Hashcat":
                return target.isEmpty() ? "hashcat --benchmark-all" : "hashcat '" + target + "'" + tail;
            case "Hydra":
                return "hydra -h | head -n 25" + (target.isEmpty() ? "" : "; hydra " + target + tail);
            case "SearchSploit":
                return "searchsploit '" + target + "'" + tail;
            case "ProxyChains4":
                return "proxychains4 curl -s https://ifconfig.me" + tail;
            default:
                return "id; echo 'Shizuku granted=" + ShizukuHelper.isAvailableAndGranted()
                        + " uid=" + ShizukuHelper.getUid()
                        + "'; getprop ro.build.version.release; ip -brief addr";
        }
    }

    private void installSelectedTool() {
        if (running) return;
        ToolSpec spec = TOOLS[selectedIndex];
        if (spec.pkg.isEmpty()) return;

        setBusy(true, "Installing " + spec.pkg + "...");
        outputText.append("\n$ apt-get install -y " + spec.pkg + "\n");

        new Thread(() -> {
            String cmd = TextUtils.join("; ", Apt.env())
                    + "; apt-get update -qq && apt-get install -y --no-install-recommends " + spec.pkg;
            ArrayList<String> lines = core.customChrootCommand(cmd);
            ui(() -> {
                for (String l : lines) outputText.append(l + "\n");
                setBusy(false, "Installed " + spec.pkg);
            });
        }, "kali-hub-install").start();
    }

    private void setBusy(boolean busy, String status) {
        running = busy;
        progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
        runBtn.setEnabled(!busy);
        installBtn.setEnabled(!busy);
        statusText.setText(status);
    }

    private void ui(Runnable r) {
        if (activity != null && isAdded()) activity.runOnUiThread(r);
    }
}
