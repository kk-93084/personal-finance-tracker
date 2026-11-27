package com.financetracker.controller;

import com.financetracker.dto.SummaryDto.MonthlySummaryResponse;
import com.financetracker.service.SummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/summary")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping
    public MonthlySummaryResponse monthlySummary(@RequestParam(required = false) String month) {
        return summaryService.monthlySummary(month);
    }
}
