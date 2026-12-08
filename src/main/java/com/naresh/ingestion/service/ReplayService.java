package com.naresh.ingestion.service;

import com.naresh.ingestion.dto.request.ReplayRequest;
import com.naresh.ingestion.dto.response.ReplayResponse;

public interface ReplayService {

    ReplayResponse replay(ReplayRequest request);
}
