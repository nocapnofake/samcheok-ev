package com.samcheok.ev.controller;

import com.samcheok.ev.domain.ChargingStation;
import com.samcheok.ev.service.InconvenienceReportService;
import com.samcheok.ev.service.StationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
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
 * [팀원 B - 충전소 조회·검색 리드] 충전소 목록·4조건 복합 검색·상세·등록 컨트롤러
 */
@Controller
@RequestMapping("/stations")
public class StationController {

    private final StationService stationService;
    private final InconvenienceReportService reportService;

    @Value("${kakao.map.js-key:}")
    private String kakaoMapJsKey;

    public StationController(StationService stationService, InconvenienceReportService reportService) {
        this.stationService = stationService;
        this.reportService = reportService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long regionId,
                       @RequestParam(required = false) String busiNm,
                       @RequestParam(required = false) String speedType,
                       @RequestParam(required = false) String limitYn,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        model.addAttribute("stations", stationService.searchStations(regionId, busiNm, speedType, limitYn, keyword));
        model.addAttribute("regions", stationService.getAllRegions());
        model.addAttribute("operators", stationService.getDistinctOperators());
        model.addAttribute("regionId", regionId);
        model.addAttribute("busiNm", busiNm);
        model.addAttribute("speedType", speedType);
        model.addAttribute("limitYn", limitYn);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeMenu", "stations");
        return "stations";
    }

    @GetMapping("/{stationId}")
    public String detail(@PathVariable Long stationId, Model model) {
        ChargingStation station = stationService.getStationById(stationId);
        model.addAttribute("station", station);
        model.addAttribute("chargers", stationService.getChargersByStation(stationId));
        model.addAttribute("histories", stationService.getStatusHistoryByStation(stationId, 20));
        model.addAttribute("reports", reportService.searchReports(null, stationId, null, null, null));
        model.addAttribute("kakaoMapJsKey", kakaoMapJsKey != null ? kakaoMapJsKey.trim() : "");
        model.addAttribute("activeMenu", "stations");
        return "station-detail";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("station", new ChargingStation());
        model.addAttribute("regions", stationService.getAllRegions());
        model.addAttribute("activeMenu", "stations");
        return "station-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("station") ChargingStation station,
                         BindingResult bindingResult,
                         @RequestParam(defaultValue = "04") String chgerType,
                         @RequestParam(defaultValue = "50") int outputKw,
                         Model model,
                         RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("regions", stationService.getAllRegions());
            model.addAttribute("activeMenu", "stations");
            return "station-form";
        }
        Long id = stationService.createStationWithInitialCharger(station, chgerType, outputKw);
        ra.addFlashAttribute("message", "충전소가 등록되었습니다.");
        return "redirect:/stations/" + id;
    }
}
