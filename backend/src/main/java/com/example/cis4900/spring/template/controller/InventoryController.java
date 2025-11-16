package com.example.cis4900.spring.template.controller;

import com.example.cis4900.spring.template.dto.InventorySummaryResponse;
import com.example.cis4900.spring.template.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {

    private static final Logger LOG = LoggerFactory.getLogger(InventoryController.class);

    private final InventoryService inventoryService;

    public InventoryController(final InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/summary")
    @ResponseStatus(HttpStatus.OK)
    public InventorySummaryResponse getInventorySummary() {
        LOG.debug("Processing inventory summary request");
        return inventoryService.getInventorySummary();
    }
}

