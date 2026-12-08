package com.naresh.ingestion.controller;

import com.naresh.ingestion.constant.ApiPaths;
import com.naresh.ingestion.dto.request.ReplayRequest;
import com.naresh.ingestion.dto.response.ReplayResponse;
import com.naresh.ingestion.service.ReplayService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.REPLAYS)
public class ReplayController {

    private final ReplayService replayService;

    public ReplayController(ReplayService replayService) {
        this.replayService = replayService;
    }

    @PostMapping
    public ReplayResponse replay(@RequestBody(required = false) ReplayRequest request) {
        ReplayRequest effective = request != null ? request : new ReplayRequest(null, null, null);
        return replayService.replay(effective);
    }
}
