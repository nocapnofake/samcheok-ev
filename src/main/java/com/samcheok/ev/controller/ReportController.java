package com.samcheok.ev.controller;

import com.samcheok.ev.domain.InconvenienceReport;
import com.samcheok.ev.domain.User;
import com.samcheok.ev.service.InconvenienceReportService;
import com.samcheok.ev.service.StationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * [팀원 D - 불편 제보 리드] 불편 제보 목록·상세·등록·본인 수정/삭제·관리자 상태 변경 컨트롤러
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private final InconvenienceReportService reportService;
    private final StationService stationService;

    public ReportController(InconvenienceReportService reportService, StationService stationService) {
        this.reportService = reportService;
        this.stationService = stationService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long regionId,
                       @RequestParam(required = false) Long stationId,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        model.addAttribute("reports", reportService.searchReports(regionId, stationId, category, status, keyword));
        model.addAttribute("regions", stationService.getAllRegions());
        model.addAttribute("regionId", regionId);
        model.addAttribute("stationId", stationId);
        model.addAttribute("category", category);
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeMenu", "reports");
        return "reports";
    }

    @GetMapping("/{reportId}")
    public String detail(@PathVariable Long reportId, Model model) {
        model.addAttribute("report", reportService.getReportById(reportId));
        model.addAttribute("activeMenu", "reports");
        return "report-detail";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long stationId, Model model) {
        InconvenienceReport form = new InconvenienceReport();
        form.setStationId(stationId);
        model.addAttribute("report", form);
        model.addAttribute("stations", stationService.searchStations(null, null, null, null, null));
        model.addAttribute("mode", "create");
        model.addAttribute("activeMenu", "reports");
        return "report-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("report") InconvenienceReport report,
                         BindingResult bindingResult,
                         HttpSession session,
                         Model model,
                         RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("stations", stationService.searchStations(null, null, null, null, null));
            model.addAttribute("mode", "create");
            model.addAttribute("activeMenu", "reports");
            return "report-form";
        }
        User loginUser = (User) session.getAttribute("loginUser");
        Long id = reportService.createReport(report, loginUser);
        ra.addFlashAttribute("message", "불편 제보가 등록되었습니다.");
        return "redirect:/reports/" + id;
    }

    @GetMapping("/{reportId}/edit")
    public String editForm(@PathVariable Long reportId, HttpSession session, Model model) {
        InconvenienceReport existing = reportService.getReportById(reportId);
        User loginUser = (User) session.getAttribute("loginUser");
        if (!existing.getUserId().equals(loginUser.getUserId()) && !loginUser.isAdmin()) {
            throw new SecurityException("본인이 작성한 제보만 수정할 수 있습니다.");
        }
        model.addAttribute("report", existing);
        model.addAttribute("stations", stationService.searchStations(null, null, null, null, null));
        model.addAttribute("mode", "edit");
        model.addAttribute("activeMenu", "reports");
        return "report-form";
    }

    @PostMapping("/{reportId}/update")
    public String update(@PathVariable Long reportId,
                         @Valid @ModelAttribute("report") InconvenienceReport report,
                         BindingResult bindingResult,
                         HttpSession session,
                         Model model,
                         RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            report.setReportId(reportId);
            model.addAttribute("stations", stationService.searchStations(null, null, null, null, null));
            model.addAttribute("mode", "edit");
            model.addAttribute("activeMenu", "reports");
            return "report-form";
        }
        User loginUser = (User) session.getAttribute("loginUser");
        reportService.updateReport(reportId, report, loginUser);
        ra.addFlashAttribute("message", "제보 내용이 수정되었습니다.");
        return "redirect:/reports/" + reportId;
    }

    @PostMapping("/{reportId}/delete")
    public String delete(@PathVariable Long reportId, HttpSession session, RedirectAttributes ra) {
        User loginUser = (User) session.getAttribute("loginUser");
        reportService.deleteReport(reportId, loginUser);
        ra.addFlashAttribute("message", "불편 제보가 삭제되었습니다.");
        return "redirect:/reports";
    }

    @PostMapping("/{reportId}/status")
    public String changeStatus(@PathVariable Long reportId,
                               @RequestParam String status,
                               @RequestParam(required = false) String adminReply,
                               HttpSession session,
                               RedirectAttributes ra) {
        User admin = (User) session.getAttribute("loginUser");
        reportService.updateStatusByAdmin(reportId, status, adminReply, admin);
        ra.addFlashAttribute("message", "제보 처리 상태가 업데이트되었습니다.");
        return "redirect:/reports/" + reportId;
    }
}
