package com.cardiff.comm.controller;

import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.CategoryBlockModel;
import com.cardiff.comm.service.BlockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

/**
 * Controller for handling block-related web requests
 * Handles user web requests and returns appropriate views
 */
@Slf4j
@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class BlockController {
    private final BlockService blockService;

    /**
     * Index page - Displays Main Street
     * GET /
     * @return ModelAndView containing main blocks and view name
     */
    @GetMapping("/")
    public ModelAndView home() {
        ModelAndView mav = new ModelAndView("index");
        List<CategoryBlockModel> mainBlocks = blockService.getMainBlocks();
        mav.addObject("mainBlocks", mainBlocks);
        return mav;
    }

    @GetMapping("/secondary")
    public ModelAndView secondary(String ns){
        ModelAndView mav = new ModelAndView("secondary");
        List<CategoryBlockModel> secondaryBlocks = blockService.getSecondaryBlocks(ns);
        mav.addObject("secondaryBlocks", secondaryBlocks);

        return mav;
    }

    @GetMapping("/tertiary")
    public  ModelAndView tertiary(@RequestParam("navigationId") Long navigationId) {
        ModelAndView mav = new ModelAndView("tertiary");
        List<BlockModel> tertiaryBlocks = blockService.getNavigationTertiaryBlocks(navigationId);
        mav.addObject("tertiaryBlocks", tertiaryBlocks);
        return mav;
    }
}

