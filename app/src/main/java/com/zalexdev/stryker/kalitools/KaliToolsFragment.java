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
        final String bin;
        final String desc;
        final boolean androidSide;

        ToolSpec(String title, String pkg, String bin, String desc, boolean androidSide) {
            this.title = title;
            this.pkg = pkg;
            this.bin = bin;
            this.desc = desc;
            this.androidSide = androidSide;
        }
    }

    private static final ToolSpec[] TOOLS = {
            new ToolSpec("SQLMap", "sqlmap", "sqlmap", "Automated SQL injection detection & database audit", false),
            new ToolSpec("Nikto", "nikto", "nikto", "Web server misconfiguration & vulnerability scanner", false),
            new ToolSpec("Gobuster", "gobuster", "gobuster", "Directory & file brute-forcing using SecLists", false),
            new ToolSpec("ffuf", "ffuf", "ffuf", "High-speed web fuzzer for hidden endpoints", false),
            new ToolSpec("WhatWeb", "whatweb", "whatweb", "CMS, framework & server technology fingerprinting", false),
            new ToolSpec("WAFW00F", "wafw00f", "wafw00f", "Web Application Firewall (WAF) detection", false),
            new ToolSpec("DNSenum", "dnsenum", "dnsenum", "DNS record & subdomain enumeration", false),
            new ToolSpec("TLS Audit", "openssl", "openssl", "Inspect target SSL/TLS certificate chain", false),
            new ToolSpec("Whois/Dig", "dnsutils", "dig", "Domain WHOIS and DNS record lookup", false),
            new ToolSpec("Shizuku / Sys", "", "id", "Android UID, Shizuku status, interfaces & OS info", true)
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

        if (!spec.androidSide && rawTarget.isEmpty()) {
            Toast.makeText(context, "Enter a target URL, domain, or IP", Toast.LENGTH_SHORT).show();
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
            case "WhatWeb":
                return "whatweb -v '" + target + "'" + tail;
            case "WAFW00F":
                return "wafw00f '" + target + "'" + tail;
            case "DNSenum":
                return "dnsenum '" + hostOnly + "'" + tail;
            case "TLS Audit":
                return "openssl s_client -connect '" + hostOnly + ":443' -servername '" + hostOnly
                        + "' </dev/null 2>/dev/null | openssl x509 -noout -subject -issuer -dates" + tail;
            case "Whois/Dig":
                return "dig ANY '" + hostOnly + "' +noall +answer; whois '" + hostOnly + "' | head -n 40" + tail;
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
