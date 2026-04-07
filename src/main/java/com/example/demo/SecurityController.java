package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

@Controller
public class SecurityController {

    // Khởi tạo Bảng cầu vồng (Rainbow Table) ngay khi Server chạy
    private final Map<String, String> rainbowTable = new HashMap<>();

    public SecurityController() {
        String[] dictionary = {"admin", "123456", "password", "ptit", "ptit123", "root", "toiyeuptit"};
        for (String word : dictionary) {
            rainbowTable.put(generateMD5(word), word);
        }
    }

    // Load trang chủ lần đầu
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // --- LOGIC 1: BRUTE FORCE ---
    @PostMapping("/bruteforce")
    public String analyzeBruteForce(@RequestParam String pwdInput, Model model) {
        model.addAttribute("activeTool", "tool1");
        model.addAttribute("pwdInput", pwdInput);

        if (pwdInput == null || pwdInput.isEmpty()) return "index";

        long charset = 0;
        if (pwdInput.matches(".*[a-z].*")) charset += 26;
        if (pwdInput.matches(".*[A-Z].*")) charset += 26;
        if (pwdInput.matches(".*[0-9].*")) charset += 10;
        if (pwdInput.matches(".*[^a-zA-Z0-9].*")) charset += 32;

        double combinations = Math.pow(charset, pwdInput.length());
        double seconds = combinations / 10_000_000_000.0; // 10 tỷ lần/giây

        String timeStr, badgeClass;
        if (seconds < 1) { timeStr = "TỨC THÌ (< 1s)"; badgeClass = "bg-danger"; }
        else if (seconds < 3600) { timeStr = String.format("~ %.1f Phút", seconds / 60); badgeClass = "bg-warning"; }
        else if (seconds < 86400) { timeStr = String.format("~ %.1f Giờ", seconds / 3600); badgeClass = "bg-warning"; }
        else if (seconds < 31536000) { timeStr = String.format("~ %.1f Ngày", seconds / 86400); badgeClass = "bg-success"; }
        else { timeStr = "HÀNG TRIỆU NĂM"; badgeClass = "bg-success"; }

        model.addAttribute("combinations", String.format("%.2e", combinations));
        model.addAttribute("timeStr", timeStr);
        model.addAttribute("badgeClass", badgeClass);
        
        return "index";
    }

    // --- LOGIC 2: TẠO MÃ MD5 & SALTING ---
    @PostMapping("/hash")
    public String generateHash(@RequestParam String hashText, @RequestParam(required = false) String saltText, Model model) {
        model.addAttribute("activeTool", "tool2");
        model.addAttribute("hashText", hashText);
        model.addAttribute("saltText", saltText);

        if (hashText == null || hashText.isEmpty()) return "index";

        String textToHash = (saltText != null) ? hashText + saltText : hashText;
        model.addAttribute("md5Output", generateMD5(textToHash));
        
        return "index";
    }

    // --- LOGIC 3: RAINBOW TABLE CRACKER ---
    @PostMapping("/crack")
    public String crackHash(@RequestParam String crackInput, Model model) {
        model.addAttribute("activeTool", "tool3");
        model.addAttribute("crackInput", crackInput);

        if (crackInput == null || crackInput.isEmpty()) return "index";

        String crackedPassword = rainbowTable.get(crackInput.trim());
        if (crackedPassword != null) {
            model.addAttribute("crackSuccess", true);
            model.addAttribute("crackedPassword", crackedPassword);
        } else {
            model.addAttribute("crackSuccess", false);
        }
        
        return "index";
    }

    // Hàm băm dùng chung chuẩn Java
    private String generateMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] array = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : array) sb.append(Integer.toHexString((b & 0xFF) | 0x100).substring(1, 3));
            return sb.toString();
        } catch (Exception e) { return "Error"; }
    }
}