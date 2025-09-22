package com.example.ragsummarizer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@Controller
public class SummarizerController {

    private static final Logger logger = LoggerFactory.getLogger(SummarizerController.class);

    @Autowired
    private SummarizationService summarizationService;

    @GetMapping("/")
    public String index() {
        return "upload";
    }

    @PostMapping("/summarize")
    public String summarize(@RequestParam(value = "files", required = false) MultipartFile[] files, Model model) {
        logger.info("Received request to summarize documents");
        if (files == null || files.length == 0) {
            logger.warn("No files provided for summarization");
            model.addAttribute("error", "Please select at least one file to summarize.");
            return "upload";
        }
        logger.info("Processing {} files for summarization", files.length);
        try {
            String summary = summarizationService.summarizeDocuments(Arrays.asList(files));
            logger.info("Successfully generated summary");
            model.addAttribute("summary", summary);
            return "result";
        } catch (Exception e) {
            logger.error("Error summarizing documents", e);
            model.addAttribute("error", "Error processing documents: " + e.getMessage());
            return "upload";
        }
    }
}
