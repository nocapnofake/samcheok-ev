package com.samcheok.ev.controller;

import com.samcheok.ev.domain.SyncBatchLog;
import com.samcheok.ev.domain.User;
import com.samcheok.ev.service.EvSyncService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * [팀원 A - API 동기화 리드] 관리자 현황 동기화 컨트롤러
 */
@Controller
@RequestMapping("/sync")
public class SyncController {

    private final EvSyncService syncService;

    public SyncController(EvSyncService syncService) {
        this.syncService = syncService;
    }

    @GetMapping
    public String syncPage(Model model) {
        model.addAttribute("liveApiConfigured", syncService.isLiveApiConfigured());
        model.addAttribute("batches", syncService.getRecentBatches(15));
        model.addAttribute("recentHistories", syncService.getRecentHistories(25));
        model.addAttribute("activeMenu", "sync");
        return "sync";
    }

    @PostMapping("/run")
    public String runSync(@RequestParam(defaultValue = "false") boolean forceSample,
                          HttpSession session,
                          RedirectAttributes ra) {
        User admin = (User) session.getAttribute("loginUser");
        SyncBatchLog result = syncService.syncSamcheokChargers(admin.getUserId(), forceSample);
        if ("SUCCESS".equals(result.getStatus())) {
            ra.addFlashAttribute("message", "동기화 성공 (" + result.getSyncMode() + "): " + result.getMessage());
        } else {
            ra.addFlashAttribute("error", result.getMessage());
        }
        return "redirect:/sync";
    }
}
