package com.groseries.presentation.controller;

import com.groseries.application.dto.MasterListDetailDto;
import com.groseries.application.dto.MasterListSummaryDto;
import com.groseries.application.service.MasterListService;

import java.util.List;

public class MasterListController {
    private final MasterListService service;

    public MasterListController(MasterListService service) {
        this.service = service;
    }

    public List<MasterListSummaryDto> getMasterLists() { return service.getMasterLists(); }
    public MasterListDetailDto getMasterListDetail(String month, int year) { return service.getMasterListDetail(month, year); }
    public void deleteMasterList(String month, int year) { service.deleteMasterList(month, year); }
    public Long getGroceryListIdForMasterList(String month, int year) { return service.getGroceryListIdForMasterList(month, year); }
}